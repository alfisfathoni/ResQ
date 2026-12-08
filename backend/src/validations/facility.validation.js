// Facility request validation.
//
// Plain validators (no external library). Each function returns:
//   { valid: boolean, errors: { field: "message" }, data: { ...cleanValues } }
// `data` only contains values that passed validation, already normalized.

// Mirrors enum FacilityType in prisma/schema.prisma.
const FACILITY_TYPES = [
  "POLICE",
  "HOSPITAL",
  "CLINIC",
  "FIRE_STATION",
  "BUS_STOP",
  "TRAIN_STATION",
];

const DEFAULT_RADIUS_KM = 5;
const MAX_RADIUS_KM = 50;
const DEFAULT_LIMIT = 30;
const MAX_LIMIT = 100;
const MAX_FACILITY_NAME_LENGTH = 255;
const MAX_FACILITY_PHONE_LENGTH = 30;

/**
 * Parse a number given as a number or numeric string, within [min, max].
 * @param {*} value
 * @param {number} min
 * @param {number} max
 * @returns {number|null} The number, or null when missing/invalid/out of range.
 */
function parseNumber(value, min, max) {
  let num;
  if (typeof value === "number") {
    num = value;
  } else if (typeof value === "string" && value.trim() !== "") {
    num = Number(value);
  } else {
    return null;
  }
  if (!Number.isFinite(num)) return null;
  if (num < min || num > max) return null;
  return num;
}

/**
 * Validate the GET /api/facilities query string.
 *
 * - lat, lng: required (-90..90, -180..180).
 * - radiusKm: optional, > 0 and <= 50 (default 5).
 * - type: optional, one or more FacilityType values, comma-separated
 *   (`type=POLICE,HOSPITAL`) and/or repeated (`type=POLICE&type=HOSPITAL`).
 *   Duplicates are removed.
 * - limit: optional integer 1..100 (default 30).
 *
 * @param {object} query - req.query
 * @returns {{ valid: boolean, errors: Record<string,string>, data: { lat?: number, lng?: number, radiusKm: number, types?: string[], limit: number } }}
 */
function validateNearbyQuery(query = {}) {
  const errors = {};
  const data = { radiusKm: DEFAULT_RADIUS_KM, limit: DEFAULT_LIMIT };

  const has = (key) =>
    query[key] !== undefined && query[key] !== null && query[key] !== "";

  if (!has("lat")) {
    errors.lat = "lat is required.";
  } else {
    const lat = parseNumber(query.lat, -90, 90);
    if (lat === null) errors.lat = "lat must be a decimal between -90 and 90.";
    else data.lat = lat;
  }

  if (!has("lng")) {
    errors.lng = "lng is required.";
  } else {
    const lng = parseNumber(query.lng, -180, 180);
    if (lng === null) errors.lng = "lng must be a decimal between -180 and 180.";
    else data.lng = lng;
  }

  if (has("radiusKm")) {
    const radius = parseNumber(query.radiusKm, 0, MAX_RADIUS_KM);
    if (radius === null || radius <= 0) {
      errors.radiusKm = `radiusKm must be a number greater than 0 and at most ${MAX_RADIUS_KM}.`;
    } else {
      data.radiusKm = radius;
    }
  }

  if (has("type")) {
    const raw = Array.isArray(query.type) ? query.type : [query.type];
    if (!raw.every((v) => typeof v === "string")) {
      errors.type = "type must be a comma-separated list of facility types.";
    } else {
      const types = raw
        .flatMap((v) => v.split(","))
        .map((v) => v.trim())
        .filter((v) => v.length > 0);
      const invalid = types.filter((t) => !FACILITY_TYPES.includes(t));
      if (types.length === 0) {
        errors.type = "type must contain at least one facility type.";
      } else if (invalid.length > 0) {
        errors.type = `Invalid type: ${invalid.join(", ")}. Allowed: ${FACILITY_TYPES.join(", ")}.`;
      } else {
        data.types = [...new Set(types)];
      }
    }
  }

  if (has("limit")) {
    const limit = Number(query.limit);
    if (!Number.isInteger(limit) || limit < 1 || limit > MAX_LIMIT) {
      errors.limit = `limit must be an integer between 1 and ${MAX_LIMIT}.`;
    } else {
      data.limit = limit;
    }
  }

  return {
    valid: Object.keys(errors).length === 0,
    errors,
    data,
  };
}

function validateCreateFacility(body = {}) {
  const errors = {};
  const data = {};
  if (body === null || typeof body !== "object" || Array.isArray(body)) {
    return { valid: false, errors: { _: "Request body must be a JSON object." }, data };
  }

  const name = typeof body.name === "string" ? body.name.trim() : "";
  if (!name) errors.name = "name is required.";
  else if (name.length > MAX_FACILITY_NAME_LENGTH) errors.name = `name must be at most ${MAX_FACILITY_NAME_LENGTH} characters.`;
  else data.name = name;

  if (typeof body.type !== "string" || !FACILITY_TYPES.includes(body.type)) {
    errors.type = `type must be one of: ${FACILITY_TYPES.join(", ")}.`;
  } else data.type = body.type;

  for (const field of ["latitude", "longitude"]) {
    const min = field === "latitude" ? -90 : -180;
    const max = field === "latitude" ? 90 : 180;
    const value = parseNumber(body[field], min, max);
    if (value === null) errors[field] = `${field} must be a number between ${min} and ${max}.`;
    else data[field] = value;
  }

  const optional = validateOptionalFacilityFields(body, data, errors);
  return { valid: Object.keys(errors).length === 0, errors, data: optional };
}

function validateOptionalFacilityFields(body, data, errors) {
  for (const field of ["address", "phone"]) {
    if (body[field] === undefined) continue;
    if (body[field] === null) {
      data[field] = null;
      continue;
    }
    if (typeof body[field] !== "string") {
      errors[field] = `${field} must be a string or null.`;
      continue;
    }
    const value = body[field].trim();
    if (field === "phone" && value.length > MAX_FACILITY_PHONE_LENGTH) {
      errors.phone = `phone must be at most ${MAX_FACILITY_PHONE_LENGTH} characters.`;
    } else data[field] = value || null;
  }
  return data;
}

function validateUpdateFacility(body = {}) {
  const errors = {};
  const data = {};
  if (body === null || typeof body !== "object" || Array.isArray(body)) {
    return { valid: false, errors: { _: "Request body must be a JSON object." }, data };
  }

  if (body.name !== undefined) {
    const name = typeof body.name === "string" ? body.name.trim() : "";
    if (!name) errors.name = "name cannot be empty.";
    else if (name.length > MAX_FACILITY_NAME_LENGTH) errors.name = `name must be at most ${MAX_FACILITY_NAME_LENGTH} characters.`;
    else data.name = name;
  }
  if (body.type !== undefined) {
    if (typeof body.type !== "string" || !FACILITY_TYPES.includes(body.type)) {
      errors.type = `type must be one of: ${FACILITY_TYPES.join(", ")}.`;
    } else data.type = body.type;
  }
  for (const field of ["latitude", "longitude"]) {
    if (body[field] === undefined) continue;
    const min = field === "latitude" ? -90 : -180;
    const max = field === "latitude" ? 90 : 180;
    const value = parseNumber(body[field], min, max);
    if (value === null) errors[field] = `${field} must be a number between ${min} and ${max}.`;
    else data[field] = value;
  }
  validateOptionalFacilityFields(body, data, errors);

  if (Object.keys(data).length === 0 && Object.keys(errors).length === 0) {
    errors._ = "Provide at least one facility field to update.";
  }
  return { valid: Object.keys(errors).length === 0, errors, data };
}

module.exports = {
  FACILITY_TYPES,
  DEFAULT_RADIUS_KM,
  MAX_RADIUS_KM,
  DEFAULT_LIMIT,
  MAX_LIMIT,
  validateNearbyQuery,
  validateCreateFacility,
  validateUpdateFacility,
};
