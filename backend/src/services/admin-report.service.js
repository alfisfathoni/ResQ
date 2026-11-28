// Admin report moderation. Report deletion delegates to the existing report
// and media services so their ownership checks and cleanup behavior are reused.

const prisma = require("../config/prisma");
const { ServiceError } = require("../utils/service-error");
const reportService = require("./report.service");
const reportMediaService = require("./report-media.service");
const notificationService = require("./notification.service");

const REPORT_FIELDS = {
  id: true,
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
const AUTHOR_SELECT = { id: true, fullName: true, username: true, phoneNumber: true };
const LIST_SELECT = { ...REPORT_FIELDS, user: { select: AUTHOR_SELECT } };
const DETAIL_SELECT = {
  ...REPORT_FIELDS,
  user: { select: AUTHOR_SELECT },
  media: {
    orderBy: { createdAt: "asc" },
    select: { id: true, mediaUrl: true, mediaType: true, createdAt: true },
  },
};
const STATUS_LABELS = {
  SUBMITTED: "Diajukan",
  IN_REVIEW: "Sedang ditinjau",
  FORWARDED: "Diteruskan",
  RESOLVED: "Selesai",
  REJECTED: "Ditolak",
};

function serializeAdminReport(report) {
  if (!report) return report;
  const { user, ...fields } = report;
  return {
    ...fields,
    latitude: Number(report.latitude),
    longitude: Number(report.longitude),
    author: user ? { ...user } : null,
  };
}

async function listAdminReports(filters = {}, pagination = {}) {
  const where = {
    ...(filters.status ? { status: filters.status } : {}),
    ...(filters.category ? { category: filters.category } : {}),
  };
  const { skip, take } = pagination;
  const [reports, total] = await Promise.all([
    prisma.incidentReport.findMany({
      where,
      orderBy: [{ createdAt: "desc" }, { id: "asc" }],
      select: LIST_SELECT,
      ...(typeof skip === "number" ? { skip } : {}),
      ...(typeof take === "number" ? { take } : {}),
    }),
    prisma.incidentReport.count({ where }),
  ]);
  return { reports: reports.map(serializeAdminReport), total };
}

async function getAdminReportById(id) {
  const report = await prisma.incidentReport.findUnique({ where: { id }, select: DETAIL_SELECT });
  if (!report) throw new ServiceError("Incident report not found.", 404);
  return serializeAdminReport(report);
}

async function updateAdminReportStatus(id, updates, adminId) {
  const existing = await prisma.incidentReport.findUnique({
    where: { id },
    select: { id: true, userId: true, status: true },
  });
  if (!existing) throw new ServiceError("Incident report not found.", 404);

  const report = await prisma.incidentReport.update({
    where: { id },
    data: {
      status: updates.status,
      ...(updates.statusNote !== undefined ? { statusNote: updates.statusNote } : {}),
    },
    select: DETAIL_SELECT,
  });

  if (existing.status !== report.status) {
    const noteText = updates.statusNote ? ` Catatan admin: ${updates.statusNote}` : "";
    try {
      await notificationService.createNotification({
        userId: existing.userId,
        senderId: adminId,
        type: "REPORT",
        title: "Pembaruan status laporan",
        message: `Status laporan Anda berubah menjadi: ${STATUS_LABELS[report.status]}.${noteText}`,
      });
    } catch (_error) {
      console.error("Failed to notify report author about admin status change.");
    }
  }
  return serializeAdminReport(report);
}

async function deleteAdminReport(id) {
  const existing = await prisma.incidentReport.findUnique({
    where: { id },
    select: { id: true, userId: true },
  });
  if (!existing) throw new ServiceError("Incident report not found.", 404);

  // Reuse the existing media service so Cloudinary assets are removed
  // best-effort before the report service deletes the row and cascaded records.
  const { media } = await reportMediaService.getMedia(existing.userId, id);
  for (const item of media) {
    await reportMediaService.deleteMedia(existing.userId, id, item.id);
  }
  await reportService.deleteReport(existing.userId, id);
}

module.exports = {
  listAdminReports,
  getAdminReportById,
  updateAdminReportStatus,
  deleteAdminReport,
};
