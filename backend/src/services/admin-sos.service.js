// Admin SOS service: read all SOS alerts and resolve active alerts.

const prisma = require("../config/prisma");
const { ServiceError } = require("../utils/service-error");
const notificationService = require("./notification.service");

const ALERT_FIELDS = {
  id: true,
  category: true,
  status: true,
  latitude: true,
  longitude: true,
  message: true,
  createdAt: true,
  resolvedAt: true,
};

const USER_FIELDS = {
  id: true,
  fullName: true,
  username: true,
  phoneNumber: true,
};

const LIST_SELECT = {
  ...ALERT_FIELDS,
  user: { select: USER_FIELDS },
};

const DETAIL_SELECT = {
  ...ALERT_FIELDS,
  user: {
    select: {
      ...USER_FIELDS,
      emergencyContacts: {
        orderBy: { priority: "asc" },
        select: { contactName: true, phoneNumber: true, priority: true },
      },
    },
  },
};

function serializeAlert(alert) {
  if (!alert) return alert;
  return {
    ...alert,
    latitude: Number(alert.latitude),
    longitude: Number(alert.longitude),
    user: alert.user ? {
      ...alert.user,
      ...(alert.user.emergencyContacts ? { emergencyContacts: alert.user.emergencyContacts } : {}),
    } : null,
  };
}

/** List all SOS alerts with optional enum filters and pagination. */
async function listAdminSos(filters = {}, pagination = {}) {
  const where = {
    ...(filters.status ? { status: filters.status } : {}),
    ...(filters.category ? { category: filters.category } : {}),
  };
  const { skip, take } = pagination;
  const [alerts, total] = await Promise.all([
    prisma.sosAlert.findMany({
      where,
      orderBy: { createdAt: "desc" },
      select: LIST_SELECT,
      ...(typeof skip === "number" ? { skip } : {}),
      ...(typeof take === "number" ? { take } : {}),
    }),
    prisma.sosAlert.count({ where }),
  ]);
  return { alerts: alerts.map(serializeAlert), total };
}

/** Get one SOS with the owner's emergency contacts, or throw 404. */
async function getAdminSosById(id) {
  const alert = await prisma.sosAlert.findUnique({
    where: { id },
    select: DETAIL_SELECT,
  });
  if (!alert) throw new ServiceError("SOS alert not found.", 404);
  return serializeAlert(alert);
}

/** Resolve an ACTIVE SOS and notify its owner best-effort. */
async function resolveAdminSos(id, status = "RESOLVED", adminId) {
  const existing = await prisma.sosAlert.findUnique({
    where: { id },
    select: { id: true, userId: true, status: true },
  });
  if (!existing) throw new ServiceError("SOS alert not found.", 404);
  if (existing.status !== "ACTIVE") throw new ServiceError("Only active SOS alerts can be resolved.", 409);

  const resolvedAt = new Date();
  const result = await prisma.sosAlert.updateMany({
    where: { id, status: "ACTIVE" },
    data: { status, resolvedAt },
  });
  if (result.count === 0) {
    const current = await prisma.sosAlert.findUnique({ where: { id }, select: { id: true } });
    if (!current) throw new ServiceError("SOS alert not found.", 404);
    throw new ServiceError("Only active SOS alerts can be resolved.", 409);
  }

  const alert = await getAdminSosById(id);
  try {
    await notificationService.createNotification({
      userId: existing.userId,
      senderId: adminId,
      type: "SYSTEM",
      title: "Pembaruan SOS",
      message: "SOS Anda telah ditandai selesai oleh admin",
    });
  } catch (_error) {
    // A notification failure must not undo the status change.
    console.error("Failed to notify SOS owner about admin resolution.");
  }
  return alert;
}

module.exports = { listAdminSos, getAdminSosById, resolveAdminSos };
