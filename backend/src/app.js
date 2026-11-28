const express = require("express");
const cors = require("cors");
const helmet = require("helmet");
const swaggerUi = require("swagger-ui-express");

const authRoutes = require("./routes/auth.routes");
const emergencyContactRoutes = require("./routes/emergency-contact.routes");
const hotspotRoutes = require("./routes/hotspot.routes");
const reportRoutes = require("./routes/report.routes");
const reportMediaRoutes = require("./routes/report-media.routes");
const guideRoutes = require("./routes/guide.routes");
const friendshipRoutes = require("./routes/friendship.routes");
const notificationRoutes = require("./routes/notification.routes");
const sharingSessionRoutes = require("./routes/sharing-session.routes");
const userRoutes = require("./routes/user.routes");
const sosRoutes = require("./routes/sos.routes");
const locationRoutes = require("./routes/location.routes");
const facilityRoutes = require("./routes/facility.routes");
const adminSosRoutes = require("./routes/admin-sos.routes");
const adminStatsRoutes = require("./routes/admin-stats.routes");
const adminReportRoutes = require("./routes/admin-report.routes");
const adminUserRoutes = require("./routes/admin-user.routes");
const pageRoutes = require("./routes/page.routes");
const { errorHandler } = require("./middleware/error.middleware");
const { createRequestLogger } = require("./middleware/request-logger.middleware");
const { parseTrustProxy } = require("./config/env");
const { openapiSpec } = require("./docs/openapi");

// Create the Express application instance
const app = express();

// Behind a hosting proxy every request appears to come from the proxy's IP,
// which breaks per-IP rate limiting. TRUST_PROXY (a hop count such as 1, or
// true/false) makes Express read the client IP from X-Forwarded-For.
// When the variable is unset nothing changes (Express default: not trusted).
const trustProxy = parseTrustProxy();
if (trustProxy !== undefined) {
  app.set("trust proxy", trustProxy);
}

// --- Global Middleware ---

// Secure HTTP headers. Swagger UI (/api-docs) gets its own CSP: it needs
// inline styles, data: images, and no upgrade-insecure-requests (so "Try it
// out" works on plain-HTTP hosts). Every other route keeps helmet's defaults.
const DOCS_PATH = "/api-docs";
const defaultHelmet = helmet();
const docsHelmet = helmet({
  contentSecurityPolicy: {
    directives: {
      "script-src": ["'self'"],
      "style-src": ["'self'", "'unsafe-inline'"],
      "img-src": ["'self'", "data:"],
      "connect-src": ["'self'"],
      "upgrade-insecure-requests": null,
    },
  },
});
function isDocsPath(path) {
  return path === DOCS_PATH || path === `${DOCS_PATH}.json` || path.startsWith(`${DOCS_PATH}/`);
}
app.use((req, res, next) => (isDocsPath(req.path) ? docsHelmet : defaultHelmet)(req, res, next));

// HTTP request logging. Uses redacting tokens so ?token=... values from
// email links never reach the logs.
app.use(createRequestLogger());

// Enable Cross-Origin Resource Sharing so the mobile client can call the API
app.use(cors());

// Parse incoming JSON request bodies (Content-Type: application/json)
app.use(express.json());

// Parse URL-encoded request bodies (Content-Type: application/x-www-form-urlencoded)
app.use(express.urlencoded({ extended: true }));

// --- Routes ---

// Health check / root endpoint
app.get("/", (req, res) => {
  res.status(200).json({
    success: true,
    message: "ResQ Backend API is running",
  });
});

// Interactive API documentation (public, no auth). Raw spec for import into
// other tools at /api-docs.json.
app.get(`${DOCS_PATH}.json`, (req, res) => {
  res.status(200).json(openapiSpec);
});
app.use(
  DOCS_PATH,
  swaggerUi.serve,
  swaggerUi.setup(openapiSpec, {
    customSiteTitle: "ResQ API Docs",
    swaggerOptions: { persistAuthorization: true, validatorUrl: null },
  })
);

// Feature routes
app.use("/api/auth", authRoutes);
app.use("/api/emergency-contacts", emergencyContactRoutes);
// Must precede /api/reports so the literal "hotspots" path is not read as an id.
app.use("/api/reports/hotspots", hotspotRoutes);
app.use("/api/reports", reportRoutes);
app.use("/api/reports/:reportId/media", reportMediaRoutes);
app.use("/api/guides", guideRoutes);
app.use("/api/friendships", friendshipRoutes);
app.use("/api/notifications", notificationRoutes);
app.use("/api/sharing-sessions", sharingSessionRoutes);
app.use("/api/users", userRoutes);
app.use("/api/sos", sosRoutes);
app.use("/api/location", locationRoutes);
app.use("/api/facilities", facilityRoutes);
app.use("/api/admin/sos", adminSosRoutes);
app.use("/api/admin/stats", adminStatsRoutes);
app.use("/api/admin/reports", adminReportRoutes);
app.use("/api/admin/users", adminUserRoutes);

// Browser pages opened from email links (e.g. GET /reset-password)
app.use("/", pageRoutes);

// --- Global error handler (must be registered last, after all routes) ---
app.use(errorHandler);

module.exports = app;
