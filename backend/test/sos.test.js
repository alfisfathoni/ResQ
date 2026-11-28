const test = require("node:test");
const assert = require("node:assert/strict");
const { validateTriggerSos, validateResolveSos } = require("../src/validations/sos.validation");
const { loadModuleWithMocks } = require("../test-support/load-module-with-mocks");

const sosPath = require.resolve("../src/services/sos.service");
const notificationPath = require.resolve("../src/services/notification.service");
let existingAlert;
let updatedAlert;
let updateCount = 1;
const prisma = {
  sosAlert: {
    findUnique: async (args) => args.select?.userId
      ? existingAlert
      : updatedAlert,
    updateMany: async () => ({ count: updateCount }),
  },
};
const sosService = loadModuleWithMocks(sosPath, {
  [sosPath]: { "../config/prisma": prisma },
  [notificationPath]: { "../config/prisma": prisma },
});

test("SOS validators normalize coordinates and reject invalid category/status", () => {
  const trigger = validateTriggerSos({ category: "MEDICAL", latitude: "-6.2", longitude: "106.8" });
  assert.equal(trigger.valid, true);
  assert.equal(trigger.data.latitude, -6.2);
  assert.equal(validateTriggerSos({ category: "UNKNOWN", latitude: 0, longitude: 0 }).valid, false);
  assert.equal(validateResolveSos({ status: "CANCELLED" }).valid, true);
  assert.equal(validateResolveSos({ status: "ACTIVE" }).valid, false);
});

test("SOS resolve returns 404 when alert does not belong to caller", async () => {
  existingAlert = { id: "fixture-sos-id", userId: "different-user", status: "ACTIVE" };
  await assert.rejects(sosService.resolveSos("caller-id", "fixture-sos-id", "RESOLVED"), (error) => {
    assert.equal(error.statusCode, 404);
    return true;
  });
});

test("SOS resolve rejects non-active alert with 409", async () => {
  existingAlert = { id: "fixture-sos-id", userId: "owner-id", status: "RESOLVED" };
  await assert.rejects(sosService.resolveSos("owner-id", "fixture-sos-id", "CANCELLED"), (error) => {
    assert.equal(error.statusCode, 409);
    return true;
  });
});

test("SOS resolve updates active alert and serializes Decimal coordinates", async () => {
  existingAlert = { id: "fixture-sos-id", userId: "owner-id", status: "ACTIVE" };
  updatedAlert = {
    id: "fixture-sos-id", category: "FIRE", status: "CANCELLED",
    latitude: "-6.2000000", longitude: "106.8000000", message: null,
    createdAt: new Date("2026-01-01T00:00:00.000Z"), resolvedAt: new Date("2026-01-01T00:01:00.000Z"),
  };
  updateCount = 1;
  const alert = await sosService.resolveSos("owner-id", "fixture-sos-id", "CANCELLED");
  assert.equal(alert.status, "CANCELLED");
  assert.equal(alert.latitude, -6.2);
  assert.equal(alert.longitude, 106.8);
});

test("SOS resolve reports a concurrent state change with 409", async () => {
  existingAlert = { id: "fixture-sos-id", userId: "owner-id", status: "ACTIVE" };
  updateCount = 0;
  await assert.rejects(sosService.resolveSos("owner-id", "fixture-sos-id", "RESOLVED"), (error) => {
    assert.equal(error.statusCode, 409);
    return true;
  });
  updateCount = 1;
});
