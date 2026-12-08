// HTTP handlers for admin report moderation.

const { sendSuccess, sendPaginated, sendError } = require("../utils/response");
const { asyncHandler } = require("../utils/async-handler");
const { parsePagination, buildPaginationMeta } = require("../utils/pagination");
const adminReportService = require("../services/admin-report.service");
const {
  validateAdminReportFilters,
  validateAdminReportStatus,
} = require("../validations/admin-report.validation");

const list = asyncHandler(async (req, res) => {
  const validation = validateAdminReportFilters(req.query);
  if (!validation.valid) {
    return sendError(res, { statusCode: 422, message: "Validation failed.", errors: validation.errors });
  }
  const pagination = parsePagination(req.query);
  const { reports, total } = await adminReportService.listAdminReports(validation.data, pagination);
  return sendPaginated(res, {
    statusCode: 200,
    message: "Admin incident reports retrieved successfully.",
    data: reports,
    meta: buildPaginationMeta(pagination.page, pagination.limit, total),
  });
});

const detail = asyncHandler(async (req, res) => {
  const report = await adminReportService.getAdminReportById(req.params.id);
  return sendSuccess(res, { statusCode: 200, message: "Admin incident report retrieved successfully.", data: report });
});

const updateStatus = asyncHandler(async (req, res) => {
  const validation = validateAdminReportStatus(req.body);
  if (!validation.valid) {
    return sendError(res, { statusCode: 422, message: "Validation failed.", errors: validation.errors });
  }
  const report = await adminReportService.updateAdminReportStatus(req.params.id, validation.data, req.user.id);
  return sendSuccess(res, { statusCode: 200, message: "Incident report status updated successfully.", data: report });
});

const remove = asyncHandler(async (req, res) => {
  await adminReportService.deleteAdminReport(req.params.id);
  return sendSuccess(res, { statusCode: 200, message: "Incident report deleted successfully." });
});

module.exports = { list, detail, updateStatus, remove };
