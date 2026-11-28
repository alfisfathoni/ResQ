// Location routes.
//
// Requires authentication. Location updates are limited per user per minute.
// Mounted at /api/location in app.js.

const express = require("express");
const locationController = require("../controllers/location.controller");
const { authenticate } = require("../middleware/auth.middleware");
const { locationLimiter } = require("../middleware/rate-limit.middleware");

const router = express.Router();

router.use(authenticate);

router.put("/", locationLimiter, locationController.update);

module.exports = router;
