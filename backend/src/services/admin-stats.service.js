// Read-only aggregate counts for the admin dashboard.

const prisma = require("../config/prisma");

const REPORT_STATUSES = ["SUBMITTED", "IN_REVIEW", "FORWARDED", "RESOLVED", "REJECTED"];
const REPORT_CATEGORIES = ["CRIME", "ACCIDENT", "FIRE", "MEDICAL", "DISASTER", "SUSPICIOUS", "OTHER", "HARASSMENT", "PUBLIC_FACILITY"];
const SOS_STATUSES = ["ACTIVE", "RESOLVED", "CANCELLED"];
const SOS_CATEGORIES = ["POLICE", "MEDICAL", "FIRE"];
const FACILITY_TYPES = ["POLICE", "HOSPITAL", "CLINIC", "FIRE_STATION", "BUS_STOP", "TRAIN_STATION"];

function countsByEnum(values, groups, field) {
  const counts = Object.fromEntries(values.map((value) => [value, 0]));
  for (const group of groups) counts[group[field]] = group._count._all;
  return counts;
}

/** Return all dashboard totals and enum groups with missing values set to zero. */
async function getAdminStats() {
  const now = new Date();
  const last24h = new Date(now.getTime() - 24 * 60 * 60 * 1000);
  const last7Days = new Date(now.getTime() - 7 * 24 * 60 * 60 * 1000);

  const [
    usersTotal, usersVerified, usersNewLast7Days,
    reportsTotal, reportsLast24h, reportsLast7Days, reportsByStatus, reportsByCategory,
    sosTotal, sosActive, sosLast24h, sosByStatus, sosByCategory,
    facilitiesTotal, facilitiesByType,
  ] = await Promise.all([
    prisma.user.count({ where: { role: "USER" } }),
    prisma.user.count({ where: { role: "USER", isVerified: true } }),
    prisma.user.count({ where: { role: "USER", createdAt: { gte: last7Days } } }),
    prisma.incidentReport.count(),
    prisma.incidentReport.count({ where: { createdAt: { gte: last24h } } }),
    prisma.incidentReport.count({ where: { createdAt: { gte: last7Days } } }),
    prisma.incidentReport.groupBy({ by: ["status"], _count: { _all: true } }),
    prisma.incidentReport.groupBy({ by: ["category"], _count: { _all: true } }),
    prisma.sosAlert.count(),
    prisma.sosAlert.count({ where: { status: "ACTIVE" } }),
    prisma.sosAlert.count({ where: { createdAt: { gte: last24h } } }),
    prisma.sosAlert.groupBy({ by: ["status"], _count: { _all: true } }),
    prisma.sosAlert.groupBy({ by: ["category"], _count: { _all: true } }),
    prisma.facility.count(),
    prisma.facility.groupBy({ by: ["type"], _count: { _all: true } }),
  ]);

  return {
    users: { total: usersTotal, verified: usersVerified, newLast7Days: usersNewLast7Days },
    reports: {
      total: reportsTotal,
      last24h: reportsLast24h,
      last7Days: reportsLast7Days,
      byStatus: countsByEnum(REPORT_STATUSES, reportsByStatus, "status"),
      byCategory: countsByEnum(REPORT_CATEGORIES, reportsByCategory, "category"),
    },
    sos: {
      total: sosTotal,
      active: sosActive,
      last24h: sosLast24h,
      byStatus: countsByEnum(SOS_STATUSES, sosByStatus, "status"),
      byCategory: countsByEnum(SOS_CATEGORIES, sosByCategory, "category"),
    },
    facilities: {
      total: facilitiesTotal,
      byType: countsByEnum(FACILITY_TYPES, facilitiesByType, "type"),
    },
  };
}

module.exports = { getAdminStats };
