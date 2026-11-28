// HTTP handler for the read-only admin statistics endpoint.

const { sendSuccess } = require("../utils/response");
const { asyncHandler } = require("../utils/async-handler");
const { getAdminStats } = require("../services/admin-stats.service");

const get = asyncHandler(async (_req, res) => {
  const stats = await getAdminStats();
  return sendSuccess(res, {
    statusCode: 200,
    message: "Admin dashboard statistics retrieved successfully.",
    data: stats,
  });
});

module.exports = { get };
