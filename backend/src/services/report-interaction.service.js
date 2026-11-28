// Report interaction service: likes and comments on incident reports.
//
// Every operation first checks the parent report with the same visibility rule
// as GET /api/reports/:id: a report that does not exist, or is REJECTED and
// owned by someone else, answers 404 "Incident report not found." (ADMIN
// included).
//
// Likes are idempotent: liking twice or unliking a report that was never liked
// both succeed. Comments may be deleted by their author or by an ADMIN; any
// other user gets the same 404 as a missing comment.
//
// Privacy: comment authors are exposed through public fields only. When the
// report is anonymous, the report owner's own comments are shown without an
// author to everyone but the owner, so commenting does not unmask them.

const { Prisma } = require("@prisma/client");
const prisma = require("../config/prisma");
const { ServiceError } = require("../utils/service-error");

const HIDDEN_STATUS = "REJECTED";

// Public author fields (never password, email, phone or location).
const AUTHOR_FIELDS = {
  id: true,
  username: true,
  fullName: true,
  profilePicture: true,
};

const COMMENT_SELECT = {
  id: true,
  reportId: true,
  userId: true,
  content: true,
  createdAt: true,
  user: { select: AUTHOR_FIELDS },
};

/**
 * Load the parent report and enforce the detail visibility rule.
 * @param {string} viewerId
 * @param {string} reportId
 * @returns {Promise<{ id: string, userId: string, status: string, isAnonymous: boolean }>}
 */
async function getVisibleReport(viewerId, reportId) {
  const report = await prisma.incidentReport.findUnique({
    where: { id: reportId },
    select: { id: true, userId: true, status: true, isAnonymous: true },
  });

  if (!report || (report.status === HIDDEN_STATUS && report.userId !== viewerId)) {
    throw new ServiceError("Incident report not found.", 404);
  }

  return report;
}

/**
 * Shape a comment row for the API.
 * @param {object} comment - Loaded with COMMENT_SELECT.
 * @param {object} report - The parent report ({ userId, isAnonymous }).
 * @param {string} viewerId
 * @returns {object}
 */
function toPublicComment(comment, report, viewerId) {
  const { user, userId, ...rest } = comment;
  const isMine = userId === viewerId;
  const hideAuthor = report.isAnonymous && userId === report.userId && !isMine;

  return {
    ...rest,
    author: hideAuthor ? null : user,
    isMine,
  };
}

async function countLikes(reportId) {
  return prisma.reportLike.count({ where: { reportId } });
}

/**
 * Like a report. Idempotent: an existing like is kept as is.
 *
 * createMany + skipDuplicates becomes INSERT ... ON CONFLICT DO NOTHING, so
 * concurrent double-taps cannot hit the (reportId, userId) unique constraint.
 * @param {string} userId
 * @param {string} reportId
 * @returns {Promise<{ reportId: string, liked: true, likeCount: number }>}
 */
async function likeReport(userId, reportId) {
  await getVisibleReport(userId, reportId);

  await prisma.reportLike.createMany({
    data: [{ reportId, userId }],
    skipDuplicates: true,
  });

  return { reportId, liked: true, likeCount: await countLikes(reportId) };
}

/**
 * Remove the user's like from a report. Idempotent: no like is not an error.
 * @param {string} userId
 * @param {string} reportId
 * @returns {Promise<{ reportId: string, liked: false, likeCount: number }>}
 */
async function unlikeReport(userId, reportId) {
  await getVisibleReport(userId, reportId);

  await prisma.reportLike.deleteMany({ where: { reportId, userId } });

  return { reportId, liked: false, likeCount: await countLikes(reportId) };
}

/**
 * List a report's comments, oldest first.
 * @param {string} viewerId
 * @param {string} reportId
 * @param {{ skip: number, take: number }} pagination
 * @returns {Promise<{ comments: object[], total: number }>}
 */
async function getComments(viewerId, reportId, { skip = 0, take = 10 } = {}) {
  const report = await getVisibleReport(viewerId, reportId);
  const where = { reportId };

  const [comments, total] = await Promise.all([
    prisma.reportComment.findMany({
      where,
      orderBy: [{ createdAt: "asc" }, { id: "asc" }],
      select: COMMENT_SELECT,
      skip,
      take,
    }),
    prisma.reportComment.count({ where }),
  ]);

  return {
    comments: comments.map((comment) => toPublicComment(comment, report, viewerId)),
    total,
  };
}

/**
 * Add a comment to a report.
 * @param {string} userId
 * @param {string} reportId
 * @param {{ content: string }} data - Sanitized by validateCreateComment.
 * @returns {Promise<object>} The created comment.
 */
async function createComment(userId, reportId, data) {
  const report = await getVisibleReport(userId, reportId);

  try {
    const comment = await prisma.reportComment.create({
      data: { reportId, userId, content: data.content },
      select: COMMENT_SELECT,
    });
    return toPublicComment(comment, report, userId);
  } catch (error) {
    // The report was deleted between the visibility check and the insert.
    if (error instanceof Prisma.PrismaClientKnownRequestError && error.code === "P2003") {
      throw new ServiceError("Incident report not found.", 404);
    }
    throw error;
  }
}

/**
 * Delete a comment. Allowed for the comment's author or an ADMIN.
 *
 * A missing comment, a comment on another report, and a comment the requester
 * may not delete all answer 404 "Comment not found.".
 * @param {{ id: string, role: string }} requester - req.user.
 * @param {string} reportId
 * @param {string} commentId
 * @returns {Promise<void>}
 */
async function deleteComment(requester, reportId, commentId) {
  await getVisibleReport(requester.id, reportId);

  const comment = await prisma.reportComment.findUnique({
    where: { id: commentId },
    select: { id: true, reportId: true, userId: true },
  });

  const canDelete =
    comment &&
    comment.reportId === reportId &&
    (comment.userId === requester.id || requester.role === "ADMIN");

  if (!canDelete) {
    throw new ServiceError("Comment not found.", 404);
  }

  // deleteMany so a concurrent delete of the same comment is not a 500.
  await prisma.reportComment.deleteMany({ where: { id: commentId } });
}

module.exports = {
  likeReport,
  unlikeReport,
  getComments,
  createComment,
  deleteComment,
};
