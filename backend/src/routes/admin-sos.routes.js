// Admin-only SOS routes, mounted at /api/admin/sos.

const express = require("express");
const adminSosController = require("../controllers/admin-sos.controller");
const { authenticate } = require("../middleware/auth.middleware");
const { isAdmin } = require("../middleware/role.middleware");

const router = express.Router();
router.use(authenticate, isAdmin);

router.get("/", adminSosController.list);
router.get("/:id", adminSosController.detail);
router.patch("/:id/resolve", adminSosController.resolve);

module.exports = router;
