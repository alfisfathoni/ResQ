// Read-only admin user listing with a minimal public field selection.

const prisma = require("../config/prisma");

const ADMIN_USER_SELECT = {
  id: true,
  fullName: true,
  username: true,
  email: true,
  phoneNumber: true,
  role: true,
  isVerified: true,
  createdAt: true,
};

async function listAdminUsers(filters = {}, pagination = {}) {
  const where = {
    ...(filters.role ? { role: filters.role } : {}),
    ...(filters.q ? {
      OR: [
        { username: { contains: filters.q, mode: "insensitive" } },
        { fullName: { contains: filters.q, mode: "insensitive" } },
        { email: { contains: filters.q, mode: "insensitive" } },
      ],
    } : {}),
  };
  const { skip, take } = pagination;
  const [users, total] = await Promise.all([
    prisma.user.findMany({
      where,
      orderBy: [{ createdAt: "desc" }, { id: "asc" }],
      select: ADMIN_USER_SELECT,
      ...(typeof skip === "number" ? { skip } : {}),
      ...(typeof take === "number" ? { take } : {}),
    }),
    prisma.user.count({ where }),
  ]);
  return { users, total };
}

module.exports = { listAdminUsers };
