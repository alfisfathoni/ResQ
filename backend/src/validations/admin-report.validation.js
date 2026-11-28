// Admin report query/body validation.

const INCIDENT_CATEGORIES = ["CRIME", "ACCIDENT", "FIRE", "MEDICAL", "DISASTER", "SUSPICIOUS", "OTHER", "HARASSMENT", "PUBLIC_FACILITY"];
const REPORT_STATUSES = ["SUBMITTED", "IN_REVIEW", "FORWARDED", "RESOLVED", "REJECTED"];

function validateAdminReportFilters(query = {}) {
  const errors = {};
  const data = {};
  if (query === null || typeof query !== "object" || Array.isArray(query)) {
    return { valid: false, errors: { _: "Query parameters must be an object." }, data };
  }
  for (const [field, allowed] of [["status", REPORT_STATUSES], ["category", INCIDENT_CATEGORIES]]) {
    if (query[field] === undefined) continue;
    const value = typeof query[field] === "string" ? query[field].trim() : "";
    if (!allowed.includes(value)) errors[field] = `${field} must be one of: ${allowed.join(", ")}.`;
    else data[field] = value;
  }
  return { valid: Object.keys(errors).length === 0, errors, data };
}

function validateAdminReportStatus(body = {}) {
  const errors = {};
  const data = {};
  if (body === null || typeof body !== "object" || Array.isArray(body)) {
    return { valid: false, errors: { _: "Request body must be a JSON object." }, data };
  }

  if (typeof body.status !== "string" || !REPORT_STATUSES.includes(body.status)) {
    errors.status = `Status must be one of: ${REPORT_STATUSES.join(", ")}.`;
  } else {
    data.status = body.status;
  }

  if (body.statusNote !== undefined) {
    if (body.statusNote === null) {
      data.statusNote = null;
    } else if (typeof body.statusNote !== "string") {
      errors.statusNote = "statusNote must be a string or null.";
    } else if (body.statusNote.length > 500) {
      errors.statusNote = "statusNote must be at most 500 characters.";
    } else {
      data.statusNote = body.statusNote.trim();
    }
  }
  return { valid: Object.keys(errors).length === 0, errors, data };
}

module.exports = {
  INCIDENT_CATEGORIES,
  REPORT_STATUSES,
  validateAdminReportFilters,
  validateAdminReportStatus,
};
