// Emergency contact service.
//
// Business logic for the Emergency Contact module. Controllers call into this
// layer; this layer never touches req/res. Mirrors the auth service pattern,
// including a ServiceError carrying an HTTP status and optional field errors.

const prisma = require("../config/prisma");
const { ServiceError } = require("../utils/service-error");

const MAX_CONTACTS_PER_USER = 5;

const CONTACT_FIELDS = {
  id: true,
  userId: true,
  contactName: true,
  phoneNumber: true,
  relationship: true,
  priority: true,
  createdAt: true,
};

function pickLowestAvailablePriority(priorities) {
  const used = new Set(priorities);
  for (let priority = 1; priority <= MAX_CONTACTS_PER_USER; priority += 1) {
    if (!used.has(priority)) return priority;
  }
  return null;
}

async function lockUserContacts(tx, userId) {
  // Serialize contact create/update operations for this user across app instances.
  await tx.$queryRaw`SELECT pg_advisory_xact_lock(hashtext('emergency-contact'), hashtext(${userId}))`;
}

/**
 * Create an emergency contact for the authenticated user.
 *
 * Enforces: at most 5 contacts per user, priority unique per user, and phone
 * number unique among the user's own contacts.
 *
 * @param {string} userId
 * @param {{ contactName: string, phoneNumber: string, priority?: number, relationship?: string|null }} data
 * @returns {Promise<object>} The created contact.
 */
async function createEmergencyContact(userId, data) {
  return prisma.$transaction(async (tx) => {
    await lockUserContacts(tx, userId);

    const count = await tx.emergencyContact.count({ where: { userId } });
    if (count >= MAX_CONTACTS_PER_USER) {
      throw new ServiceError(
        `You can have at most ${MAX_CONTACTS_PER_USER} emergency contacts.`,
        400
      );
    }

    let priority = data.priority;
    if (priority === undefined) {
      const contacts = await tx.emergencyContact.findMany({
        where: { userId },
        select: { priority: true },
      });
      priority = pickLowestAvailablePriority(contacts.map((contact) => contact.priority));
      if (priority === null) {
        throw new ServiceError("No emergency contact priority is available.", 409, {
          priority: "No emergency contact priority is available.",
        });
      }
    } else {
      const priorityTaken = await tx.emergencyContact.findFirst({
        where: { userId, priority },
        select: { id: true },
      });
      if (priorityTaken) {
        throw new ServiceError("Priority is already in use.", 409, {
          priority: "Priority is already in use.",
        });
      }
    }

    const phoneTaken = await tx.emergencyContact.findFirst({
      where: { userId, phoneNumber: data.phoneNumber },
      select: { id: true },
    });
    if (phoneTaken) {
      throw new ServiceError("Phone number is already in use.", 409, {
        phoneNumber: "Phone number is already in use.",
      });
    }

    return tx.emergencyContact.create({
      data: {
        userId,
        contactName: data.contactName,
        phoneNumber: data.phoneNumber,
        relationship: data.relationship ?? null,
        priority,
      },
      select: CONTACT_FIELDS,
    });
  });
}

/**
 * List the authenticated user's emergency contacts, ordered by priority ASC.
 * @param {string} userId
 * @param {object} [pagination={}] - Normalized pagination options { skip, take }.
 * @returns {Promise<{ contacts: object[], total: number }>}
 */
async function getEmergencyContacts(userId, pagination = {}) {
  const { skip, take } = pagination;
  const where = { userId };

  const [contacts, total] = await Promise.all([
    prisma.emergencyContact.findMany({
      where,
      orderBy: { priority: "asc" },
      select: CONTACT_FIELDS,
      ...(typeof skip === "number" ? { skip } : {}),
      ...(typeof take === "number" ? { take } : {}),
    }),
    prisma.emergencyContact.count({ where }),
  ]);

  return { contacts, total };
}

/**
 * Update one of the authenticated user's emergency contacts.
 *
 * Returns 404 if the contact does not exist OR belongs to another user (so we
 * never reveal the existence of other users' contacts). Keeps priority and
 * phone number unique within the user's own contacts.
 *
 * @param {string} userId
 * @param {string} contactId
 * @param {object} updates - Sanitized subset of { contactName, phoneNumber, priority, relationship }.
 * @returns {Promise<object>} The updated contact.
 */
async function updateEmergencyContact(userId, contactId, updates) {
  return prisma.$transaction(async (tx) => {
    await lockUserContacts(tx, userId);
    const existing = await tx.emergencyContact.findUnique({
      where: { id: contactId },
      select: { id: true, userId: true },
    });

    // Not found, or owned by someone else → 404 either way.
    if (!existing || existing.userId !== userId) {
      throw new ServiceError("Emergency contact not found.", 404);
    }

    // Priority uniqueness (excluding this contact).
    if (updates.priority !== undefined) {
      const clash = await tx.emergencyContact.findFirst({
        where: {
          userId,
          priority: updates.priority,
          NOT: { id: contactId },
        },
        select: { id: true },
      });
      if (clash) {
        throw new ServiceError("Priority is already in use.", 409, {
          priority: "Priority is already in use.",
        });
      }
    }

    // Phone uniqueness within the user's contacts (excluding this contact).
    if (updates.phoneNumber !== undefined) {
      const clash = await tx.emergencyContact.findFirst({
        where: {
          userId,
          phoneNumber: updates.phoneNumber,
          NOT: { id: contactId },
        },
        select: { id: true },
      });
      if (clash) {
        throw new ServiceError("Phone number is already in use.", 409, {
          phoneNumber: "Phone number is already in use.",
        });
      }
    }

    return tx.emergencyContact.update({
      where: { id: contactId },
      data: updates,
      select: CONTACT_FIELDS,
    });
  });
}

/**
 * Delete one of the authenticated user's emergency contacts.
 *
 * Returns 404 if the contact does not exist OR belongs to another user.
 * @param {string} userId
 * @param {string} contactId
 * @returns {Promise<void>}
 */
async function deleteEmergencyContact(userId, contactId) {
  const existing = await prisma.emergencyContact.findUnique({
    where: { id: contactId },
    select: { id: true, userId: true },
  });

  if (!existing || existing.userId !== userId) {
    throw new ServiceError("Emergency contact not found.", 404);
  }

  await prisma.emergencyContact.delete({ where: { id: contactId } });
}

module.exports = {
  ServiceError,
  createEmergencyContact,
  getEmergencyContacts,
  updateEmergencyContact,
  deleteEmergencyContact,
  pickLowestAvailablePriority,
};
