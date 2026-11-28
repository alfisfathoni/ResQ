// Anonymous report-density aggregates for the map.

const { Prisma } = require("@prisma/client");
const prisma = require("../config/prisma");
const { boundingBoxConditions, haversineKmSql } = require("../utils/geo");

const GRID_DEGREES = 0.005;
const HIGH_THRESHOLD = 10;
const MEDIUM_THRESHOLD = 4;
const MAX_HOTSPOT_CELLS = 200;
const REJECTED_STATUS = "REJECTED";

function buildHotspotsQuery({ lat, lng, radiusKm, days, now = new Date() }) {
  const latitude = Prisma.sql`r."latitude"`;
  const longitude = Prisma.sql`r."longitude"`;
  const conditions = boundingBoxConditions(latitude, longitude, lat, lng, radiusKm);
  conditions.push(Prisma.sql`r."status" <> CAST(${REJECTED_STATUS} AS "report_status")`);
  conditions.push(Prisma.sql`r."created_at" >= ${new Date(now.getTime() - days * 24 * 60 * 60 * 1000)}`);

  const distance = haversineKmSql(latitude, longitude, lat, lng);
  const where = Prisma.join(conditions, " AND ");
  return Prisma.sql`
    WITH "nearby_reports" AS (
      SELECT
        r."latitude",
        r."longitude",
        r."category",
        ROUND(r."latitude" / CAST(${GRID_DEGREES} AS DECIMAL)) AS "latitude_cell",
        ROUND(r."longitude" / CAST(${GRID_DEGREES} AS DECIMAL)) AS "longitude_cell",
        ${distance} AS "distance_km"
      FROM "incident_report" r
      WHERE ${where}
    ),
    "within_radius" AS (
      SELECT *
      FROM "nearby_reports"
      WHERE "distance_km" <= ${radiusKm}::double precision
    ),
    "ranked_categories" AS (
      SELECT
        "latitude_cell",
        "longitude_cell",
        "category",
        COUNT(*) AS "category_count",
        ROW_NUMBER() OVER (
          PARTITION BY "latitude_cell", "longitude_cell"
          ORDER BY COUNT(*) DESC, "category" ASC
        ) AS "category_rank"
      FROM "within_radius"
      GROUP BY "latitude_cell", "longitude_cell", "category"
    )
    SELECT
      AVG(n."latitude")::double precision AS "latitude",
      AVG(n."longitude")::double precision AS "longitude",
      COUNT(*)::int AS "count",
      c."category"::text AS "topCategory",
      CASE
        WHEN COUNT(*) >= ${HIGH_THRESHOLD} THEN 'HIGH'
        WHEN COUNT(*) >= ${MEDIUM_THRESHOLD} THEN 'MEDIUM'
        ELSE 'LOW'
      END AS "level"
    FROM "within_radius" n
    JOIN "ranked_categories" c
      ON c."latitude_cell" = n."latitude_cell"
      AND c."longitude_cell" = n."longitude_cell"
      AND c."category_rank" = 1
    GROUP BY n."latitude_cell", n."longitude_cell", c."category"
    ORDER BY COUNT(*) DESC, n."latitude_cell" ASC, n."longitude_cell" ASC
    LIMIT ${MAX_HOTSPOT_CELLS}`;
}

async function getHotspots(filters) {
  const query = buildHotspotsQuery(filters);
  const rows = await prisma.$queryRaw(query);
  return rows.map((row) => ({
    latitude: Number(row.latitude),
    longitude: Number(row.longitude),
    count: Number(row.count),
    topCategory: row.topCategory,
    level: row.level,
  }));
}

module.exports = {
  GRID_DEGREES,
  HIGH_THRESHOLD,
  MEDIUM_THRESHOLD,
  MAX_HOTSPOT_CELLS,
  buildHotspotsQuery,
  getHotspots,
};
