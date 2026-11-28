const test = require("node:test");
const assert = require("node:assert/strict");
const { validateCreateComment } = require("../src/validations/report-interaction.validation");
const { loadModuleWithMocks } = require("../test-support/load-module-with-mocks");

const servicePath = require.resolve("../src/services/report-interaction.service");

// In-memory stand-in for the three Prisma models the service touches.
const db = { reports: new Map(), likes: [], comments: [] };

function resetDb() {
  db.reports = new Map([
    ["visible-report", { id: "visible-report", userId: "owner-id", status: "SUBMITTED", isAnonymous: false }],
    ["rejected-report", { id: "rejected-report", userId: "owner-id", status: "REJECTED", isAnonymous: false }],
    ["anon-report", { id: "anon-report", userId: "owner-id", status: "SUBMITTED", isAnonymous: true }],
  ]);
  db.likes = [];
  db.comments = [];
}

function author(id) {
  return { id, username: id, fullName: `User ${id}`, profilePicture: null };
}

const prisma = {
  incidentReport: {
    findUnique: async ({ where }) => db.reports.get(where.id) ?? null,
  },
  reportLike: {
    createMany: async ({ data, skipDuplicates }) => {
      assert.equal(skipDuplicates, true);
      let count = 0;
      for (const row of data) {
        if (!db.likes.some((l) => l.reportId === row.reportId && l.userId === row.userId)) {
          db.likes.push(row);
          count += 1;
        }
      }
      return { count };
    },
    deleteMany: async ({ where }) => {
      const before = db.likes.length;
      db.likes = db.likes.filter((l) => !(l.reportId === where.reportId && l.userId === where.userId));
      return { count: before - db.likes.length };
    },
    count: async ({ where }) => db.likes.filter((l) => l.reportId === where.reportId).length,
  },
  reportComment: {
    findMany: async ({ where, skip, take }) =>
      db.comments
        .filter((c) => c.reportId === where.reportId)
        .sort((a, b) => a.createdAt - b.createdAt)
        .slice(skip, skip + take)
        .map((c) => ({ ...c, user: author(c.userId) })),
    count: async ({ where }) => db.comments.filter((c) => c.reportId === where.reportId).length,
    create: async ({ data }) => {
      const comment = {
        id: `comment-${db.comments.length + 1}`,
        ...data,
        createdAt: new Date(Date.UTC(2026, 0, 1, 0, db.comments.length)),
      };
      db.comments.push(comment);
      return { ...comment, user: author(comment.userId) };
    },
    findUnique: async ({ where }) => db.comments.find((c) => c.id === where.id) ?? null,
    deleteMany: async ({ where }) => {
      const before = db.comments.length;
      db.comments = db.comments.filter((c) => c.id !== where.id);
      return { count: before - db.comments.length };
    },
  },
};

const service = loadModuleWithMocks(servicePath, {
  [servicePath]: { "../config/prisma": prisma },
});

function assertNotFound(promise, message = "Incident report not found.") {
  return assert.rejects(promise, (error) => {
    assert.equal(error.statusCode, 404);
    assert.equal(error.message, message);
    return true;
  });
}

test.beforeEach(resetDb);

test("comment validator trims content and rejects empty or >500 characters", () => {
  const ok = validateCreateComment({ content: "  Hati-hati di sini  " });
  assert.equal(ok.valid, true);
  assert.equal(ok.data.content, "Hati-hati di sini");

  assert.equal(validateCreateComment({}).valid, false);
  assert.equal(validateCreateComment({ content: "   " }).valid, false);
  assert.equal(validateCreateComment({ content: 123 }).valid, false);
  assert.equal(validateCreateComment(undefined).valid, false);

  assert.equal(validateCreateComment({ content: "a".repeat(500) }).valid, true);
  const tooLong = validateCreateComment({ content: "a".repeat(501) });
  assert.equal(tooLong.valid, false);
  assert.ok(tooLong.errors.content);
  // Counted in code points like VARCHAR(500): 500 emoji fit, 501 do not.
  assert.equal(validateCreateComment({ content: "😀".repeat(500) }).valid, true);
  assert.equal(validateCreateComment({ content: "😀".repeat(501) }).valid, false);
});

test("like and unlike are idempotent and report the current likeCount", async () => {
  assert.deepEqual(await service.likeReport("viewer-id", "visible-report"), {
    reportId: "visible-report", liked: true, likeCount: 1,
  });
  assert.deepEqual(await service.likeReport("viewer-id", "visible-report"), {
    reportId: "visible-report", liked: true, likeCount: 1,
  });
  assert.equal(db.likes.length, 1);

  assert.deepEqual(await service.unlikeReport("viewer-id", "visible-report"), {
    reportId: "visible-report", liked: false, likeCount: 0,
  });
  assert.deepEqual(await service.unlikeReport("viewer-id", "visible-report"), {
    reportId: "visible-report", liked: false, likeCount: 0,
  });
});

test("REJECTED reports of other users answer 404 for every interaction, ADMIN included", async () => {
  await assertNotFound(service.likeReport("viewer-id", "rejected-report"));
  await assertNotFound(service.unlikeReport("viewer-id", "rejected-report"));
  await assertNotFound(service.getComments("viewer-id", "rejected-report"));
  await assertNotFound(service.createComment("viewer-id", "rejected-report", { content: "x" }));
  await assertNotFound(
    service.deleteComment({ id: "admin-id", role: "ADMIN" }, "rejected-report", "comment-1")
  );
  await assertNotFound(service.likeReport("viewer-id", "missing-report"));

  // The owner can still interact with their own REJECTED report.
  const result = await service.likeReport("owner-id", "rejected-report");
  assert.equal(result.likeCount, 1);
});

test("comments list oldest first with a public author whitelist and isMine", async () => {
  const created = await service.createComment("viewer-id", "visible-report", { content: "Pertama" });
  assert.deepEqual(Object.keys(created).sort(), ["author", "content", "createdAt", "id", "isMine", "reportId"]);
  assert.deepEqual(Object.keys(created.author).sort(), ["fullName", "id", "profilePicture", "username"]);
  assert.equal(created.isMine, true);

  await service.createComment("other-id", "visible-report", { content: "Kedua" });

  const { comments, total } = await service.getComments("viewer-id", "visible-report", { skip: 0, take: 10 });
  assert.equal(total, 2);
  assert.deepEqual(comments.map((c) => c.content), ["Pertama", "Kedua"]);
  assert.deepEqual(comments.map((c) => c.isMine), [true, false]);
});

test("owner comments on an anonymous report hide the author from other users", async () => {
  await service.createComment("owner-id", "anon-report", { content: "Saya pelapor" });

  const seenByOther = await service.getComments("viewer-id", "anon-report", { skip: 0, take: 10 });
  assert.equal(seenByOther.comments[0].author, null);

  const seenByOwner = await service.getComments("owner-id", "anon-report", { skip: 0, take: 10 });
  assert.equal(seenByOwner.comments[0].author.id, "owner-id");
});

test("comments can be deleted by their author or an ADMIN only", async () => {
  const first = await service.createComment("author-id", "visible-report", { content: "A" });
  const second = await service.createComment("author-id", "visible-report", { content: "B" });

  await assertNotFound(
    service.deleteComment({ id: "other-id", role: "USER" }, "visible-report", first.id),
    "Comment not found."
  );
  // The report owner is not the comment author either.
  await assertNotFound(
    service.deleteComment({ id: "owner-id", role: "USER" }, "visible-report", first.id),
    "Comment not found."
  );
  // Comment must belong to the report in the path.
  await assertNotFound(
    service.deleteComment({ id: "author-id", role: "USER" }, "anon-report", first.id),
    "Comment not found."
  );
  assert.equal(db.comments.length, 2);

  await service.deleteComment({ id: "author-id", role: "USER" }, "visible-report", first.id);
  await service.deleteComment({ id: "admin-id", role: "ADMIN" }, "visible-report", second.id);
  assert.equal(db.comments.length, 0);

  await assertNotFound(
    service.deleteComment({ id: "author-id", role: "USER" }, "visible-report", first.id),
    "Comment not found."
  );
});
