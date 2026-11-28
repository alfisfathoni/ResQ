// Hotspot query validation.

const DEFAULT_RADIUS_KM = 5;
const MAX_RADIUS_KM = 50;
const DEFAULT_DAYS = 30;
const MAX_DAYS = 365;

function parseNumber(value, min, max) {
  const number = typeof value === "number"
    ? value
    : (typeof value === "string" && value.trim() ? Number(value) : NaN);
  return Number.isFinite(number) && number >= min && number <= max ? number : null;
}

function validateHotspotQuery(query = {}) {
  const errors = {};
  const data = { radiusKm: DEFAULT_RADIUS_KM, days: DEFAULT_DAYS };
  if (query === null || typeof query !== "object" || Array.isArray(query)) {
    return { valid: false, errors: { _: "Query parameters must be an object." }, data };
  }

  for (const [field, minimum, maximum] of [["lat", -90, 90], ["lng", -180, 180]]) {
    const value = parseNumber(query[field], minimum, maximum);
    if (value === null) errors[field] = `${field} is required and must be between ${minimum} and ${maximum}.`;
    else data[field] = value;
  }

  if (query.radiusKm !== undefined) {
    const radiusKm = parseNumber(query.radiusKm, 0, MAX_RADIUS_KM);
    if (radiusKm === null || radiusKm === 0) {
      errors.radiusKm = `radiusKm must be greater than 0 and at most ${MAX_RADIUS_KM}.`;
    } else data.radiusKm = radiusKm;
  }

  if (query.days !== undefined) {
    const days = parseNumber(query.days, 1, MAX_DAYS);
    if (days === null || !Number.isInteger(days)) {
      errors.days = `days must be an integer between 1 and ${MAX_DAYS}.`;
    } else data.days = days;
  }

  return { valid: Object.keys(errors).length === 0, errors, data };
}

module.exports = {
  DEFAULT_RADIUS_KM,
  MAX_RADIUS_KM,
  DEFAULT_DAYS,
  MAX_DAYS,
  validateHotspotQuery,
};
