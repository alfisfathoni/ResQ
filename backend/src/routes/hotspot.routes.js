// Authenticated route for anonymous report-density hotspots.

const express = require("express");
const hotspotController = require("../controllers/hotspot.controller");
const { authenticate } = require("../middleware/auth.middleware");

const router = express.Router();
router.use(authenticate);
router.get("/", hotspotController.list);

module.exports = router;
