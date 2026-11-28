// HTTP handlers for the admin SOS endpoints.

const { sendSuccess, sendPaginated, sendError } = require("../utils/response");
const { asyncHandler } = require("../utils/async-handler");
const { parsePagination, buildPaginationMeta } = require("../utils/pagination");
const adminSosService = require("../services/admin-sos.service");
const {
  validateAdminSosFilters,
  validateAdminResolveSos,
} = require("../validations/admin-sos.validation");

const list = asyncHandler(async (req, res) => {
  const validation = validateAdminSosFilters(req.query);
  if (!validation.valid) {
    return sendError(res, { statusCode: 422, message: "Validation failed.", errors: validation.errors });
  }

  const pagination = parsePagination(req.query);
  const { alerts, total } = await adminSosService.listAdminSos(validation.data, pagination);
  return sendPaginated(res, {
    statusCode: 200,
    message: "Admin SOS alerts retrieved successfully.",
    data: alerts,
    meta: buildPaginationMeta(pagination.page, pagination.limit, total),
  });
});

const detail = asyncHandler(async (req, res) => {
  const alert = await adminSosService.getAdminSosById(req.params.id);
  return sendSuccess(res, {
    statusCode: 200,
    message: "Admin SOS alert retrieved successfully.",
    data: alert,
  });
});

const resolve = asyncHandler(async (req, res) => {
  const validation = validateAdminResolveSos(req.body);
  if (!validation.valid) {
    return sendError(res, { statusCode: 422, message: "Validation failed.", errors: validation.errors });
  }

  const alert = await adminSosService.resolveAdminSos(req.params.id, validation.data.status, req.user.id);
  return sendSuccess(res, {
    statusCode: 200,
    message: "SOS alert resolved by admin.",
    data: alert,
  });
});

module.exports = { list, detail, resolve };
