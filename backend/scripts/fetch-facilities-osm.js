'use strict';

const fs = require('node:fs');
const path = require('node:path');

// Jabodetabek bounding box: south, west, north, east. It covers Jakarta,
// Bogor/Depok, Tangerang, and Bekasi (same bounds used by the seed validator).
const BBOX = Object.freeze({ south: -6.8, west: 106.3, north: -5.9, east: 107.3 });
const OVERPASS_URL = 'https://overpass-api.de/api/interpreter';
const USER_AGENT = 'ResQ-Backend-Facility-Importer/1.0 (OpenStreetMap Overpass import)';
const MAX_ATTEMPTS = 3;
const REQUEST_TIMEOUT_MS = 45000;
const PAUSE_BETWEEN_TYPES_MS = 1200;
const MINIMUM_TOTAL = 80;
const GRID_CELL_DEGREES = 0.05;
const TYPE_ORDER = ['POLICE', 'HOSPITAL', 'CLINIC', 'FIRE_STATION', 'BUS_STOP', 'TRAIN_STATION'];
const TYPE_LIMITS = Object.freeze({
  POLICE: 80,
  HOSPITAL: 80,
  CLINIC: 100,
  FIRE_STATION: 50,
  BUS_STOP: 200,
  TRAIN_STATION: 80,
});
const TYPE_SELECTORS = Object.freeze({
  POLICE: ['nwr["amenity"="police"]({bbox});'],
  HOSPITAL: ['nwr["amenity"="hospital"]({bbox});', 'nwr["healthcare"="hospital"]({bbox});'],
  CLINIC: [
    'nwr["amenity"="clinic"]({bbox});',
    'nwr["healthcare"~"^(clinic|centre)$"]({bbox});',
  ],
  FIRE_STATION: ['nwr["amenity"="fire_station"]({bbox});'],
  BUS_STOP: [
    'nwr["highway"="bus_stop"]({bbox});',
    'nwr["public_transport"="platform"]["bus"="yes"]({bbox});',
  ],
  TRAIN_STATION: [
    'nwr["railway"~"^(station|halt)$"]({bbox});',
    'nwr["station"~"^(subway|light_rail)$"]({bbox});',
    'nwr["public_transport"="station"]["railway"]({bbox});',
  ],
});

const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

function parseBoundingBox(argv = []) {
  const index = argv.indexOf('--bbox');
  if (index === -1) {
    if (argv.length) throw new TypeError('Only the --bbox option is accepted.');
    return BBOX;
  }
  const value = argv[index + 1];
  const parts = typeof value === 'string' ? value.split(',').map(Number) : [];
  if (parts.length !== 4 || parts.some((part) => !Number.isFinite(part))) {
    throw new TypeError('Expected --bbox south,west,north,east with four numeric values.');
  }
  const [south, west, north, east] = parts;
  if (south < -90 || north > 90 || west < -180 || east > 180 || south >= north || west >= east) {
    throw new RangeError('Invalid --bbox: coordinates must be in range and south/west must be below north/east.');
  }
  if (argv.some((arg, argIndex) => argIndex !== index && argIndex !== index + 1)) {
    throw new TypeError('Only the --bbox option is accepted.');
  }
  return Object.freeze({ south, west, north, east });
}

function buildQuery(type, bbox = BBOX) {
  const selectors = TYPE_SELECTORS[type];
  if (!selectors) throw new TypeError(`Unsupported FacilityType: ${type}`);
  const bboxText = `${bbox.south},${bbox.west},${bbox.north},${bbox.east}`;
  return `[out:json][timeout:40];(${selectors.map((s) => s.replaceAll('{bbox}', bboxText)).join('')});out center tags;`;
}

function classifyElement(element) {
  const tags = element?.tags || {};
  if (tags.amenity === 'police') return 'POLICE';
  if (tags.amenity === 'hospital' || tags.healthcare === 'hospital') return 'HOSPITAL';
  if (tags.amenity === 'clinic' || ['clinic', 'centre'].includes(tags.healthcare)) return 'CLINIC';
  if (tags.amenity === 'fire_station') return 'FIRE_STATION';
  if (tags.highway === 'bus_stop' || (tags.public_transport === 'platform' && tags.bus === 'yes')) return 'BUS_STOP';
  if (
    ['station', 'halt'].includes(tags.railway) ||
    ['subway', 'light_rail'].includes(tags.station) ||
    (tags.public_transport === 'station' && tags.railway)
  ) return 'TRAIN_STATION';
  return null;
}

function coordinatesForElement(element) {
  // Overpass gives node coordinates as lat/lon and area coordinates under center.
  // Ways/relations must use that supplied center; never calculate a center locally.
  if (element?.type === 'node') return { latitude: element.lat, longitude: element.lon };
  if (element?.center) return { latitude: element.center.lat, longitude: element.center.lon };
  return null;
}

function inBounds(latitude, longitude, bbox = BBOX) {
  return Number.isFinite(latitude) && Number.isFinite(longitude) &&
    latitude >= bbox.south && latitude <= bbox.north &&
    longitude >= bbox.west && longitude <= bbox.east;
}

function optionalAddress(tags) {
  if (tags['addr:full']) return String(tags['addr:full']).trim();
  const parts = [
    [tags['addr:housenumber'], tags['addr:street']].filter(Boolean).join(' '),
    tags['addr:suburb'], tags['addr:district'], tags['addr:city'], tags['addr:postcode'],
  ].filter(Boolean);
  return parts.length ? parts.join(', ') : undefined;
}

function mapElement(element, expectedType = classifyElement(element), bbox = BBOX) {
  const tags = element?.tags || {};
  const name = typeof tags.name === 'string' ? tags.name.trim() : (typeof tags['name:en'] === 'string' ? tags['name:en'].trim() : '');
  const coords = coordinatesForElement(element);
  if (!name || !expectedType || classifyElement(element) !== expectedType || !coords) return null;
  const latitude = Number(Number(coords.latitude).toFixed(6));
  const longitude = Number(Number(coords.longitude).toFixed(6));
  if (!inBounds(latitude, longitude, bbox)) return null;

  const facility = { name, type: expectedType };
  const address = optionalAddress(tags);
  const phone = String(tags.phone || tags['contact:phone'] || '').trim();
  if (address) facility.address = address;
  if (phone) facility.phone = phone;
  facility.latitude = latitude;
  facility.longitude = longitude;
  return facility;
}

function compareText(a, b) {
  const aa = a.normalize('NFKC').toLowerCase();
  const bb = b.normalize('NFKC').toLowerCase();
  return aa < bb ? -1 : aa > bb ? 1 : 0;
}

function compareFacilities(a, b) {
  const typeDelta = TYPE_ORDER.indexOf(a.type) - TYPE_ORDER.indexOf(b.type);
  if (typeDelta) return typeDelta;
  const nameDelta = compareText(a.name, b.name);
  if (nameDelta) return nameDelta;
  return compareText(`${a.latitude},${a.longitude}`, `${b.latitude},${b.longitude}`);
}

function compareOsmElements(a, b) {
  const aName = typeof a?.tags?.name === 'string' ? a.tags.name : (a?.tags?.['name:en'] || '');
  const bName = typeof b?.tags?.name === 'string' ? b.tags.name : (b?.tags?.['name:en'] || '');
  const nameDelta = compareText(aName, bName);
  if (nameDelta) return nameDelta;
  const aId = String(a?.id ?? '');
  const bId = String(b?.id ?? '');
  if (/^\d+$/.test(aId) && /^\d+$/.test(bId)) {
    const idDelta = BigInt(aId) < BigInt(bId) ? -1 : BigInt(aId) > BigInt(bId) ? 1 : 0;
    if (idDelta) return idDelta;
  } else {
    const idDelta = compareText(aId, bId);
    if (idDelta) return idDelta;
  }
  return compareText(a?.type || '', b?.type || '');
}

function distanceMeters(a, b) {
  const radians = (degrees) => degrees * Math.PI / 180;
  const dLat = radians(b.latitude - a.latitude);
  const dLon = radians(b.longitude - a.longitude);
  const lat1 = radians(a.latitude);
  const lat2 = radians(b.latitude);
  const haversine = Math.sin(dLat / 2) ** 2 + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLon / 2) ** 2;
  return 6371000 * 2 * Math.atan2(Math.sqrt(haversine), Math.sqrt(1 - haversine));
}

function deduplicateFacilities(records) {
  const sorted = [...records].sort(compareFacilities);
  const output = [];
  const seenNames = new Set();
  for (const record of sorted) {
    const nameKey = `${record.type}::${record.name.normalize('NFKC').trim().toLowerCase()}`;
    if (seenNames.has(nameKey)) continue;
    if (output.some((prior) => prior.type === record.type && distanceMeters(prior, record) < 30)) continue;
    seenNames.add(nameKey);
    output.push(record);
  }
  return output.sort(compareFacilities);
}

function selectSpatiallyDistributed(records, limit, bbox = BBOX) {
  if (records.length <= limit) return records;
  const cells = new Map();
  for (const record of records) {
    const row = Math.floor((record.latitude - bbox.south) / GRID_CELL_DEGREES);
    const column = Math.floor((record.longitude - bbox.west) / GRID_CELL_DEGREES);
    const key = `${row},${column}`;
    if (!cells.has(key)) cells.set(key, { row, column, records: [] });
    cells.get(key).records.push(record);
  }
  const orderedCells = [...cells.values()].sort((a, b) => a.row - b.row || a.column - b.column);
  for (const cell of orderedCells) cell.records.sort(compareFacilities);

  const selected = [];
  for (let depth = 0; selected.length < limit; depth += 1) {
    let foundAtDepth = false;
    for (const cell of orderedCells) {
      if (cell.records[depth]) {
        selected.push(cell.records[depth]);
        foundAtDepth = true;
        if (selected.length === limit) break;
      }
    }
    if (!foundAtDepth) break;
  }
  return selected.sort(compareFacilities);
}

function selectTypeElements(elements, type, limit = TYPE_LIMITS[type], bbox = BBOX) {
  const mapped = [...elements].sort(compareOsmElements).map((element) => mapElement(element, type, bbox)).filter(Boolean);
  return selectSpatiallyDistributed(deduplicateFacilities(mapped), limit, bbox);
}

async function fetchOverpass(type, fetchImpl = fetch, wait = sleep, bbox = BBOX) {
  const query = buildQuery(type, bbox);
  let lastError;
  for (let attempt = 1; attempt <= MAX_ATTEMPTS; attempt += 1) {
    const controller = new AbortController();
    const timeout = setTimeout(() => controller.abort(), REQUEST_TIMEOUT_MS);
    try {
      const response = await fetchImpl(OVERPASS_URL, {
        method: 'POST',
        headers: {
          'user-agent': USER_AGENT,
          accept: 'application/json',
          'content-type': 'application/x-www-form-urlencoded; charset=UTF-8',
        },
        body: new URLSearchParams({ data: query }).toString(),
        signal: controller.signal,
      });
      if (!response.ok) {
        const error = new Error(`Overpass returned HTTP ${response.status}`);
        error.retryable = response.status === 429 || response.status >= 500;
        throw error;
      }
      const payload = await response.json();
      if (!Array.isArray(payload.elements)) throw new Error('Overpass response did not include an elements array.');
      return payload.elements;
    } catch (error) {
      lastError = error;
      if (attempt === MAX_ATTEMPTS || error.retryable === false) break;
      await wait(700 * attempt);
    } finally {
      clearTimeout(timeout);
    }
  }
  throw new Error(`Overpass request for ${type} failed after ${MAX_ATTEMPTS} attempts (${lastError?.name || 'Error'}).`);
}

async function collectFacilities({ fetchImpl = fetch, wait = sleep, bbox = BBOX } = {}) {
  const all = [];
  const failures = [];
  for (let index = 0; index < TYPE_ORDER.length; index += 1) {
    const type = TYPE_ORDER[index];
    try {
      const elements = await fetchOverpass(type, fetchImpl, wait, bbox);
      all.push(...selectTypeElements(elements, type, TYPE_LIMITS[type], bbox));
    } catch (error) {
      failures.push({ type, message: error.message });
    }
    if (index < TYPE_ORDER.length - 1) await wait(PAUSE_BETWEEN_TYPES_MS);
  }
  const records = deduplicateFacilities(all);
  const counts = Object.fromEntries(TYPE_ORDER.map((type) => [type, records.filter((item) => item.type === type).length]));
  const missingTypes = TYPE_ORDER.filter((type) => counts[type] === 0);
  if (failures.length) {
    throw new Error(`Overpass failed for ${failures.map(({ type }) => type).join(', ')}. Other types returned ${records.length} facilities; no file was written.`);
  }
  if (records.length < MINIMUM_TOTAL || missingTypes.length) {
    throw new Error(`OSM result is incomplete: ${records.length} facilities; missing types: ${missingTypes.join(', ') || 'none'}. Seed file was not changed.`);
  }
  return { records, counts };
}

async function main() {
  const bbox = parseBoundingBox(process.argv.slice(2));
  const { records, counts } = await collectFacilities({ bbox });
  const output = path.join(__dirname, '..', 'prisma', 'seed', 'facilities.json');
  fs.writeFileSync(output, `${JSON.stringify(records, null, 2)}\n`);
  process.stdout.write(`${JSON.stringify({ total: records.length, counts, output: 'prisma/seed/facilities.json' }, null, 2)}\n`);
}

if (require.main === module) {
  main().catch((error) => {
    process.stderr.write(`Facility fetch failed: ${error.message}\n`);
    process.exitCode = 1;
  });
}

module.exports = {
  BBOX,
  GRID_CELL_DEGREES,
  TYPE_LIMITS,
  TYPE_ORDER,
  buildQuery,
  classifyElement,
  coordinatesForElement,
  deduplicateFacilities,
  distanceMeters,
  mapElement,
  inBounds,
  parseBoundingBox,
  selectSpatiallyDistributed,
  selectTypeElements,
  collectFacilities,
};
