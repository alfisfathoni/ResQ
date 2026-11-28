'use strict';

const fs = require('node:fs');
const path = require('node:path');

const FACILITIES_PATH = path.join(__dirname, '..', 'prisma', 'seed', 'facilities.json');
const BBOX = Object.freeze({ south: -6.8, west: 106.3, north: -5.9, east: 107.3 });
const TYPES = ['POLICE', 'HOSPITAL', 'CLINIC', 'FIRE_STATION', 'BUS_STOP', 'TRAIN_STATION'];
const MINIMUM_TOTAL = 80;
const MINIMUM_PER_TYPE = 8;

function distanceMeters(a, b) {
  const radians = (degrees) => degrees * Math.PI / 180;
  const dLat = radians(b.latitude - a.latitude);
  const dLon = radians(b.longitude - a.longitude);
  const lat1 = radians(a.latitude);
  const lat2 = radians(b.latitude);
  const h = Math.sin(dLat / 2) ** 2 + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLon / 2) ** 2;
  return 6371000 * 2 * Math.atan2(Math.sqrt(h), Math.sqrt(1 - h));
}

function inBounds(latitude, longitude) {
  return Number.isFinite(latitude) && Number.isFinite(longitude) &&
    latitude >= BBOX.south && latitude <= BBOX.north &&
    longitude >= BBOX.west && longitude <= BBOX.east;
}

function precisionDistribution(source) {
  const distribution = {};
  const re = /"(?:latitude|longitude)"\s*:\s*-?\d+(?:\.(\d+))?/g;
  for (const match of source.matchAll(re)) {
    const decimals = match[1] ? match[1].length : 0;
    const bucket = String(decimals);
    distribution[bucket] = (distribution[bucket] || 0) + 1;
  }
  return Object.fromEntries(Object.entries(distribution).sort((a, b) => Number(a[0]) - Number(b[0])));
}

function checkFacilities(records, source = JSON.stringify(records)) {
  const counts = Object.fromEntries(TYPES.map((type) => [type, 0]));
  const violations = {
    minimumTotal: records.length < MINIMUM_TOTAL ? 1 : 0,
    missingTypes: 0,
    belowMinimumPerType: 0,
    invalidItems: 0,
    emptyNames: 0,
    invalidTypes: 0,
    invalidCoordinates: 0,
    outsideCoordinateRange: 0,
    outsideBoundingBox: 0,
    duplicateNameAndType: 0,
    nearbyDuplicates: 0,
  };
  const seenNames = new Set();
  const validPoints = [];

  for (const item of records) {
    if (!item || typeof item !== 'object' || Array.isArray(item)) {
      violations.invalidItems += 1;
      continue;
    }
    if (typeof item.name !== 'string' || !item.name.trim()) violations.emptyNames += 1;
    if (!TYPES.includes(item.type)) violations.invalidTypes += 1;
    else counts[item.type] += 1;

    if (typeof item.latitude !== 'number' || typeof item.longitude !== 'number' || !Number.isFinite(item.latitude) || !Number.isFinite(item.longitude)) {
      violations.invalidCoordinates += 1;
    } else {
      if (item.latitude < -90 || item.latitude > 90 || item.longitude < -180 || item.longitude > 180) {
        violations.outsideCoordinateRange += 1;
      }
      if (!inBounds(item.latitude, item.longitude)) violations.outsideBoundingBox += 1;
      validPoints.push(item);
    }

    if (typeof item.name === 'string' && item.name.trim() && TYPES.includes(item.type)) {
      const key = `${item.type}::${item.name.normalize('NFKC').trim().toLowerCase()}`;
      if (seenNames.has(key)) violations.duplicateNameAndType += 1;
      else seenNames.add(key);
    }
  }

  violations.missingTypes = TYPES.filter((type) => counts[type] === 0).length;
  violations.belowMinimumPerType = TYPES.filter((type) => counts[type] < MINIMUM_PER_TYPE).length;
  for (let i = 0; i < validPoints.length; i += 1) {
    for (let j = i + 1; j < validPoints.length; j += 1) {
      const a = validPoints[i], b = validPoints[j];
      if (a.type === b.type && distanceMeters(a, b) < 30) violations.nearbyDuplicates += 1;
    }
  }

  return {
    total: records.length,
    counts,
    typeTargets: Object.fromEntries(TYPES.map((type) => [type, {
      count: counts[type],
      minimum: MINIMUM_PER_TYPE,
      meetsMinimum: counts[type] >= MINIMUM_PER_TYPE,
    }])),
    minimumTotal: MINIMUM_TOTAL,
    minimumPerType: MINIMUM_PER_TYPE,
    boundingBox: BBOX,
    precisionDistributionDecimalPlaces: precisionDistribution(source),
    violations,
    violationTotal: Object.values(violations).reduce((sum, count) => sum + count, 0),
  };
}

function main() {
  const source = fs.readFileSync(FACILITIES_PATH, 'utf8');
  const data = JSON.parse(source);
  if (!Array.isArray(data)) throw new TypeError('facilities.json must contain a JSON array.');
  const report = checkFacilities(data, source);
  process.stdout.write(`${JSON.stringify(report, null, 2)}\n`);
  if (report.violationTotal > 0) process.exitCode = 1;
}

if (require.main === module) {
  try { main(); }
  catch (error) {
    process.stderr.write(`Facility check failed (${error.name}).\n`);
    process.exitCode = 1;
  }
}

module.exports = { BBOX, MINIMUM_PER_TYPE, MINIMUM_TOTAL, TYPES, checkFacilities, distanceMeters, inBounds, precisionDistribution };
