// Admin user list query validation.

const USER_ROLES = ["USER", "ADMIN"];
const MAX_SEARCH_LENGTH = 255;

function validateAdminUserFilters(query = {}) {
  const errors = {};
  const data = {};
  if (query === null || typeof query !== "object" || Array.isArray(query)) {
    return { valid: false, errors: { _: "Query parameters must be an object." }, data };
  }

  if (query.q !== undefined) {
    if (typeof query.q !== "string") {
      errors.q = "q must be a string.";
    } else {
      const q = query.q.trim();
      if (q.length > MAX_SEARCH_LENGTH) errors.q = `q must be at most ${MAX_SEARCH_LENGTH} characters.`;
      else if (q) data.q = q;
    }
  }
  if (query.role !== undefined) {
    if (typeof query.role !== "string" || !USER_ROLES.includes(query.role.trim())) {
      errors.role = `role must be one of: ${USER_ROLES.join(", ")}.`;
    } else data.role = query.role.trim();
  }
  return { valid: Object.keys(errors).length === 0, errors, data };
}

module.exports = { USER_ROLES, validateAdminUserFilters };
