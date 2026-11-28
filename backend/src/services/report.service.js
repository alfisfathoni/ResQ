// Incident report service.
//
// Business logic for the Incident Report module. Mirrors the auth/emergency
// contact service pattern, including a ServiceError carrying an HTTP status.
//
// Read access is available to authenticated users, except REJECTED reports are
// visible only to their owner. Write access (PUT/DELETE) stays owner-only and
// answers 404 for reports owned by someone else. The author's identity is
// hidden on anonymous reports for everyone except the owner.

const { Prisma } = require("@prisma/client");
const prisma = require("../config/prisma");
const { ServiceError } = require("../utils/service-error");
const { boundingBoxConditions, haversineKmSql, roundDistanceKm } = require("../utils/geo");

const HIDDEN_STATUS = "REJECTED";

const REPORT_FIELDS = {
  id: true,
  userId: true,
  category: true,
  title: true,
  description: true,
  latitude: true,
  longitude: true,
  status: true,
  statusNote: true,
  isAnonymous: true,
  createdAt: true,
  updatedAt: true,
};

// Public author fields (never password, email, phone or location).
const AUTHOR_FIELDS = {
  id: true,
  username: true,
  fullName: true,
  profilePicture: true,
};

const MEDIA_FIELDS = {
  id: true,
  mediaUrl: true,
  mediaType: true,
  createdAt: true,
};

// Shape used by feed, detail, and /mine: report + author + oldest media item
// (the "cover") + counts and whether this viewer liked the report.
function buildPublicReportSelect(viewerId) {
  return {
    ...REPORT_FIELDS,
    user: { select: AUTHOR_FIELDS },
    media: {
      select: MEDIA_FIELDS,
      orderBy: { createdAt: "asc" },
      take: 1,
    },
    _count: { select: { likes: true, comments: true } },
    likes: { where: { userId: viewerId }, select: { id: true }, take: 1 },
  };
}

/**
 * Convert a report's Decimal latitude/longitude to plain numbers so the JSON
 * response contains numeric coordinates rather than Decimal strings.
 * @param {object|null} report
 * @returns {object|null}
 */
function serializeReport(report) {
  if (!report) return report;
  return {
    ...report,
    latitude: report.latitude === null ? null : Number(report.latitude),
    longitude: report.longitude === null ? null : Number(report.longitude),
  };
}

/**
 * Turn a report loaded with buildPublicReportSelect() into the public shape:
 * `author` (null when anonymous and the viewer is not the owner), `media`
 * (first item or null), viewer ownership, and social counts from relations.
 *
 * userId is dropped for anonymous reports viewed by others, otherwise it
 * would reveal the author.
 *
 * @param {object} report
 * @param {string} viewerId
 * @param {number} [distanceKm] - Only present on location-filtered feeds.
 * @returns {object}
 */
function toPublicReport(report, viewerId, distanceKm) {
  const { user, media, _count, likes, ...rest } = serializeReport(report);
  const isMine = report.userId === viewerId;
  const hideAuthor = report.isAnonymous && !isMine;

  const result = {
    ...rest,
    userId: hideAuthor ? null : rest.userId,
    author: hideAuthor ? null : user,
    media: media && media.length > 0 ? media[0] : null,
    isMine,
    likeCount: _count?.likes ?? 0,
    commentCount: _count?.comments ?? 0,
    likedByMe: Array.isArray(likes) && likes.length > 0,
  };
  if (distanceKm !== undefined) {
    result.distanceKm = roundDistanceKm(distanceKm);
  }
  return result;
}

/**
 * Create an incident report for the authenticated user.
 *
 * `status` is never taken from the input: the schema default (SUBMITTED)
 * applies, and it is also set explicitly here so the rule does not depend on
 * the schema alone.
 * @param {string} userId
 * @param {object} data - Sanitized { category, title, description?, latitude, longitude, isAnonymous? }.
 * @returns {Promise<object>} The created report.
 */
async function createReport(userId, data) {
  const report = await prisma.incidentReport.create({
    data: {
      userId,
      category: data.category,
      title: data.title,
      description: data.description ?? null,
      latitude: data.latitude,
      longitude: data.longitude,
      isAnonymous: data.isAnonymous ?? false,
      status: "SUBMITTED",
    },
    select: REPORT_FIELDS,
  });
  return serializeReport(report);
}

/**
 * Location-filtered feed page, via raw SQL.
 *
 * WHERE: bounding box on the indexed coordinates + optional category /
 * status / since filters. The Haversine distance is computed in a subquery's
 * SELECT, then filtered to the exact radius, sorted and paged with
 * LIMIT/OFFSET. Every value is a bound parameter (Prisma.sql tagged
 * template); nothing is concatenated into the SQL string.
 *
 * @param {object} filters - { category?, status?, since?, lat, lng, radiusKm, sort }
 * @param {{ skip: number, take: number }} pagination
 * @returns {Promise<{ rows: Array<{ id: string, distanceKm: number }>, total: number }>}
 */
async function findNearbyReportIds(filters, { skip, take }) {
  const { lat, lng, radiusKm, category, status, since, sort } = filters;
  const latCol = Prisma.sql`r."latitude"`;
  const lngCol = Prisma.sql`r."longitude"`;

  // Bounding box on the indexed DECIMAL(10,7) coordinates (see utils/geo.js).
  const conditions = boundingBoxConditions(latCol, lngCol, lat, lng, radiusKm);
  conditions.push(Prisma.sql`r."status" <> CAST(${HIDDEN_STATUS} AS "report_status")`);
  if (category) {
    conditions.push(Prisma.sql`r."category" = CAST(${category} AS "incident_category")`);
  }
  if (status) {
    conditions.push(Prisma.sql`r."status" = CAST(${status} AS "report_status")`);
  }
  if (since) {
    conditions.push(Prisma.sql`r."created_at" >= ${since}`);
  }
  const where = Prisma.join(conditions, " AND ");

  const distance = haversineKmSql(latCol, lngCol, lat, lng);

  const nearby = Prisma.sql`
    SELECT r."id", r."created_at", ${distance} AS "distance_km"
    FROM "incident_report" r
    WHERE ${where}`;

  const orderBy =
    sort === "distance"
      ? Prisma.sql`ORDER BY n."distance_km" ASC, n."created_at" DESC, n."id" ASC`
      : Prisma.sql`ORDER BY n."created_at" DESC, n."id" ASC`;

  const radius = Prisma.sql`${radiusKm}::double precision`;

  const [rows, countRows] = await Promise.all([
    prisma.$queryRaw`
      SELECT n."id", n."distance_km"
      FROM (${nearby}) n
      WHERE n."distance_km" <= ${radius}
      ${orderBy}
      LIMIT ${take} OFFSET ${skip}`,
    prisma.$queryRaw`
      SELECT COUNT(*)::int AS "total"
      FROM (${nearby}) n
      WHERE n."distance_km" <= ${radius}`,
  ]);

  return {
    rows: rows.map((row) => ({ id: row.id, distanceKm: Number(row.distance_km) })),
    total: Number(countRows[0]?.total ?? 0),
  };
}

/**
 * Public feed: every user's reports, newest first (or nearest first when
 * `sort = distance`), with optional filters.
 * @param {string} viewerId - The authenticated user.
 * @param {object} filters - Sanitized feed query (see validateFeedQuery).
 * @param {{ skip: number, take: number }} pagination
 * @returns {Promise<{ reports: object[], total: number }>}
 */
async function getFeed(viewerId, filters = {}, pagination = {}) {
  const { skip = 0, take = 10 } = pagination;
  const since =
    filters.days !== undefined
      ? new Date(Date.now() - filters.days * 24 * 60 * 60 * 1000)
      : undefined;

  if (filters.lat !== undefined && filters.lng !== undefined) {
    const { rows, total } = await findNearbyReportIds(
      { ...filters, since },
      { skip, take }
    );
    if (rows.length === 0) {
      return { reports: [], total };
    }

    const found = await prisma.incidentReport.findMany({
      where: { id: { in: rows.map((row) => row.id) } },
      select: buildPublicReportSelect(viewerId),
    });
    const byId = new Map(found.map((report) => [report.id, report]));

    // Keep the SQL order; skip any row deleted between the two queries.
    const reports = rows
      .filter((row) => byId.has(row.id))
      .map((row) => toPublicReport(byId.get(row.id), viewerId, row.distanceKm));
    return { reports, total };
  }

  const where = {
    ...(filters.category ? { category: filters.category } : {}),
    status: {
      not: HIDDEN_STATUS,
      ...(filters.status ? { equals: filters.status } : {}),
    },
    ...(since ? { createdAt: { gte: since } } : {}),
  };

  const [reports, total] = await Promise.all([
    prisma.incidentReport.findMany({
      where,
      orderBy: [{ createdAt: "desc" }, { id: "asc" }],
      select: buildPublicReportSelect(viewerId),
      skip,
      take,
    }),
    prisma.incidentReport.count({ where }),
  ]);

  return {
    reports: reports.map((report) => toPublicReport(report, viewerId)),
    total,
  };
}

/**
 * List the authenticated user's own reports in the same public item shape as
 * the feed, newest first. Own REJECTED reports remain visible here.
 * @param {string} userId
 * @param {object} [pagination={}] - Normalized pagination options { skip, take }.
 * @returns {Promise<{ reports: object[], total: number }>}
 */
async function getMyReports(userId, pagination = {}) {
  const { skip, take } = pagination;
  const where = { userId };

  const [reports, total] = await Promise.all([
    prisma.incidentReport.findMany({
      where,
      orderBy: { createdAt: "desc" },
      select: buildPublicReportSelect(userId),
      ...(typeof skip === "number" ? { skip } : {}),
      ...(typeof take === "number" ? { take } : {}),
    }),
    prisma.incidentReport.count({ where }),
  ]);

  return {
    reports: reports.map((report) => toPublicReport(report, userId)),
    total,
  };
}

/**
 * Get one report. Any authenticated user may read it unless it is REJECTED
 * and belongs to someone else; the author is hidden on anonymous reports
 * unless the viewer is the owner.
 * @param {string} viewerId
 * @param {string} reportId
 * @returns {Promise<object>}
 */
async function getReportById(viewerId, reportId) {
  const report = await prisma.incidentReport.findUnique({
    where: { id: reportId },
    select: buildPublicReportSelect(viewerId),
  });

  if (!report || (report.status === HIDDEN_STATUS && report.userId !== viewerId)) {
    throw new ServiceError("Incident report not found.", 404);
  }

  return toPublicReport(report, viewerId);
}

/**
 * Update one report owned by the authenticated user.
 *
 * Returns 404 if the report does not exist OR belongs to another user, so we
 * never reveal which reports a user may write to. `status` is not updatable
 * here (the validator rejects it; it is also stripped defensively).
 * @param {string} userId
 * @param {string} reportId
 * @param {object} updates - Sanitized subset of report fields.
 * @returns {Promise<object>} The updated report.
 */
async function updateReport(userId, reportId, updates) {
  const existing = await prisma.incidentReport.findUnique({
    where: { id: reportId },
    select: { id: true, userId: true },
  });

  if (!existing || existing.userId !== userId) {
    throw new ServiceError("Incident report not found.", 404);
  }

  const { status, statusNote, userId: ownerId, ...allowed } = updates;

  const report = await prisma.incidentReport.update({
    where: { id: reportId },
    data: allowed,
    select: REPORT_FIELDS,
  });

  return serializeReport(report);
}

/**
 * Delete one report owned by the authenticated user.
 *
 * Related ReportMedia rows are removed by the database via the schema's
 * onDelete: Cascade relation.
 * @param {string} userId
 * @param {string} reportId
 * @returns {Promise<void>}
 */
async function deleteReport(userId, reportId) {
  const existing = await prisma.incidentReport.findUnique({
    where: { id: reportId },
    select: { id: true, userId: true },
  });

  if (!existing || existing.userId !== userId) {
    throw new ServiceError("Incident report not found.", 404);
  }

  await prisma.incidentReport.delete({ where: { id: reportId } });
}

module.exports = {
  ServiceError,
  createReport,
  getFeed,
  getMyReports,
  getReportById,
  updateReport,
  deleteReport,
};
