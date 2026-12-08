// Admin SOS request validation.
// Returns the shared { valid, errors, data } shape used by controllers.

const SOS_STATUSES = ["ACTIVE", "RESOLVED", "CANCELLED"];
const SOS_CATEGORIES = ["POLICE", "MEDICAL", "FIRE"];
const RESOLVE_STATUSES = ["RESOLVED", "CANCELLED"];

function validateAdminSosFilters(query = {}) {
  const errors = {};
  const data = {};
  if (query === null || typeof query !== "object" || Array.isArray(query)) {
    return { valid: false, errors: { _: "Query parameters must be an object." }, data };
  }

  for (const [field, allowed] of [["status", SOS_STATUSES], ["category", SOS_CATEGORIES]]) {
    if (query[field] === undefined) continue;
    if (typeof query[field] !== "string" || !query[field].trim()) {
      errors[field] = `${field} must be one of: ${allowed.join(", ")}.`;
      continue;
    }
    const value = query[field].trim();
    if (!allowed.includes(value)) {
      errors[field] = `${field} must be one of: ${allowed.join(", ")}.`;
    } else {
      data[field] = value;
    }
  }

  return { valid: Object.keys(errors).length === 0, errors, data };
}

function validateAdminResolveSos(body = {}) {
  const errors = {};
  const data = { status: "RESOLVED" };
  if (body === null || typeof body !== "object" || Array.isArray(body)) {
    return { valid: false, errors: { _: "Request body must be a JSON object." }, data: {} };
  }

  if (body.status !== undefined) {
    if (typeof body.status !== "string" || !RESOLVE_STATUSES.includes(body.status)) {
      errors.status = `Status must be one of: ${RESOLVE_STATUSES.join(", ")}.`;
    } else {
      data.status = body.status;
    }
  }

  return { valid: Object.keys(errors).length === 0, errors, data };
}

module.exports = {
  SOS_STATUSES,
  SOS_CATEGORIES,
  RESOLVE_STATUSES,
  validateAdminSosFilters,
  validateAdminResolveSos,
};
