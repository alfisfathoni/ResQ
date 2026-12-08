// Report interaction controller: likes and comments.
//
// Thin HTTP layer: validates input, delegates to the service, shapes the
// response. ServiceErrors propagate to the global error handler.

const { sendSuccess, sendPaginated, sendError } = require("../utils/response");
const { asyncHandler } = require("../utils/async-handler");
const { parsePagination, buildPaginationMeta } = require("../utils/pagination");
const interactionService = require("../services/report-interaction.service");
const { validateCreateComment } = require("../validations/report-interaction.validation");

/**
 * POST /api/reports/:id/like — idempotent.
 */
const like = asyncHandler(async (req, res) => {
  const data = await interactionService.likeReport(req.user.id, req.params.id);

  return sendSuccess(res, {
    statusCode: 200,
    message: "Incident report liked.",
    data,
  });
});

/**
 * DELETE /api/reports/:id/like — idempotent.
 */
const unlike = asyncHandler(async (req, res) => {
  const data = await interactionService.unlikeReport(req.user.id, req.params.id);

  return sendSuccess(res, {
    statusCode: 200,
    message: "Incident report unliked.",
    data,
  });
});

/**
 * GET /api/reports/:id/comments
 */
const listComments = asyncHandler(async (req, res) => {
  const pagination = parsePagination(req.query);
  const { comments, total } = await interactionService.getComments(
    req.user.id,
    req.params.id,
    pagination
  );
  const meta = buildPaginationMeta(pagination.page, pagination.limit, total);

  return sendPaginated(res, {
    statusCode: 200,
    message: "Comments retrieved successfully.",
    data: comments,
    meta,
  });
});

/**
 * POST /api/reports/:id/comments
 */
const createComment = asyncHandler(async (req, res) => {
  const { valid, errors, data } = validateCreateComment(req.body);
  if (!valid) {
    return sendError(res, {
      statusCode: 422,
      message: "Validation failed.",
      errors,
    });
  }

  const comment = await interactionService.createComment(req.user.id, req.params.id, data);

  return sendSuccess(res, {
    statusCode: 201,
    message: "Comment created successfully.",
    data: comment,
  });
});

/**
 * DELETE /api/reports/:id/comments/:commentId — author or ADMIN.
 */
const deleteComment = asyncHandler(async (req, res) => {
  await interactionService.deleteComment(req.user, req.params.id, req.params.commentId);

  return sendSuccess(res, {
    statusCode: 200,
    message: "Comment deleted successfully.",
  });
});

module.exports = {
  like,
  unlike,
  listComments,
  createComment,
  deleteComment,
};
