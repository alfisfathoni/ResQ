const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");

// Test-only keys so the route modules load; tests neither read nor write .env.
// No request in this file reaches the database.
process.env.JWT_SECRET ??= "t16-test-access-key-not-for-use";
process.env.JWT_REFRESH_SECRET ??= "t16-test-refresh-key-not-for-use";
process.env.JWT_EMAIL_VERIFICATION_SECRET ??= "t16-test-email-key-not-for-use";
process.env.JWT_PASSWORD_RESET_SECRET ??= "t16-test-reset-key-not-for-use";

const app = require("../src/app");
const { openapiSpec } = require("../src/docs/openapi");

const METHODS = ["get", "post", "put", "patch", "delete"];
// Browser pages (HTML, not JSON API) mounted at "/" are intentionally not in the spec.
const EXCLUDED_MOUNTS = new Set(["pageRoutes"]);

/** "/api/reports/:id/" -> "/api/reports/{id}" */
function toOpenApiPath(expressPath) {
  const converted = expressPath.replace(/:(\w+)/g, "{$1}").replace(/\/+$/, "");
  return converted === "" ? "/" : converted;
}

/** Collect "METHOD /path" for every route mounted in src/app.js. */
function collectAppRoutes() {
  const appSource = fs.readFileSync(path.join(__dirname, "../src/app.js"), "utf8");
  const modules = {};
  for (const [, name, file] of appSource.matchAll(/const (\w+) = require\("\.\/routes\/([^"]+)"\)/g)) {
    modules[name] = require(path.join(__dirname, "../src/routes", file));
  }

  const routes = new Set();
  for (const [, method, routePath] of appSource.matchAll(/app\.(get|post|put|patch|delete)\("([^"]+)"/g)) {
    routes.add(`${method.toUpperCase()} ${toOpenApiPath(routePath)}`);
  }

  const mounts = [...appSource.matchAll(/app\.use\("([^"]+)",\s*(\w+)\)/g)];
  assert.ok(mounts.length > 0, "no router mounts found in app.js");
  for (const [, prefix, name] of mounts) {
    if (EXCLUDED_MOUNTS.has(name)) continue;
    const router = modules[name];
    assert.ok(router, `router ${name} mounted at ${prefix} was not required from ./routes`);
    for (const layer of router.stack) {
      if (!layer.route) continue;
      for (const method of Object.keys(layer.route.methods)) {
        routes.add(`${method.toUpperCase()} ${toOpenApiPath(prefix + layer.route.path)}`);
      }
    }
  }
  return routes;
}

function collectSpecRoutes() {
  const routes = new Set();
  for (const [specPath, item] of Object.entries(openapiSpec.paths)) {
    for (const method of METHODS) {
      if (item[method]) routes.add(`${method.toUpperCase()} ${specPath}`);
    }
  }
  return routes;
}

test("OpenAPI spec documents every route mounted in app.js and nothing else", () => {
  const appRoutes = collectAppRoutes();
  const specRoutes = collectSpecRoutes();
  const missing = [...appRoutes].filter((r) => !specRoutes.has(r));
  const extra = [...specRoutes].filter((r) => !appRoutes.has(r));
  assert.deepEqual(missing, [], `routes missing from the spec: ${missing.join(", ")}`);
  assert.deepEqual(extra, [], `spec paths with no matching route: ${extra.join(", ")}`);
  assert.ok(appRoutes.size >= 70, `expected the full API, found only ${appRoutes.size} routes`);
});

test("OpenAPI spec is structurally valid", () => {
  assert.match(openapiSpec.openapi, /^3\.0\.\d+$/);
  assert.ok(openapiSpec.info.title && openapiSpec.info.version);
  assert.deepEqual(openapiSpec.components.securitySchemes.bearerAuth, {
    type: "http",
    scheme: "bearer",
    bearerFormat: "JWT",
  });
  assert.ok(openapiSpec.servers.some((s) => s.url === "/"));
  assert.ok(openapiSpec.servers.some((s) => s.url === "http://localhost:3000"));

  for (const name of [
    "SuccessResponse", "PaginatedResponse", "ErrorResponse",
    "UserRole", "GuideCategory", "IncidentCategory", "ReportStatus", "SosCategory",
    "SosStatus", "FacilityType", "FriendshipStatus", "NotificationType", "MediaType",
  ]) {
    assert.ok(openapiSpec.components.schemas[name], `missing schema ${name}`);
  }
  for (const code of [400, 401, 403, 404, 409, 422, 429, 500]) {
    assert.ok(openapiSpec.components.responses[`Error${code}`], `missing response Error${code}`);
  }

  // Every $ref must resolve inside the document.
  const json = JSON.stringify(openapiSpec);
  for (const [, refPath] of json.matchAll(/"\$ref":"#\/([^"]+)"/g)) {
    const target = refPath.split("/").reduce((node, key) => node?.[key], openapiSpec);
    assert.ok(target, `unresolved $ref #/${refPath}`);
  }

  const tagNames = new Set(openapiSpec.tags.map((t) => t.name));
  for (const [specPath, item] of Object.entries(openapiSpec.paths)) {
    const pathParams = [...specPath.matchAll(/\{(\w+)\}/g)].map((m) => m[1]);
    for (const method of METHODS) {
      const operation = item[method];
      if (!operation) continue;
      const label = `${method.toUpperCase()} ${specPath}`;
      assert.ok(operation.tags?.every((t) => tagNames.has(t)), `${label} uses an undeclared tag`);
      assert.ok(Object.keys(operation.responses).length > 0, `${label} has no responses`);
      const declared = (operation.parameters || []).filter((p) => p.in === "path").map((p) => p.name);
      assert.deepEqual(declared.sort(), [...pathParams].sort(), `${label} path parameters mismatch`);
    }
  }
});

test("public endpoints opt out of bearer auth; protected ones inherit it", () => {
  const publicOps = [
    ["get", "/"], ["post", "/api/auth/login"], ["post", "/api/auth/register"],
    ["get", "/api/auth/verify-email"], ["get", "/api/guides"], ["get", "/api/guides/{id}"],
  ];
  for (const [method, p] of publicOps) {
    assert.deepEqual(openapiSpec.paths[p][method].security, [], `${method} ${p} should be public`);
  }
  assert.equal(openapiSpec.paths["/api/sos"].post.security, undefined);
  assert.deepEqual(openapiSpec.security, [{ bearerAuth: [] }]);
});

test("GET /api-docs/ and /api-docs.json respond 200 without auth", async (t) => {
  const server = app.listen(0);
  t.after(() => server.close());
  await new Promise((resolve) => server.once("listening", resolve));
  const base = `http://127.0.0.1:${server.address().port}`;

  const ui = await fetch(`${base}/api-docs/`);
  assert.equal(ui.status, 200);
  assert.match(ui.headers.get("content-type"), /text\/html/);
  assert.match(await ui.text(), /swagger-ui/i);
  const docsCsp = ui.headers.get("content-security-policy");
  assert.match(docsCsp, /style-src 'self' 'unsafe-inline'/);
  assert.doesNotMatch(docsCsp, /upgrade-insecure-requests/);

  const init = await fetch(`${base}/api-docs/swagger-ui-init.js`);
  assert.equal(init.status, 200);

  const spec = await fetch(`${base}/api-docs.json`);
  assert.equal(spec.status, 200);
  assert.match(spec.headers.get("content-type"), /application\/json/);
  const specBody = await spec.json();
  assert.equal(specBody.openapi, openapiSpec.openapi);
  assert.ok(specBody.paths["/api/reports/{id}/comments"]);

  // Other routes keep helmet's default (stricter) CSP.
  const health = await fetch(`${base}/`);
  assert.equal(health.status, 200);
  assert.match(health.headers.get("content-security-policy"), /upgrade-insecure-requests/);
});
