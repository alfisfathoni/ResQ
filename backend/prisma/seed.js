// Database seed.
//
// Run manually with `npm run seed`. Safe to run many times, including against a
// shared database, because it is IDEMPOTENT and ADDITIVE ONLY:
//   - It never deletes anything (no delete/deleteMany/truncate/reset anywhere).
//   - It never overwrites existing guides or demo users.
//   - An existing admin account is only promoted (role/isVerified); its
//     password is changed solely when SEED_RESET_ADMIN_PASSWORD=true.
//
// What it seeds:
//   1. ADMIN account (from ADMIN_* env vars).
//   2. Safety guides from prisma/seed/guides.json (created only if missing,
//      matched by title + category so admin edits are never overwritten).
//   3. Public-safety facilities (Jabodetabek) from prisma/seed/facilities.json
//      (created only if missing, matched by name + type + coordinates rounded
//      to six decimals so distinct locations with the same name are retained).
//   4. Three demo users, only when SEED_DEMO_PASSWORD is set.
//   5. Demo data for those users from prisma/seed/demo.json (only when
//      SEED_DEMO_PASSWORD is set): emergency contacts, ACCEPTED friendships,
//      incident reports (Jabodetabek, with hotspot clusters), likes, comments,
//      and SOS history. Each row is created only if missing (see seedDemoData).
//
// Output is a summary only. Passwords and hashes are never printed.

require("dotenv").config();

const path = require("path");
const prisma = require("../src/config/prisma");
const { hashPassword } = require("../src/utils/hash");

// Same rules as src/validations/auth.validation.js.
const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const PHONE_REGEX = /^\+?\d{7,15}$/;
const USERNAME_REGEX = /^[a-zA-Z0-9_.]+$/;

// bcrypt only uses the first 72 bytes of a password.
const MAX_PASSWORD_BYTES = 72;
const RECOMMENDED_ADMIN_PASSWORD_LENGTH = 12;

const GUIDE_CATEGORIES = ["SAFETY", "FIRST_AID", "DISASTER", "EMERGENCY", "LEGAL"];

// Same values as src/validations/facility.validation.js (enum FacilityType).
const { FACILITY_TYPES } = require("../src/validations/facility.validation");

// Rough Jabodetabek bounds, to catch typos (e.g. swapped lat/lng) in the JSON.
const JABODETABEK_BOUNDS = { minLat: -6.8, maxLat: -5.9, minLng: 106.3, maxLng: 107.3 };

const DEFAULT_ADMIN = {
  username: "admin",
  fullName: "ResQ Admin",
  phoneNumber: "+628000000001",
};

const DEMO_USERS = [
  {
    email: "demo.user1@example.com",
    username: "demo_user1",
    fullName: "Demo User 1",
    phoneNumber: "+628111000001",
  },
  {
    email: "demo.user2@example.com",
    username: "demo_user2",
    fullName: "Demo User 2",
    phoneNumber: "+628111000002",
  },
  {
    email: "demo.user3@example.com",
    username: "demo_user3",
    fullName: "Demo User 3",
    phoneNumber: "+628111000003",
  },
];

/** Expected, user-fixable problem. Its message is safe to print. */
class SeedError extends Error {}

/**
 * Read an env var as a trimmed string ("" when unset).
 * @param {string} name
 * @returns {string}
 */
function readEnv(name) {
  const value = process.env[name];
  return typeof value === "string" ? value.trim() : "";
}

/**
 * Ensure a plaintext password can be hashed safely by bcrypt.
 * Error messages name the variable only, never the value.
 * @param {string} password
 * @param {string} envName
 * @param {number} minLength
 */
function assertPasswordUsable(password, envName, minLength) {
  if (password.length < minLength) {
    throw new SeedError(`${envName} must be at least ${minLength} characters.`);
  }
  if (Buffer.byteLength(password, "utf8") > MAX_PASSWORD_BYTES) {
    throw new SeedError(`${envName} must be at most ${MAX_PASSWORD_BYTES} bytes (bcrypt limit).`);
  }
}

/**
 * Read and validate every setting up front, before any database write.
 * @returns {{ admin: object, resetAdminPassword: boolean, demoPassword: string }}
 */
function loadConfig() {
  const missing = [];
  if (!readEnv("DATABASE_URL")) missing.push("DATABASE_URL");
  if (!readEnv("ADMIN_EMAIL")) missing.push("ADMIN_EMAIL");
  // Do not trim the password: leading/trailing spaces may be intentional.
  const adminPassword = process.env.ADMIN_PASSWORD || "";
  if (adminPassword.trim() === "") missing.push("ADMIN_PASSWORD");
  if (missing.length > 0) {
    throw new SeedError(
      `Required environment variables are missing or empty: ${missing.join(", ")}.`
    );
  }

  const email = readEnv("ADMIN_EMAIL").toLowerCase();
  const username = readEnv("ADMIN_USERNAME") || DEFAULT_ADMIN.username;
  const fullName = readEnv("ADMIN_FULL_NAME") || DEFAULT_ADMIN.fullName;
  const phoneNumber = readEnv("ADMIN_PHONE") || DEFAULT_ADMIN.phoneNumber;

  if (!EMAIL_REGEX.test(email) || email.length > 255) {
    throw new SeedError("ADMIN_EMAIL is not a valid email address.");
  }
  if (username.length < 3 || username.length > 100 || !USERNAME_REGEX.test(username)) {
    throw new SeedError(
      "ADMIN_USERNAME must be 3-100 characters: letters, numbers, underscores, dots."
    );
  }
  if (fullName.length > 255) {
    throw new SeedError("ADMIN_FULL_NAME must be at most 255 characters.");
  }
  if (!PHONE_REGEX.test(phoneNumber)) {
    throw new SeedError("ADMIN_PHONE must match ^\\+?\\d{7,15}$ (7-15 digits, optional leading +).");
  }

  // Length below 12 is only a warning; the byte limit is a hard technical limit.
  assertPasswordUsable(adminPassword, "ADMIN_PASSWORD", 1);
  if (adminPassword.length < RECOMMENDED_ADMIN_PASSWORD_LENGTH) {
    console.warn(
      `[seed] WARNING: ADMIN_PASSWORD is shorter than ${RECOMMENDED_ADMIN_PASSWORD_LENGTH} characters. ` +
        "Use a longer password for any shared or deployed environment."
    );
  }

  const demoPassword = process.env.SEED_DEMO_PASSWORD || "";
  if (demoPassword !== "") {
    assertPasswordUsable(demoPassword, "SEED_DEMO_PASSWORD", 8);
  }

  return {
    admin: { email, username, fullName, phoneNumber, password: adminPassword },
    resetAdminPassword: readEnv("SEED_RESET_ADMIN_PASSWORD").toLowerCase() === "true",
    demoPassword,
  };
}

/**
 * Describe which unique fields are already used by ANOTHER account.
 * @param {{ email?: string, username: string, phoneNumber: string }} candidate
 * @returns {Promise<string[]>} e.g. ["username", "phone number"]
 */
async function findUniqueConflicts({ email, username, phoneNumber }) {
  const rows = await prisma.user.findMany({
    where: { OR: [{ username }, { phoneNumber }, ...(email ? [{ email }] : [])] },
    select: { email: true, username: true, phoneNumber: true },
  });
  const conflicts = new Set();
  for (const row of rows) {
    if (row.username === username) conflicts.add("username");
    if (row.phoneNumber === phoneNumber) conflicts.add("phone number");
    if (email && row.email === email) conflicts.add("email");
  }
  return [...conflicts];
}

/**
 * Create the ADMIN account, or promote the existing account with that email.
 * @param {object} config - config.admin and config.resetAdminPassword.
 * @returns {Promise<string>} Outcome label for the summary.
 */
async function seedAdmin({ admin, resetAdminPassword }) {
  const existing = await prisma.user.findUnique({
    where: { email: admin.email },
    select: { id: true, role: true, isVerified: true },
  });

  if (existing) {
    const data = {};
    if (existing.role !== "ADMIN") data.role = "ADMIN";
    if (!existing.isVerified) data.isVerified = true;
    if (resetAdminPassword) data.password = await hashPassword(admin.password);

    if (Object.keys(data).length === 0) {
      return "already an admin and verified, nothing to change";
    }
    await prisma.user.update({ where: { id: existing.id }, data });

    const changes = [];
    if (data.role) changes.push("promoted to ADMIN");
    if (data.isVerified) changes.push("marked as verified");
    if (data.password) changes.push("password reset (SEED_RESET_ADMIN_PASSWORD=true)");
    return `existing account updated: ${changes.join(", ")}`;
  }

  const conflicts = await findUniqueConflicts(admin);
  if (conflicts.length > 0) {
    const vars = conflicts.map((c) => (c === "username" ? "ADMIN_USERNAME" : "ADMIN_PHONE"));
    throw new SeedError(
      `Cannot create the admin: ${conflicts.join(" and ")} already used by another account. ` +
        `Change ${vars.join(" / ")} and run the seed again.`
    );
  }

  await prisma.user.create({
    data: {
      fullName: admin.fullName,
      username: admin.username,
      email: admin.email,
      phoneNumber: admin.phoneNumber,
      password: await hashPassword(admin.password),
      role: "ADMIN",
      isVerified: true,
    },
  });
  return "created";
}

/**
 * Load and sanity-check the guide content file.
 * `content` may be an array of lines (joined with newlines) or a string.
 * @returns {{ title: string, category: string, content: string }[]}
 */
function loadGuides() {
  const raw = require(path.join(__dirname, "seed", "guides.json"));
  if (!Array.isArray(raw)) throw new SeedError("prisma/seed/guides.json must be an array.");

  const seen = new Set();
  return raw.map((item, index) => {
    const label = `prisma/seed/guides.json item #${index + 1}`;
    const title = typeof item.title === "string" ? item.title.trim() : "";
    const content = Array.isArray(item.content) ? item.content.join("\n") : item.content;

    if (!title || title.length > 255) throw new SeedError(`${label}: invalid title.`);
    if (!GUIDE_CATEGORIES.includes(item.category)) {
      throw new SeedError(`${label}: category must be one of ${GUIDE_CATEGORIES.join(", ")}.`);
    }
    if (typeof content !== "string" || content.trim() === "") {
      throw new SeedError(`${label}: content is empty.`);
    }
    const key = `${item.category}::${title}`;
    if (seen.has(key)) throw new SeedError(`${label}: duplicate title + category.`);
    seen.add(key);

    return { title, category: item.category, content: content.trim() };
  });
}

/**
 * Create guides that do not exist yet (matched by title + category).
 * Existing guides are never modified, so admin edits are preserved.
 * @returns {Promise<{ created: number, skipped: number }>}
 */
async function seedGuides() {
  let created = 0;
  let skipped = 0;
  for (const guide of loadGuides()) {
    const exists = await prisma.guide.findFirst({
      where: { title: guide.title, category: guide.category },
      select: { id: true },
    });
    if (exists) {
      skipped += 1;
      continue;
    }
    await prisma.guide.create({ data: guide });
    created += 1;
  }
  return { created, skipped };
}

/**
 * Load and sanity-check the facility data file.
 * @returns {{ name: string, type: string, address: string|null, phone: string|null, latitude: number, longitude: number }[]}
 */
function loadFacilities() {
  const raw = require(path.join(__dirname, "seed", "facilities.json"));
  if (!Array.isArray(raw)) throw new SeedError("prisma/seed/facilities.json must be an array.");

  const optionalString = (value, max, label, field) => {
    if (value === undefined || value === null) return null;
    if (typeof value !== "string" || value.trim().length > max) {
      throw new SeedError(`${label}: ${field} must be a string of at most ${max} characters.`);
    }
    return value.trim() || null;
  };

  const seen = new Set();
  const { minLat, maxLat, minLng, maxLng } = JABODETABEK_BOUNDS;
  return raw.map((item, index) => {
    const label = `prisma/seed/facilities.json item #${index + 1}`;
    const name = typeof item.name === "string" ? item.name.trim() : "";

    if (!name || name.length > 255) throw new SeedError(`${label}: invalid name.`);
    if (!FACILITY_TYPES.includes(item.type)) {
      throw new SeedError(`${label}: type must be one of ${FACILITY_TYPES.join(", ")}.`);
    }
    const { latitude, longitude } = item;
    if (
      typeof latitude !== "number" || typeof longitude !== "number" ||
      latitude < minLat || latitude > maxLat || longitude < minLng || longitude > maxLng
    ) {
      throw new SeedError(`${label}: latitude/longitude must be numbers inside Jabodetabek.`);
    }
    const facility = {
      name,
      type: item.type,
      address: optionalString(item.address, 1000, label, "address"),
      phone: optionalString(item.phone, 30, label, "phone"),
      latitude,
      longitude,
    };
    const key = facilityMatchKey(facility);
    if (seen.has(key)) throw new SeedError(`${label}: duplicate name + type + rounded coordinates.`);
    seen.add(key);
    return facility;
  });
}

/**
 * Build the facility identity used to make additive seeding idempotent.
 * Database Decimal values are converted to Number before six-decimal rounding.
 */
function facilityMatchKey(facility) {
  const latitude = Number(Number(facility.latitude).toFixed(6));
  const longitude = Number(Number(facility.longitude).toFixed(6));
  return `${facility.type}::${facility.name}::${latitude.toFixed(6)}::${longitude.toFixed(6)}`;
}

function findMissingFacilities(facilities, existing) {
  const existingKeys = new Set(existing.map((facility) => facilityMatchKey(facility)));
  return facilities.filter((facility) => !existingKeys.has(facilityMatchKey(facility)));
}

/**
 * Create facilities that do not exist yet (matched by name + type + rounded coordinates).
 * Existing facilities are never modified, so admin edits are preserved.
 * @returns {Promise<{ created: number, skipped: number }>}
 */
async function seedFacilities() {
  const facilities = loadFacilities();

  const existing = facilities.length === 0 ? [] : await prisma.facility.findMany({
    where: { OR: facilities.map(({ name, type }) => ({ name, type })) },
    select: { name: true, type: true, latitude: true, longitude: true },
  });
  const missing = findMissingFacilities(facilities, existing);
  if (missing.length > 0) {
    await prisma.facility.createMany({ data: missing });
  }
  return { created: missing.length, skipped: facilities.length - missing.length };
}

/**
 * Create the two demo users when SEED_DEMO_PASSWORD is set. Existing users
 * (by email) are skipped untouched.
 * @param {string} demoPassword
 * @returns {Promise<{ created: number, skipped: number }|null>} null when disabled.
 */
async function seedDemoUsers(demoPassword) {
  if (demoPassword === "") return null;

  const passwordHash = await hashPassword(demoPassword);
  let created = 0;
  let skipped = 0;
  for (const demo of DEMO_USERS) {
    const existing = await prisma.user.findUnique({
      where: { email: demo.email },
      select: { id: true },
    });
    if (existing) {
      skipped += 1;
      continue;
    }

    const conflicts = await findUniqueConflicts({
      username: demo.username,
      phoneNumber: demo.phoneNumber,
    });
    if (conflicts.length > 0) {
      throw new SeedError(
        `Cannot create demo user ${demo.email}: ${conflicts.join(" and ")} already used by another account.`
      );
    }

    await prisma.user.create({
      data: { ...demo, password: passwordHash, role: "USER", isVerified: true },
    });
    created += 1;
  }
  return { created, skipped };
}

// ---------------------------------------------------------------------------
// Demo data (prisma/seed/demo.json), only when SEED_DEMO_PASSWORD is set.
// ---------------------------------------------------------------------------

// Same values as the Prisma enums in prisma/schema.prisma.
const INCIDENT_CATEGORIES = [
  "CRIME", "ACCIDENT", "FIRE", "MEDICAL", "DISASTER",
  "SUSPICIOUS", "OTHER", "HARASSMENT", "PUBLIC_FACILITY",
];
const REPORT_STATUSES = ["SUBMITTED", "IN_REVIEW", "FORWARDED", "RESOLVED", "REJECTED"];
const SOS_CATEGORIES = ["POLICE", "MEDICAL", "FIRE"];
const SOS_STATUSES = ["ACTIVE", "RESOLVED", "CANCELLED"];
const MAX_EMERGENCY_CONTACTS = 5;
const MAX_COMMENT_LENGTH = 500;
const HOUR_MS = 60 * 60 * 1000;

/** Coordinates rounded to six decimals, as used by every demo match key. */
function coordKey(latitude, longitude) {
  return `${Number(latitude).toFixed(6)}::${Number(longitude).toFixed(6)}`;
}

/** A timestamp `daysAgo` days and `hoursAgo` hours before `now`. */
function pastDate(now, daysAgo = 0, hoursAgo = 0) {
  return new Date(now.getTime() - (daysAgo * 24 + hoursAgo) * HOUR_MS);
}

/**
 * Load and sanity-check prisma/seed/demo.json. Every reference (user
 * username, report title) must resolve inside the file itself.
 * @returns {object} The parsed demo data.
 */
function loadDemoData() {
  const raw = require(path.join(__dirname, "seed", "demo.json"));
  const file = "prisma/seed/demo.json";
  const usernames = new Set(DEMO_USERS.map((user) => user.username));
  const { minLat, maxLat, minLng, maxLng } = JABODETABEK_BOUNDS;

  const fail = (label, message) => {
    throw new SeedError(`${file} ${label}: ${message}`);
  };
  const list = (key) => {
    if (!Array.isArray(raw[key])) throw new SeedError(`${file}: "${key}" must be an array.`);
    return raw[key];
  };
  const checkUser = (label, username) => {
    if (!usernames.has(username)) fail(label, `unknown demo user "${username}".`);
  };
  const checkCoords = (label, { latitude, longitude }) => {
    if (
      typeof latitude !== "number" || typeof longitude !== "number" ||
      latitude < minLat || latitude > maxLat || longitude < minLng || longitude > maxLng
    ) {
      fail(label, "latitude/longitude must be numbers inside Jabodetabek.");
    }
  };

  list("emergencyContacts").forEach((item, index) => {
    const label = `emergencyContacts #${index + 1}`;
    checkUser(label, item.user);
    if (!item.contactName || item.contactName.length > 255) fail(label, "invalid contactName.");
    if (!PHONE_REGEX.test(item.phoneNumber || "")) fail(label, "invalid phoneNumber.");
    if (!Number.isInteger(item.priority) || item.priority < 1 || item.priority > 5) {
      fail(label, "priority must be an integer 1-5.");
    }
  });

  list("friendships").forEach((item, index) => {
    const label = `friendships #${index + 1}`;
    checkUser(label, item.requester);
    checkUser(label, item.addressee);
    if (item.requester === item.addressee) fail(label, "requester and addressee must differ.");
  });

  const titles = new Set();
  list("reports").forEach((item, index) => {
    const label = `reports #${index + 1}`;
    checkUser(label, item.user);
    if (!INCIDENT_CATEGORIES.includes(item.category)) fail(label, "invalid category.");
    if (!REPORT_STATUSES.includes(item.status)) fail(label, "invalid status.");
    if (typeof item.title !== "string" || !item.title.trim() || item.title.length > 255) {
      fail(label, "invalid title.");
    }
    if (titles.has(item.title)) fail(label, "duplicate title (titles are used as references).");
    titles.add(item.title);
    checkCoords(label, item);
  });

  const checkReport = (label, title) => {
    if (!titles.has(title)) fail(label, `unknown report title "${title}".`);
  };
  list("likes").forEach((item, index) => {
    const label = `likes #${index + 1}`;
    checkReport(label, item.report);
    if (!Array.isArray(item.users)) fail(label, "users must be an array.");
    item.users.forEach((username) => checkUser(label, username));
  });
  list("comments").forEach((item, index) => {
    const label = `comments #${index + 1}`;
    checkReport(label, item.report);
    checkUser(label, item.user);
    const content = typeof item.content === "string" ? item.content.trim() : "";
    if (!content || [...content].length > MAX_COMMENT_LENGTH) {
      fail(label, `content must be 1-${MAX_COMMENT_LENGTH} characters.`);
    }
  });

  const activeUsers = new Set();
  list("sosAlerts").forEach((item, index) => {
    const label = `sosAlerts #${index + 1}`;
    checkUser(label, item.user);
    if (!SOS_CATEGORIES.includes(item.category)) fail(label, "invalid category.");
    if (!SOS_STATUSES.includes(item.status)) fail(label, "invalid status.");
    if (item.status === "ACTIVE") {
      if (activeUsers.has(item.user)) fail(label, "a user can have at most one ACTIVE SOS.");
      activeUsers.add(item.user);
    }
    checkCoords(label, item);
  });

  return raw;
}

/** Contacts are skipped when the phone or priority is taken, or the user is at the limit. */
async function seedDemoContacts(contacts, userIds) {
  const existing = await prisma.emergencyContact.findMany({
    where: { userId: { in: Object.values(userIds) } },
    select: { userId: true, phoneNumber: true, priority: true },
  });
  const byUser = new Map();
  for (const row of existing) {
    if (!byUser.has(row.userId)) byUser.set(row.userId, []);
    byUser.get(row.userId).push(row);
  }

  let created = 0;
  for (const contact of contacts) {
    const userId = userIds[contact.user];
    const rows = byUser.get(userId) || [];
    const taken = rows.some(
      (row) => row.phoneNumber === contact.phoneNumber || row.priority === contact.priority
    );
    if (taken || rows.length >= MAX_EMERGENCY_CONTACTS) continue;

    const data = {
      userId,
      contactName: contact.contactName,
      phoneNumber: contact.phoneNumber,
      priority: contact.priority,
    };
    await prisma.emergencyContact.create({ data });
    rows.push(data);
    byUser.set(userId, rows);
    created += 1;
  }
  return { created, skipped: contacts.length - created };
}

/** An existing friendship in either direction (any status) is never touched. */
async function seedDemoFriendships(friendships, userIds) {
  let created = 0;
  for (const pair of friendships) {
    const requesterId = userIds[pair.requester];
    const addresseeId = userIds[pair.addressee];
    const exists = await prisma.friendship.findFirst({
      where: {
        OR: [
          { requesterId, addresseeId },
          { requesterId: addresseeId, addresseeId: requesterId },
        ],
      },
      select: { id: true },
    });
    if (exists) continue;
    await prisma.friendship.create({ data: { requesterId, addresseeId, status: "ACCEPTED" } });
    created += 1;
  }
  return { created, skipped: friendships.length - created };
}

/**
 * Reports are matched by user + category + title + rounded coordinates.
 * @returns {Promise<{ created: number, skipped: number, idsByTitle: Map<string, string> }>}
 */
async function seedDemoReports(reports, userIds, now) {
  const reportKey = (r) => `${r.userId}::${r.category}::${r.title}::${coordKey(r.latitude, r.longitude)}`;
  const existing = await prisma.incidentReport.findMany({
    where: { userId: { in: Object.values(userIds) } },
    select: { id: true, userId: true, category: true, title: true, latitude: true, longitude: true },
  });
  const idsByKey = new Map(existing.map((row) => [reportKey(row), row.id]));

  const idsByTitle = new Map();
  let created = 0;
  for (const report of reports) {
    const data = {
      userId: userIds[report.user],
      category: report.category,
      title: report.title,
      description: report.description || null,
      latitude: report.latitude,
      longitude: report.longitude,
      status: report.status,
      statusNote: report.statusNote || null,
      isAnonymous: report.isAnonymous === true,
      createdAt: pastDate(now, report.daysAgo, report.hoursAgo),
    };
    const key = reportKey(data);
    let id = idsByKey.get(key);
    if (!id) {
      ({ id } = await prisma.incidentReport.create({ data, select: { id: true } }));
      idsByKey.set(key, id);
      created += 1;
    }
    idsByTitle.set(report.title, id);
  }
  return { created, skipped: reports.length - created, idsByTitle };
}

/** Likes rely on the (reportId, userId) unique constraint: ON CONFLICT DO NOTHING. */
async function seedDemoLikes(likes, userIds, reportIds) {
  const data = likes.flatMap((like) =>
    like.users.map((username) => ({ reportId: reportIds.get(like.report), userId: userIds[username] }))
  );
  const { count } = await prisma.reportLike.createMany({ data, skipDuplicates: true });
  return { created: count, skipped: data.length - count };
}

/** Comments are matched by report + author + content. */
async function seedDemoComments(comments, userIds, reportIds, reportsByTitle, now) {
  const commentKey = (c) => `${c.reportId}::${c.userId}::${c.content}`;
  const existing = await prisma.reportComment.findMany({
    where: { reportId: { in: [...reportIds.values()] }, userId: { in: Object.values(userIds) } },
    select: { reportId: true, userId: true, content: true },
  });
  const keys = new Set(existing.map(commentKey));

  let created = 0;
  for (const [index, comment] of comments.entries()) {
    const report = reportsByTitle.get(comment.report);
    // A little after the report, never in the future.
    const reportTime = pastDate(now, report.daysAgo, report.hoursAgo).getTime();
    const createdAt = new Date(Math.min(reportTime + (index + 1) * 0.5 * HOUR_MS, now.getTime()));
    const data = {
      reportId: reportIds.get(comment.report),
      userId: userIds[comment.user],
      content: comment.content.trim(),
      createdAt,
    };
    if (keys.has(commentKey(data))) continue;
    await prisma.reportComment.create({ data });
    keys.add(commentKey(data));
    created += 1;
  }
  return { created, skipped: comments.length - created };
}

/**
 * SOS alerts are matched by user + category + status + rounded coordinates.
 * An ACTIVE demo alert is skipped when the user already has any ACTIVE alert,
 * keeping the "one ACTIVE SOS per user" rule.
 */
async function seedDemoSos(alerts, userIds, now) {
  const sosKey = (a) => `${a.userId}::${a.category}::${a.status}::${coordKey(a.latitude, a.longitude)}`;
  const existing = await prisma.sosAlert.findMany({
    where: { userId: { in: Object.values(userIds) } },
    select: { userId: true, category: true, status: true, latitude: true, longitude: true },
  });
  const keys = new Set(existing.map(sosKey));
  const activeUsers = new Set(existing.filter((a) => a.status === "ACTIVE").map((a) => a.userId));

  let created = 0;
  for (const alert of alerts) {
    const createdAt = pastDate(now, alert.daysAgo, alert.hoursAgo);
    const data = {
      userId: userIds[alert.user],
      category: alert.category,
      status: alert.status,
      latitude: alert.latitude,
      longitude: alert.longitude,
      message: alert.message || null,
      createdAt,
      resolvedAt: alert.status === "ACTIVE"
        ? null
        : new Date(createdAt.getTime() + (alert.durationMinutes || 0) * 60 * 1000),
    };
    if (keys.has(sosKey(data))) continue;
    if (data.status === "ACTIVE" && activeUsers.has(data.userId)) continue;

    await prisma.sosAlert.create({ data });
    keys.add(sosKey(data));
    if (data.status === "ACTIVE") activeUsers.add(data.userId);
    created += 1;
  }
  return { created, skipped: alerts.length - created };
}

/**
 * Create the demo data set for the demo users. Additive only: rows that
 * already exist (by the match keys above) are skipped, nothing is updated.
 * @returns {Promise<Record<string, { created: number, skipped: number }>>}
 */
async function seedDemoData(now = new Date()) {
  const demo = loadDemoData();

  const users = await prisma.user.findMany({
    where: { email: { in: DEMO_USERS.map((user) => user.email) } },
    select: { id: true, email: true },
  });
  const idsByEmail = new Map(users.map((user) => [user.email, user.id]));
  const userIds = {};
  for (const demoUser of DEMO_USERS) {
    const id = idsByEmail.get(demoUser.email);
    if (!id) throw new SeedError(`Demo user ${demoUser.email} not found; demo data not seeded.`);
    userIds[demoUser.username] = id;
  }

  const reportsByTitle = new Map(demo.reports.map((report) => [report.title, report]));
  const reports = await seedDemoReports(demo.reports, userIds, now);
  return {
    "emergency contacts": await seedDemoContacts(demo.emergencyContacts, userIds),
    friendships: await seedDemoFriendships(demo.friendships, userIds),
    reports,
    "report likes": await seedDemoLikes(demo.likes, userIds, reports.idsByTitle),
    "report comments": await seedDemoComments(
      demo.comments, userIds, reports.idsByTitle, reportsByTitle, now
    ),
    "SOS alerts": await seedDemoSos(demo.sosAlerts, userIds, now),
  };
}

async function main() {
  const config = loadConfig();

  const adminResult = await seedAdmin(config);
  console.log(`[seed] Admin account: ${adminResult}.`);

  const guides = await seedGuides();
  console.log(`[seed] Guides: ${guides.created} created, ${guides.skipped} already existed (skipped).`);

  const facilities = await seedFacilities();
  console.log(
    `[seed] Facilities: ${facilities.created} created, ${facilities.skipped} already existed (skipped).`
  );

  const demo = await seedDemoUsers(config.demoPassword);
  if (demo === null) {
    console.log("[seed] Demo users: skipped (SEED_DEMO_PASSWORD not set).");
    console.log(
      "[seed] Demo data (contacts, friendships, reports, likes, comments, SOS): skipped (SEED_DEMO_PASSWORD not set)."
    );
  } else {
    console.log(`[seed] Demo users: ${demo.created} created, ${demo.skipped} already existed (skipped).`);
    const demoData = await seedDemoData();
    for (const [label, result] of Object.entries(demoData)) {
      console.log(`[seed] Demo ${label}: ${result.created} created, ${result.skipped} already existed (skipped).`);
    }
  }

  console.log("[seed] Done.");
}

main()
  .catch((error) => {
    if (error instanceof SeedError) {
      console.error(`[seed] ERROR: ${error.message}`);
    } else {
      // Do not print error.message: Prisma errors can echo query arguments
      // (which may include a password hash). Name and code are enough to debug.
      console.error(
        `[seed] ERROR: unexpected failure (${error && error.name}${
          error && error.code ? `, code ${error.code}` : ""
        }). Check DATABASE_URL and that migrations are applied.`
      );
    }
    process.exitCode = 1;
  })
  .finally(async () => {
    await prisma.$disconnect();
  });
