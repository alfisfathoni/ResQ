// HTTP handler for the read-only admin user list.

const { sendPaginated, sendError } = require("../utils/response");
const { asyncHandler } = require("../utils/async-handler");
const { parsePagination, buildPaginationMeta } = require("../utils/pagination");
const { listAdminUsers } = require("../services/admin-user.service");
const { validateAdminUserFilters } = require("../validations/admin-user.validation");

const list = asyncHandler(async (req, res) => {
  const validation = validateAdminUserFilters(req.query);
  if (!validation.valid) {
    return sendError(res, { statusCode: 422, message: "Validation failed.", errors: validation.errors });
  }
  const pagination = parsePagination(req.query);
  const { users, total } = await listAdminUsers(validation.data, pagination);
  return sendPaginated(res, {
    statusCode: 200,
    message: "Admin users retrieved successfully.",
    data: users,
    meta: buildPaginationMeta(pagination.page, pagination.limit, total),
  });
});

module.exports = { list };
