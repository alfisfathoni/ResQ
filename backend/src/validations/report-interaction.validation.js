// Report like/comment request validation.
//
// Same hand-rolled pattern as the other validators: each returns
// { valid, errors, data } with `data` holding sanitized values.

// Matches ReportComment.content @db.VarChar(500) in prisma/schema.prisma.
const MAX_COMMENT_LENGTH = 500;

/**
 * Validate the body of POST /api/reports/:id/comments.
 *
 * `content` is required, trimmed, and at most 500 characters. Length is
 * counted in Unicode code points (Array.from), the same unit PostgreSQL uses
 * for VARCHAR(500), so an accepted comment always fits the column.
 * @param {object} body
 * @returns {{ valid: boolean, errors: Record<string,string>, data: { content?: string } }}
 */
function validateCreateComment(body) {
  const errors = {};
  const data = {};
  const content = body?.content;

  if (typeof content !== "string" || content.trim().length === 0) {
    errors.content = "Content is required and must be a non-empty string.";
  } else {
    const trimmed = content.trim();
    if (Array.from(trimmed).length > MAX_COMMENT_LENGTH) {
      errors.content = `Content must be at most ${MAX_COMMENT_LENGTH} characters.`;
    } else {
      data.content = trimmed;
    }
  }

  return {
    valid: Object.keys(errors).length === 0,
    errors,
    data,
  };
}

module.exports = {
  MAX_COMMENT_LENGTH,
  validateCreateComment,
};
