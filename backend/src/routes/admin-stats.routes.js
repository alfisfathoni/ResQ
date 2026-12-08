// Admin-only dashboard statistics route, mounted at /api/admin/stats.

const express = require("express");
const adminStatsController = require("../controllers/admin-stats.controller");
const { authenticate } = require("../middleware/auth.middleware");
const { isAdmin } = require("../middleware/role.middleware");

const router = express.Router();
router.use(authenticate, isAdmin);
router.get("/", adminStatsController.get);

module.exports = router;
