// Admin-only incident report moderation routes.

const express = require("express");
const adminReportController = require("../controllers/admin-report.controller");
const { authenticate } = require("../middleware/auth.middleware");
const { isAdmin } = require("../middleware/role.middleware");

const router = express.Router();
router.use(authenticate, isAdmin);
router.get("/", adminReportController.list);
router.get("/:id", adminReportController.detail);
router.patch("/:id/status", adminReportController.updateStatus);
router.delete("/:id", adminReportController.remove);

module.exports = router;
