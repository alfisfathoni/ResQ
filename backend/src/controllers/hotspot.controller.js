// HTTP handler for the authenticated hotspots endpoint.

const { sendSuccess, sendError } = require("../utils/response");
const { asyncHandler } = require("../utils/async-handler");
const { getHotspots } = require("../services/hotspot.service");
const { validateHotspotQuery } = require("../validations/hotspot.validation");

const list = asyncHandler(async (req, res) => {
  const validation = validateHotspotQuery(req.query);
  if (!validation.valid) {
    return sendError(res, {
      statusCode: 422,
      message: "Validation failed.",
      errors: validation.errors,
    });
  }
  const hotspots = await getHotspots(validation.data);
  return sendSuccess(res, {
    statusCode: 200,
    message: "Report hotspots retrieved successfully.",
    data: hotspots,
  });
});

module.exports = { list };
