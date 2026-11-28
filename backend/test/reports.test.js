const test = require("node:test");
const assert = require("node:assert/strict");
const { validateCreateReport, validateFeedQuery } = require("../src/validations/report.validation");
const { loadModuleWithMocks } = require("../test-support/load-module-with-mocks");

const reportPath = require.resolve("../src/services/report.service");
let currentReport;
const prisma = {
  incidentReport: {
    findUnique: async (args) => {
      assert.equal(args.where.id, "fixture-report-id");
      return currentReport;
    },
  },
};
const reportService = loadModuleWithMocks(reportPath, {
  [reportPath]: { "../config/prisma": prisma },
});

function fixtureReport(overrides = {}) {
  return {
    id: "fixture-report-id",
    userId: "owner-id",
    category: "MEDICAL",
    title: "Fixture report",
    description: null,
    latitude: "-6.2000000",
    longitude: "106.8000000",
    status: "SUBMITTED",
    statusNote: null,
    isAnonymous: false,
    createdAt: new Date("2026-01-01T00:00:00.000Z"),
    updatedAt: new Date("2026-01-01T00:00:00.000Z"),
    user: { id: "owner-id", username: "owner", fullName: "Fixture Owner", profilePicture: null },
    media: [],
    _count: { likes: 0, comments: 0 },
    likes: [],
    ...overrides,
  };
}

test("report validator accepts valid input and prevents clients setting status", () => {
  const valid = validateCreateReport({
    category: "MEDICAL", title: "  Example  ", latitude: "-6.2", longitude: "106.8",
  });
  assert.equal(valid.valid, true);
  assert.equal(valid.data.title, "Example");
  assert.equal(valid.data.latitude, -6.2);
  assert.equal(validateCreateReport({
    category: "MEDICAL", title: "Example", latitude: -6.2, longitude: 106.8, status: "RESOLVED",
  }).valid, false);
});

test("report feed validator rejects REJECTED and incomplete location filters", () => {
  assert.equal(validateFeedQuery({ status: "SUBMITTED", days: "7" }).valid, true);
  assert.equal(validateFeedQuery({ status: "REJECTED" }).valid, false);
  assert.equal(validateFeedQuery({ lat: "-6.2" }).valid, false);
  assert.equal(validateFeedQuery({ lat: "-6.2", lng: "106.8", radiusKm: "51" }).valid, false);
});

test("anonymous report detail hides author and converts Decimal coordinates", async () => {
  currentReport = fixtureReport({ isAnonymous: true });
  const report = await reportService.getReportById("viewer-id", "fixture-report-id");
  assert.equal(report.author, null);
  assert.equal(report.userId, null);
  assert.equal(report.isMine, false);
  assert.equal(report.latitude, -6.2);
  assert.equal(report.longitude, 106.8);
});

test("owner can read their REJECTED report; other users receive 404", async () => {
  currentReport = fixtureReport({ status: "REJECTED", isAnonymous: true });
  await assert.rejects(reportService.getReportById("viewer-id", "fixture-report-id"), (error) => {
    assert.equal(error.statusCode, 404);
    return true;
  });
  const report = await reportService.getReportById("owner-id", "fixture-report-id");
  assert.equal(report.status, "REJECTED");
  assert.equal(report.author.id, "owner-id");
  assert.equal(report.isMine, true);
});
