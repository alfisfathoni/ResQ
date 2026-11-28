// Admin-only read-only user list.

const express = require("express");
const adminUserController = require("../controllers/admin-user.controller");
const { authenticate } = require("../middleware/auth.middleware");
const { isAdmin } = require("../middleware/role.middleware");

const router = express.Router();
router.use(authenticate, isAdmin);
router.get("/", adminUserController.list);

module.exports = router;
