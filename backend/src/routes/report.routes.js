// Incident report routes.
//
// All endpoints require authentication via the existing authenticate
// middleware. Reads (feed, detail) are open to every authenticated user;
// PUT/DELETE are owner-only. Mounted at /api/reports in app.js.

const express = require("express");
const reportController = require("../controllers/report.controller");
const interactionController = require("../controllers/report-interaction.controller");
const { authenticate } = require("../middleware/auth.middleware");

const router = express.Router();

router.use(authenticate);

router.post("/", reportController.create);
router.get("/", reportController.list);
// Must stay before "/:id" so "mine" is not captured as an id.
router.get("/mine", reportController.listMine);
// Likes and comments (roadmap 3.1). Multi-segment paths, so they never clash
// with "/:id"; declared first anyway to keep the specific routes together.
router.post("/:id/like", interactionController.like);
router.delete("/:id/like", interactionController.unlike);
router.get("/:id/comments", interactionController.listComments);
router.post("/:id/comments", interactionController.createComment);
router.delete("/:id/comments/:commentId", interactionController.deleteComment);
router.get("/:id", reportController.detail);
router.put("/:id", reportController.update);
router.delete("/:id", reportController.remove);

module.exports = router;
