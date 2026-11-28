// Facility controller.
//
// Thin HTTP layer: validates input, delegates to the service, and shapes the
// response. No business logic here. Runs behind authenticate; handlers are
// wrapped with asyncHandler so ServiceErrors reach the global error handler.

const { sendSuccess, sendError } = require("../utils/response");
const { asyncHandler } = require("../utils/async-handler");
const facilityService = require("../services/facility.service");
const {
  validateNearbyQuery,
  validateCreateFacility,
  validateUpdateFacility,
} = require("../validations/facility.validation");

/**
 * GET /api/facilities?lat=&lng=&radiusKm=&type=&limit=
 */
const listNearby = asyncHandler(async (req, res) => {
  const { valid, errors, data } = validateNearbyQuery(req.query);
  if (!valid) {
    return sendError(res, {
      statusCode: 422,
      message: "Validation failed.",
      errors,
    });
  }

  const facilities = await facilityService.findNearby(data);

  return sendSuccess(res, {
    statusCode: 200,
    message: "Facilities retrieved successfully.",
    data: facilities,
  });
});

/**
 * GET /api/facilities/:id
 */
const detail = asyncHandler(async (req, res) => {
  const facility = await facilityService.getFacilityById(req.params.id);

  return sendSuccess(res, {
    statusCode: 200,
    message: "Facility retrieved successfully.",
    data: facility,
  });
});

const create = asyncHandler(async (req, res) => {
  const validation = validateCreateFacility(req.body);
  if (!validation.valid) {
    return sendError(res, { statusCode: 422, message: "Validation failed.", errors: validation.errors });
  }
  const facility = await facilityService.createFacility(validation.data);
  return sendSuccess(res, {
    statusCode: 201,
    message: "Facility created successfully.",
    data: facility,
  });
});

const update = asyncHandler(async (req, res) => {
  const validation = validateUpdateFacility(req.body);
  if (!validation.valid) {
    return sendError(res, { statusCode: 422, message: "Validation failed.", errors: validation.errors });
  }
  const facility = await facilityService.updateFacility(req.params.id, validation.data);
  return sendSuccess(res, { statusCode: 200, message: "Facility updated successfully.", data: facility });
});

const remove = asyncHandler(async (req, res) => {
  await facilityService.deleteFacility(req.params.id);
  return sendSuccess(res, { statusCode: 200, message: "Facility deleted successfully." });
});

module.exports = {
  listNearby,
  detail,
  create,
  update,
  remove,
};
