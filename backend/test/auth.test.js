const test = require("node:test");
const assert = require("node:assert/strict");

// Test-only keys; tests neither read nor write .env.
process.env.JWT_SECRET = "t13-test-access-key-not-for-use";
process.env.JWT_REFRESH_SECRET = "t13-test-refresh-key-not-for-use";
process.env.JWT_EMAIL_VERIFICATION_SECRET = "t13-test-email-key-not-for-use";
process.env.JWT_PASSWORD_RESET_SECRET = "t13-test-reset-key-not-for-use";

const { validateRegister, validateLogin } = require("../src/validations/auth.validation");
const { signAccessToken } = require("../src/utils/jwt");
const { authenticate } = require("../src/middleware/auth.middleware");
const { loadModuleWithMocks } = require("../test-support/load-module-with-mocks");

function responseStub() {
  return {
    statusCode: null,
    body: null,
    status(code) { this.statusCode = code; return this; },
    json(body) { this.body = body; return this; },
  };
}

test("auth validators normalize valid input and reject invalid credentials", () => {
  const registration = validateRegister({
    fullName: "  Test User ",
    username: " test_user ",
    email: " Test@Example.test ",
    phoneNumber: "+628123456789",
    password: "local-test-password",
  });
  assert.equal(registration.valid, true);
  assert.equal(registration.data.fullName, "Test User");
  assert.equal(registration.data.email, "test@example.test");
  assert.equal(validateRegister({ email: "bad" }).valid, false);
  assert.equal(validateLogin({ identifier: "  ", password: "" }).valid, false);
  assert.equal(validateLogin({ email: " USER@example.test ", password: "pass" }).data.identifier, "USER@example.test");
});

test("authentication middleware rejects missing and invalid tokens", () => {
  for (const authorization of [undefined, "Bearer invalid-token"]) {
    const req = { headers: { authorization } };
    const res = responseStub();
    let nextCalled = false;
    authenticate(req, res, () => { nextCalled = true; });
    assert.equal(res.statusCode, 401);
    assert.equal(nextCalled, false);
  }
});

test("authentication middleware attaches id and role from an access token", () => {
  const token = signAccessToken({ sub: "fixture-user-id", role: "USER" });
  const req = { headers: { authorization: `Bearer ${token}` } };
  const res = responseStub();
  let nextCalled = false;
  authenticate(req, res, () => { nextCalled = true; });
  assert.equal(nextCalled, true);
  assert.deepEqual(req.user, { id: "fixture-user-id", role: "USER" });
});

test("login keeps missing-user and wrong-password responses generic", async () => {
  const authPath = require.resolve("../src/services/auth.service");
  let mockUser = null;
  let passwordMatches = false;
  const prisma = {
    user: { findFirst: async () => mockUser },
    refreshToken: { create: async () => ({}) },
  };
  const authService = loadModuleWithMocks(authPath, {
    [authPath]: {
      "../config/prisma": prisma,
      "../utils/hash": {
        hashPassword: async () => "unused-test-hash",
        comparePassword: async () => passwordMatches,
      },
      "../utils/mailer": {
        sendVerificationEmail: async () => {},
        sendPasswordResetEmail: async () => {},
      },
    },
  });

  await assert.rejects(authService.login({ identifier: "missing", password: "wrong" }), (error) => {
    assert.equal(error.statusCode, 401);
    assert.equal(error.message, "Invalid credentials.");
    return true;
  });

  mockUser = {
    id: "fixture-user-id", fullName: "Test User", username: "test_user",
    email: "test@example.test", phoneNumber: "+628123456789", role: "ADMIN",
    isVerified: true, password: "fixture-hash", createdAt: new Date(), updatedAt: new Date(),
  };
  passwordMatches = false;
  await assert.rejects(authService.login({ identifier: "test_user", password: "wrong" }), (error) => {
    assert.equal(error.statusCode, 401);
    assert.equal(error.message, "Invalid credentials.");
    return true;
  });

  passwordMatches = true;
  const result = await authService.login({ identifier: "test_user", password: "local-test-password" });
  assert.equal(result.user.role, "ADMIN");
  assert.equal(Object.hasOwn(result.user, "password"), false);
  assert.equal(typeof result.accessToken, "string");
});
