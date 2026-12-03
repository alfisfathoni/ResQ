// OpenAPI 3.0 specification for the ResQ Backend API.
//
// Served as interactive Swagger UI at GET /api-docs and as raw JSON at
// GET /api-docs.json (see app.js). The spec is hand-written from the routes,
// validations, and docs/API_REFERENCE.md. When adding or changing an endpoint,
// update this file too; test/openapi.test.js fails when a mounted route is
// missing from `paths`.

const pkg = require("../../package.json");

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

const ref = (name) => ({ $ref: `#/components/schemas/${name}` });
const PUBLIC = [];

/** JSON request body. */
function body(schema, { required = true, example } = {}) {
  const content = { schema };
  if (example !== undefined) content.example = example;
  return { required, content: { "application/json": content } };
}

/** Success envelope `{ status, success, message, data }` with a typed `data`. */
function ok(description, dataSchema = { nullable: true, example: null }) {
  return {
    description,
    content: {
      "application/json": {
        schema: {
          allOf: [ref("SuccessResponse"), { type: "object", properties: { data: dataSchema } }],
        },
      },
    },
  };
}

/** Paginated envelope with `data: [item]` and `meta`. */
function paged(description, itemSchema) {
  return {
    description,
    content: {
      "application/json": {
        schema: {
          allOf: [
            ref("PaginatedResponse"),
            { type: "object", properties: { data: { type: "array", items: itemSchema } } },
          ],
        },
      },
    },
  };
}

/** Map of standard error responses, e.g. errs(401, 404). */
function errs(...codes) {
  const out = {};
  for (const code of codes) out[code] = { $ref: `#/components/responses/Error${code}` };
  return out;
}

/** Build an operation object. */
function op(tag, summary, { description, security, parameters, requestBody, responses }) {
  const operation = { tags: [tag], summary };
  if (description) operation.description = description;
  if (security) operation.security = security;
  if (parameters) operation.parameters = parameters;
  if (requestBody) operation.requestBody = requestBody;
  operation.responses = responses;
  return operation;
}

const pathParam = (name, description = `${name} (UUID)`) => ({
  name,
  in: "path",
  required: true,
  description,
  schema: { type: "string" },
});

const query = (name, schema, description, required = false) => ({
  name,
  in: "query",
  required,
  description,
  schema,
});

const pageParams = [
  { $ref: "#/components/parameters/Page" },
  { $ref: "#/components/parameters/Limit" },
];

const P = {
  id: pathParam("id"),
  reportId: pathParam("reportId", "Incident report id"),
  mediaId: pathParam("mediaId", "Report media id"),
  commentId: pathParam("commentId", "Comment id"),
};

const latitude = { type: "number", minimum: -90, maximum: 90, example: -6.2088 };
const longitude = { type: "number", minimum: -180, maximum: 180, example: 106.8456 };
const timestamp = { type: "string", format: "date-time" };
const nullableString = { type: "string", nullable: true };

// ---------------------------------------------------------------------------
// Components
// ---------------------------------------------------------------------------

const enums = {
  UserRole: ["USER", "ADMIN"],
  GuideCategory: ["SAFETY", "FIRST_AID", "DISASTER", "EMERGENCY", "LEGAL"],
  IncidentCategory: [
    "CRIME", "ACCIDENT", "FIRE", "MEDICAL", "DISASTER",
    "SUSPICIOUS", "OTHER", "HARASSMENT", "PUBLIC_FACILITY",
    "STREETLIGHT_OUT", "CCTV_BROKEN",
  ],
  ReportStatus: ["SUBMITTED", "IN_REVIEW", "FORWARDED", "RESOLVED", "REJECTED"],
  SosCategory: ["POLICE", "MEDICAL", "FIRE"],
  SosStatus: ["ACTIVE", "RESOLVED", "CANCELLED"],
  FacilityType: ["POLICE", "HOSPITAL", "CLINIC", "FIRE_STATION", "BUS_STOP", "TRAIN_STATION"],
  FriendshipStatus: ["PENDING", "ACCEPTED", "REJECTED"],
  NotificationType: [
    "REPORT", "FRIEND_REQUEST", "FRIEND_ACCEPTED", "SHARE_SESSION",
    "SYSTEM", "SOS_ALERT", "SHARE_ARRIVED",
  ],
  MediaType: ["IMAGE", "VIDEO"],
};

const enumSchemas = Object.fromEntries(
  Object.entries(enums).map(([name, values]) => [name, { type: "string", enum: values }])
);

const UserPreview = {
  type: "object",
  properties: {
    id: { type: "string" },
    fullName: { type: "string" },
    username: { type: "string" },
    profilePicture: nullableString,
  },
};

const schemas = {
  ...enumSchemas,

  SuccessResponse: {
    type: "object",
    required: ["status", "success", "message", "data"],
    properties: {
      status: { type: "string", example: "success" },
      success: { type: "boolean", example: true },
      message: { type: "string", example: "Success" },
      data: { nullable: true, description: "Payload, or null when there is none." },
    },
  },
  PaginationMeta: {
    type: "object",
    required: ["page", "limit", "total", "totalPages"],
    properties: {
      page: { type: "integer", example: 1 },
      limit: { type: "integer", example: 10 },
      total: { type: "integer", example: 42 },
      totalPages: { type: "integer", example: 5 },
    },
  },
  PaginatedResponse: {
    type: "object",
    required: ["status", "success", "message", "data", "meta"],
    properties: {
      status: { type: "string", example: "success" },
      success: { type: "boolean", example: true },
      message: { type: "string", example: "Success" },
      data: { type: "array", items: {} },
      meta: ref("PaginationMeta"),
    },
  },
  ErrorResponse: {
    type: "object",
    required: ["success", "message", "errors"],
    properties: {
      success: { type: "boolean", example: false },
      message: { type: "string", example: "Validation failed." },
      errors: {
        type: "object",
        nullable: true,
        additionalProperties: { type: "string" },
        description: "Map of field name to message on validation errors; null otherwise.",
        example: { title: "Title must be a string." },
      },
    },
  },

  UserPreview,
  User: {
    type: "object",
    properties: {
      id: { type: "string" },
      fullName: { type: "string" },
      username: { type: "string" },
      email: { type: "string", format: "email" },
      phoneNumber: { type: "string", example: "+6281234567890" },
      profilePicture: nullableString,
      role: ref("UserRole"),
      isVerified: { type: "boolean" },
      createdAt: timestamp,
      updatedAt: timestamp,
    },
  },
  PublicUser: {
    type: "object",
    properties: {
      id: { type: "string" },
      fullName: { type: "string" },
      username: { type: "string" },
      profilePicture: nullableString,
      createdAt: timestamp,
    },
  },
  PublicUserDetail: {
    allOf: [
      ref("PublicUser"),
      {
        type: "object",
        properties: {
          friendshipStatus: {
            type: "string",
            enum: ["FRIENDS", "PENDING_SENT", "PENDING_RECEIVED", "NONE"],
          },
        },
      },
    ],
  },
  AdminUser: {
    type: "object",
    properties: {
      id: { type: "string" },
      fullName: { type: "string" },
      username: { type: "string" },
      email: { type: "string", format: "email" },
      phoneNumber: { type: "string" },
      role: ref("UserRole"),
      isVerified: { type: "boolean" },
      createdAt: timestamp,
    },
  },
  LoginResult: {
    type: "object",
    properties: {
      accessToken: { type: "string" },
      refreshToken: { type: "string" },
      user: ref("User"),
    },
  },

  EmergencyContact: {
    type: "object",
    properties: {
      id: { type: "string" },
      userId: { type: "string" },
      contactName: { type: "string" },
      phoneNumber: { type: "string" },
      relationship: nullableString,
      priority: { type: "integer", minimum: 1, maximum: 5 },
      createdAt: timestamp,
      updatedAt: timestamp,
    },
  },
  EmergencyContactInput: {
    type: "object",
    properties: {
      contactName: { type: "string", maxLength: 255, example: "Ibu" },
      phoneNumber: { type: "string", pattern: "^\\+?\\d{7,15}$", example: "+6281234567890" },
      relationship: { type: "string", nullable: true, maxLength: 50, example: "Ibu" },
      priority: { type: "integer", minimum: 1, maximum: 5, example: 1 },
    },
  },

  ReportMedia: {
    type: "object",
    properties: {
      id: { type: "string" },
      reportId: { type: "string" },
      mediaUrl: { type: "string", format: "uri" },
      mediaType: ref("MediaType"),
      createdAt: timestamp,
    },
  },
  IncidentReport: {
    type: "object",
    properties: {
      id: { type: "string" },
      userId: { type: "string", nullable: true, description: "null for anonymous reports viewed by others." },
      category: ref("IncidentCategory"),
      title: { type: "string" },
      description: nullableString,
      latitude,
      longitude,
      status: ref("ReportStatus"),
      statusNote: nullableString,
      isAnonymous: { type: "boolean" },
      createdAt: timestamp,
      updatedAt: timestamp,
      author: { allOf: [UserPreview], nullable: true },
      media: { allOf: [ref("ReportMedia")], nullable: true, description: "First (oldest) media, or null." },
      isMine: { type: "boolean" },
      likeCount: { type: "integer" },
      commentCount: { type: "integer" },
      likedByMe: { type: "boolean" },
      distanceKm: { type: "number", description: "Only present when lat/lng are sent (feed)." },
    },
  },
  IncidentReportInput: {
    type: "object",
    properties: {
      category: ref("IncidentCategory"),
      title: { type: "string", maxLength: 255, nullable: true, description: "Optional; blank or omitted uses a localized default based on category." },
      description: { type: "string", nullable: true, example: "Jalan gelap sejak kemarin." },
      latitude,
      longitude,
      isAnonymous: { type: "boolean", default: false },
    },
  },
  AdminReport: {
    type: "object",
    properties: {
      id: { type: "string" },
      category: ref("IncidentCategory"),
      title: { type: "string" },
      description: nullableString,
      latitude,
      longitude,
      status: ref("ReportStatus"),
      statusNote: nullableString,
      isAnonymous: { type: "boolean" },
      createdAt: timestamp,
      updatedAt: timestamp,
      author: {
        type: "object",
        properties: {
          id: { type: "string" },
          fullName: { type: "string" },
          username: { type: "string" },
          phoneNumber: { type: "string" },
        },
      },
      media: { type: "array", items: ref("ReportMedia") },
    },
  },
  LikeState: {
    type: "object",
    properties: {
      reportId: { type: "string" },
      liked: { type: "boolean" },
      likeCount: { type: "integer" },
    },
  },
  ReportComment: {
    type: "object",
    properties: {
      id: { type: "string" },
      reportId: { type: "string" },
      content: { type: "string", maxLength: 500 },
      createdAt: timestamp,
      author: { allOf: [UserPreview], nullable: true },
      isMine: { type: "boolean" },
    },
  },
  Hotspot: {
    type: "object",
    properties: {
      latitude,
      longitude,
      count: { type: "integer" },
      topCategory: ref("IncidentCategory"),
      level: { type: "string", enum: ["HIGH", "MEDIUM", "LOW"] },
    },
  },

  Guide: {
    type: "object",
    properties: {
      id: { type: "string" },
      title: { type: "string" },
      category: ref("GuideCategory"),
      content: { type: "string" },
      thumbnail: nullableString,
      createdAt: timestamp,
      updatedAt: timestamp,
    },
  },
  GuideInput: {
    type: "object",
    properties: {
      title: { type: "string", maxLength: 255, example: "Pertolongan pertama luka bakar" },
      category: ref("GuideCategory"),
      content: { type: "string", example: "Alirkan air bersih selama 20 menit..." },
      thumbnail: { type: "string", nullable: true },
    },
  },

  Friendship: {
    type: "object",
    properties: {
      id: { type: "string" },
      requesterId: { type: "string" },
      addresseeId: { type: "string" },
      status: ref("FriendshipStatus"),
      createdAt: timestamp,
      updatedAt: timestamp,
      requester: UserPreview,
      addressee: UserPreview,
    },
  },

  Notification: {
    type: "object",
    properties: {
      id: { type: "string" },
      userId: { type: "string" },
      senderId: nullableString,
      type: ref("NotificationType"),
      title: { type: "string" },
      message: { type: "string" },
      isRead: { type: "boolean" },
      createdAt: timestamp,
      sender: { allOf: [UserPreview], nullable: true },
    },
  },

  Destination: {
    type: "object",
    nullable: true,
    required: ["latitude", "longitude"],
    properties: {
      name: { type: "string", maxLength: 255, example: "Kos" },
      latitude,
      longitude,
    },
  },
  OwnerLocation: {
    type: "object",
    nullable: true,
    properties: { latitude, longitude, updatedAt: timestamp },
  },
  SharingSession: {
    type: "object",
    properties: {
      id: { type: "string" },
      ownerId: { type: "string" },
      viewerId: { type: "string" },
      isActive: { type: "boolean" },
      startedAt: timestamp,
      endedAt: { ...timestamp, nullable: true },
      expiresAt: timestamp,
      destination: ref("Destination"),
      owner: UserPreview,
      viewer: UserPreview,
      ownerLocation: {
        allOf: [ref("OwnerLocation")],
        description: "Only on GET /active rows where the caller is the viewer.",
      },
    },
  },

  LiveLocation: {
    type: "object",
    properties: { latitude, longitude, updatedAt: timestamp },
  },

  Facility: {
    type: "object",
    properties: {
      id: { type: "string" },
      name: { type: "string" },
      type: ref("FacilityType"),
      address: nullableString,
      phone: nullableString,
      latitude,
      longitude,
      createdAt: timestamp,
      updatedAt: timestamp,
      distanceKm: { type: "number", description: "Only on the nearby list." },
    },
  },
  FacilityInput: {
    type: "object",
    properties: {
      name: { type: "string", maxLength: 255, example: "Klinik Contoh" },
      type: ref("FacilityType"),
      address: { type: "string", nullable: true, example: "Jl. Contoh" },
      phone: { type: "string", nullable: true, maxLength: 30 },
      latitude,
      longitude,
    },
  },

  SosAlert: {
    type: "object",
    properties: {
      id: { type: "string" },
      category: ref("SosCategory"),
      status: ref("SosStatus"),
      latitude,
      longitude,
      message: nullableString,
      createdAt: timestamp,
      resolvedAt: { ...timestamp, nullable: true },
    },
  },
  SosTriggerResult: {
    type: "object",
    properties: {
      alert: ref("SosAlert"),
      emergencyContacts: {
        type: "array",
        items: {
          type: "object",
          properties: {
            contactName: { type: "string" },
            phoneNumber: { type: "string" },
            priority: { type: "integer" },
          },
        },
      },
      shareText: { type: "string" },
    },
  },
  AdminSosAlert: {
    allOf: [
      ref("SosAlert"),
      {
        type: "object",
        properties: {
          user: {
            type: "object",
            properties: {
              id: { type: "string" },
              fullName: { type: "string" },
              username: { type: "string" },
              phoneNumber: { type: "string" },
              emergencyContacts: {
                type: "array",
                description: "Only on the detail endpoint.",
                items: {
                  type: "object",
                  properties: {
                    contactName: { type: "string" },
                    phoneNumber: { type: "string" },
                    priority: { type: "integer" },
                  },
                },
              },
            },
          },
        },
      },
    ],
  },
  AdminStats: {
    type: "object",
    properties: {
      users: {
        type: "object",
        properties: {
          total: { type: "integer" },
          verified: { type: "integer" },
          newLast7Days: { type: "integer" },
        },
      },
      reports: {
        type: "object",
        properties: {
          total: { type: "integer" },
          last24h: { type: "integer" },
          last7Days: { type: "integer" },
          byStatus: { type: "object", additionalProperties: { type: "integer" } },
          byCategory: { type: "object", additionalProperties: { type: "integer" } },
        },
      },
      sos: {
        type: "object",
        properties: {
          total: { type: "integer" },
          active: { type: "integer" },
          last24h: { type: "integer" },
          byStatus: { type: "object", additionalProperties: { type: "integer" } },
          byCategory: { type: "object", additionalProperties: { type: "integer" } },
        },
      },
      facilities: {
        type: "object",
        properties: {
          total: { type: "integer" },
          byType: { type: "object", additionalProperties: { type: "integer" } },
        },
      },
    },
  },
};

const errorDescriptions = {
  400: "Bad request (business rule violated or invalid token).",
  401: "Missing, invalid, or expired access token / credentials.",
  403: "Authenticated but not allowed (e.g. non-admin, unverified account).",
  404: "Resource not found (or not owned by the caller).",
  409: "Conflict with the current state (duplicate, already active, not pending...).",
  422: "Validation failed; `errors` holds per-field messages.",
  429: "Too many requests (rate limit exceeded).",
  500: "Unexpected server error (`Something went wrong.`).",
  502: "Upstream media storage (Cloudinary) failed.",
};

const responses = Object.fromEntries(
  Object.entries(errorDescriptions).map(([code, description]) => [
    `Error${code}`,
    { description, content: { "application/json": { schema: ref("ErrorResponse") } } },
  ])
);

const parameters = {
  Page: query("page", { type: "integer", minimum: 1, default: 1 }, "Page number (default 1)."),
  Limit: query("limit", { type: "integer", minimum: 1, maximum: 50, default: 10 }, "Items per page (default 10, max 50)."),
};

// ---------------------------------------------------------------------------
// Paths
// ---------------------------------------------------------------------------

const T = {
  health: "Health",
  auth: "Auth & Profile",
  contacts: "Emergency Contacts",
  reports: "Incident Reports",
  media: "Report Media",
  guides: "Guides",
  friendships: "Friendships",
  notifications: "Notifications",
  sharing: "Sharing Sessions",
  location: "Live Location",
  facilities: "Facilities",
  users: "Users",
  sos: "SOS",
  admin: "Admin",
};

const latLngQuery = (required) => [
  query("lat", { type: "number", minimum: -90, maximum: 90 }, "Latitude.", required),
  query("lng", { type: "number", minimum: -180, maximum: 180 }, "Longitude.", required),
];
const radiusQuery = query(
  "radiusKm",
  { type: "number", exclusiveMinimum: true, minimum: 0, maximum: 50, default: 5 },
  "Search radius in km (> 0, max 50, default 5)."
);

const paths = {
  "/": {
    get: op(T.health, "Health check", {
      security: PUBLIC,
      responses: {
        200: {
          description: "API is running.",
          content: {
            "application/json": {
              schema: {
                type: "object",
                properties: {
                  success: { type: "boolean", example: true },
                  message: { type: "string", example: "ResQ Backend API is running" },
                },
              },
            },
          },
        },
      },
    }),
  },

  // --- Auth ---------------------------------------------------------------
  "/api/auth/register": {
    post: op(T.auth, "Register a new account", {
      description: "Creates a USER account and sends a verification email (skipped when `AUTO_VERIFY_EMAIL=true`). Rate limited per IP.",
      security: PUBLIC,
      requestBody: body(
        {
          type: "object",
          required: ["fullName", "username", "email", "phoneNumber", "password"],
          properties: {
            fullName: { type: "string", maxLength: 255 },
            username: { type: "string", minLength: 3, maxLength: 100, pattern: "^[A-Za-z0-9_.]+$" },
            email: { type: "string", format: "email", maxLength: 255 },
            phoneNumber: { type: "string", pattern: "^\\+?\\d{7,15}$" },
            password: { type: "string", format: "password", minLength: 8, maxLength: 72 },
          },
        },
        {
          example: {
            fullName: "Budi Santoso",
            username: "budi",
            email: "budi@example.test",
            phoneNumber: "+6281234567890",
            password: "password123",
          },
        }
      ),
      responses: { 201: ok("Account created.", ref("User")), ...errs(409, 422, 429, 500) },
    }),
  },
  "/api/auth/login": {
    post: op(T.auth, "Log in (user or admin)", {
      description: "`identifier` accepts an email or username (`email`/`username` are accepted as aliases). Use the returned `accessToken` with the **Authorize** button.",
      security: PUBLIC,
      requestBody: body(
        {
          type: "object",
          required: ["identifier", "password"],
          properties: {
            identifier: { type: "string", description: "Email or username." },
            password: { type: "string", format: "password" },
          },
        },
        { example: { identifier: "budi@example.test", password: "password123" } }
      ),
      responses: { 200: ok("Login successful.", ref("LoginResult")), ...errs(401, 403, 422, 429, 500) },
    }),
  },
  "/api/auth/refresh": {
    post: op(T.auth, "Get a new access token", {
      security: PUBLIC,
      requestBody: body({
        type: "object",
        required: ["refreshToken"],
        properties: { refreshToken: { type: "string" } },
      }),
      responses: {
        200: ok("New access token.", { type: "object", properties: { accessToken: { type: "string" } } }),
        ...errs(401, 422, 429, 500),
      },
    }),
  },
  "/api/auth/forgot-password": {
    post: op(T.auth, "Request a password reset email", {
      description: "Always answers 200 with a generic message to prevent account enumeration.",
      security: PUBLIC,
      requestBody: body({
        type: "object",
        required: ["email"],
        properties: { email: { type: "string", format: "email" } },
      }),
      responses: { 200: ok("Generic message."), ...errs(422, 429, 500) },
    }),
  },
  "/api/auth/resend-verification": {
    post: op(T.auth, "Resend the verification email", {
      description: "Always answers 200 with a generic message. Strict limit: 5 requests / 15 minutes per IP.",
      security: PUBLIC,
      requestBody: body({
        type: "object",
        required: ["email"],
        properties: { email: { type: "string", format: "email" } },
      }),
      responses: { 200: ok("Generic message."), ...errs(422, 429) },
    }),
  },
  "/api/auth/reset-password": {
    post: op(T.auth, "Reset password with a reset token", {
      description: "All refresh tokens of the user are revoked on success.",
      security: PUBLIC,
      requestBody: body({
        type: "object",
        required: ["resetToken", "newPassword"],
        properties: {
          resetToken: { type: "string" },
          newPassword: { type: "string", format: "password", minLength: 8, maxLength: 72 },
        },
      }),
      responses: { 200: ok("Password reset."), ...errs(400, 422, 429, 500) },
    }),
  },
  "/api/auth/verify-email": {
    get: op(T.auth, "Verify email address", {
      description: "Returns an HTML page for browsers (`Accept: text/html`) and JSON otherwise.",
      security: PUBLIC,
      parameters: [query("token", { type: "string" }, "Email verification token from the email link.", true)],
      responses: {
        200: ok("Email verified.", ref("User")),
        ...errs(400, 404, 409, 500),
      },
    }),
  },
  "/api/auth/profile": {
    get: op(T.auth, "Get own profile", {
      responses: { 200: ok("Profile.", ref("User")), ...errs(401, 404, 500) },
    }),
    put: op(T.auth, "Update own profile (partial)", {
      requestBody: body({
        type: "object",
        minProperties: 1,
        properties: {
          fullName: { type: "string", maxLength: 255 },
          phoneNumber: { type: "string", pattern: "^\\+?\\d{7,15}$" },
          profilePicture: { type: "string", nullable: true },
        },
      }),
      responses: { 200: ok("Profile updated.", ref("User")), ...errs(401, 409, 422, 500) },
    }),
    delete: op(T.auth, "Delete own account", {
      description: "ADMIN accounts are rejected with 403. Related data is removed by DB cascade.",
      responses: { 200: ok("Account deleted."), ...errs(401, 403, 404, 500) },
    }),
  },
  "/api/auth/logout": {
    post: op(T.auth, "Log out (revoke a refresh token)", {
      requestBody: body({
        type: "object",
        required: ["refreshToken"],
        properties: { refreshToken: { type: "string" } },
      }),
      responses: { 200: ok("Logged out."), ...errs(401, 422, 500) },
    }),
  },

  // --- Emergency contacts ---------------------------------------------------
  "/api/emergency-contacts": {
    post: op(T.contacts, "Add an emergency contact", {
      description: "Max 5 contacts per user; omitted `priority` receives the lowest free value from 1 to 5. `priority` and `phoneNumber` are unique per user.",
      requestBody: body({ allOf: [ref("EmergencyContactInput"), { required: ["contactName", "phoneNumber"] }] }),
      responses: { 201: ok("Contact created.", ref("EmergencyContact")), ...errs(400, 401, 409, 422, 500) },
    }),
    get: op(T.contacts, "List own emergency contacts", {
      parameters: pageParams,
      responses: { 200: paged("Contacts ordered by priority.", ref("EmergencyContact")), ...errs(401, 500) },
    }),
  },
  "/api/emergency-contacts/{id}": {
    put: op(T.contacts, "Update an emergency contact (partial)", {
      parameters: [P.id],
      requestBody: body({ allOf: [ref("EmergencyContactInput"), { minProperties: 1 }] }),
      responses: { 200: ok("Contact updated.", ref("EmergencyContact")), ...errs(401, 404, 409, 422, 500) },
    }),
    delete: op(T.contacts, "Delete an emergency contact", {
      parameters: [P.id],
      responses: { 200: ok("Contact deleted."), ...errs(401, 404, 500) },
    }),
  },

  // --- Reports --------------------------------------------------------------
  "/api/reports": {
    post: op(T.reports, "Create an incident report", {
      description: "New reports are always `SUBMITTED`; sending `status` returns 422.",
      requestBody: body(
        { allOf: [ref("IncidentReportInput"), { required: ["category", "latitude", "longitude"] }] },
        {
          example: {
            category: "STREETLIGHT_OUT",
            description: "Terjadi sekitar pukul 21.00.",
            latitude: -6.2088,
            longitude: 106.8456,
            isAnonymous: true,
          },
        }
      ),
      responses: { 201: ok("Report created.", ref("IncidentReport")), ...errs(401, 422, 500) },
    }),
    get: op(T.reports, "Public report feed", {
      description: "Reports from all users, newest first. `REJECTED` reports are never listed. Distance filter needs both `lat` and `lng`.",
      parameters: [
        ...pageParams,
        query("category", ref("IncidentCategory"), "Filter by category."),
        query("status", { type: "string", enum: ["SUBMITTED", "IN_REVIEW", "FORWARDED", "RESOLVED"] }, "Filter by public status (`REJECTED` → 422)."),
        query("days", { type: "integer", minimum: 1, maximum: 365 }, "Only reports created in the last N days."),
        ...latLngQuery(false),
        radiusQuery,
        query("sort", { type: "string", enum: ["latest", "distance"], default: "latest" }, "`distance` requires lat/lng."),
      ],
      responses: { 200: paged("Report feed.", ref("IncidentReport")), ...errs(401, 422, 500) },
    }),
  },
  "/api/reports/mine": {
    get: op(T.reports, "List own reports", {
      parameters: pageParams,
      responses: { 200: paged("Own reports (including REJECTED).", ref("IncidentReport")), ...errs(401, 500) },
    }),
  },
  "/api/reports/hotspots": {
    get: op(T.reports, "Report density hotspots for the map", {
      description: "Groups non-REJECTED reports on a 0.005° grid. `level`: HIGH (≥10), MEDIUM (≥4), LOW.",
      parameters: [
        ...latLngQuery(true),
        radiusQuery,
        query("days", { type: "integer", minimum: 1, maximum: 365, default: 30 }, "Look-back window in days (default 30)."),
      ],
      responses: {
        200: ok("Hotspots ordered by count (max 200 cells).", { type: "array", items: ref("Hotspot") }),
        ...errs(401, 422, 500),
      },
    }),
  },
  "/api/reports/{id}": {
    get: op(T.reports, "Get report detail", {
      parameters: [P.id],
      responses: { 200: ok("Report detail.", ref("IncidentReport")), ...errs(401, 404, 500) },
    }),
    put: op(T.reports, "Update own report (partial)", {
      parameters: [P.id],
      requestBody: body({ allOf: [ref("IncidentReportInput"), { minProperties: 1 }] }),
      responses: { 200: ok("Report updated.", ref("IncidentReport")), ...errs(401, 404, 422, 500) },
    }),
    delete: op(T.reports, "Delete own report", {
      description: "Media, likes, and comments are removed by cascade.",
      parameters: [P.id],
      responses: { 200: ok("Report deleted."), ...errs(401, 404, 500) },
    }),
  },
  "/api/reports/{id}/like": {
    post: op(T.reports, "Like a report (idempotent)", {
      parameters: [P.id],
      responses: { 200: ok("Incident report liked.", ref("LikeState")), ...errs(401, 404, 500) },
    }),
    delete: op(T.reports, "Unlike a report (idempotent)", {
      parameters: [P.id],
      responses: { 200: ok("Incident report unliked.", ref("LikeState")), ...errs(401, 404, 500) },
    }),
  },
  "/api/reports/{id}/comments": {
    get: op(T.reports, "List report comments (oldest first)", {
      parameters: [P.id, ...pageParams],
      responses: { 200: paged("Comments.", ref("ReportComment")), ...errs(401, 404, 500) },
    }),
    post: op(T.reports, "Add a comment", {
      parameters: [P.id],
      requestBody: body(
        {
          type: "object",
          required: ["content"],
          properties: { content: { type: "string", minLength: 1, maxLength: 500 } },
        },
        { example: { content: "Hati-hati, jalannya gelap." } }
      ),
      responses: { 201: ok("Comment created.", ref("ReportComment")), ...errs(401, 404, 422, 500) },
    }),
  },
  "/api/reports/{id}/comments/{commentId}": {
    delete: op(T.reports, "Delete a comment (author or ADMIN)", {
      parameters: [P.id, P.commentId],
      responses: { 200: ok("Comment deleted."), ...errs(401, 404, 500) },
    }),
  },

  // --- Report media ---------------------------------------------------------
  "/api/reports/{reportId}/media": {
    post: op(T.media, "Upload one media file to a report", {
      description: "Only the report owner. `image/*` or `video/*`, max 20 MB. Stored on Cloudinary.",
      parameters: [P.reportId],
      requestBody: {
        required: true,
        content: {
          "multipart/form-data": {
            schema: {
              type: "object",
              required: ["file"],
              properties: { file: { type: "string", format: "binary" } },
            },
          },
        },
      },
      responses: { 201: ok("Media uploaded.", ref("ReportMedia")), ...errs(401, 404, 422, 500, 502) },
    }),
    get: op(T.media, "List report media", {
      parameters: [P.reportId, ...pageParams],
      responses: { 200: paged("Media, oldest first.", ref("ReportMedia")), ...errs(401, 404, 500) },
    }),
  },
  "/api/reports/{reportId}/media/{mediaId}": {
    delete: op(T.media, "Delete one media file", {
      parameters: [P.reportId, P.mediaId],
      responses: { 200: ok("Media deleted."), ...errs(401, 404, 500) },
    }),
  },

  // --- Guides ---------------------------------------------------------------
  "/api/guides": {
    get: op(T.guides, "List guides (public)", {
      security: PUBLIC,
      parameters: pageParams,
      responses: { 200: paged("Guides, newest first.", ref("Guide")), ...errs(500) },
    }),
    post: op(T.guides, "Create a guide (admin)", {
      requestBody: body({ allOf: [ref("GuideInput"), { required: ["title", "category", "content"] }] }),
      responses: { 201: ok("Guide created.", ref("Guide")), ...errs(401, 403, 422, 500) },
    }),
  },
  "/api/guides/{id}": {
    get: op(T.guides, "Get guide detail (public)", {
      security: PUBLIC,
      parameters: [P.id],
      responses: { 200: ok("Guide.", ref("Guide")), ...errs(404, 500) },
    }),
    put: op(T.guides, "Update a guide (admin, partial)", {
      parameters: [P.id],
      requestBody: body({ allOf: [ref("GuideInput"), { minProperties: 1 }] }),
      responses: { 200: ok("Guide updated.", ref("Guide")), ...errs(401, 403, 404, 422, 500) },
    }),
    delete: op(T.guides, "Delete a guide (admin)", {
      parameters: [P.id],
      responses: { 200: ok("Guide deleted."), ...errs(401, 403, 404, 500) },
    }),
  },

  // --- Friendships ----------------------------------------------------------
  "/api/friendships/request": {
    post: op(T.friendships, "Send a friend request", {
      requestBody: body({
        type: "object",
        required: ["addresseeId"],
        properties: { addresseeId: { type: "string" } },
      }),
      responses: { 201: ok("Request sent.", ref("Friendship")), ...errs(400, 401, 404, 409, 422, 500) },
    }),
  },
  "/api/friendships": {
    get: op(T.friendships, "List friends (ACCEPTED)", {
      parameters: pageParams,
      responses: { 200: paged("Friendships.", ref("Friendship")), ...errs(401, 500) },
    }),
  },
  "/api/friendships/requests": {
    get: op(T.friendships, "List incoming friend requests (PENDING)", {
      parameters: pageParams,
      responses: { 200: paged("Incoming requests.", ref("Friendship")), ...errs(401, 500) },
    }),
  },
  "/api/friendships/{id}/accept": {
    patch: op(T.friendships, "Accept a friend request (addressee only)", {
      parameters: [P.id],
      responses: { 200: ok("Request accepted.", ref("Friendship")), ...errs(401, 404, 409, 500) },
    }),
  },
  "/api/friendships/{id}/reject": {
    patch: op(T.friendships, "Reject a friend request (addressee only)", {
      parameters: [P.id],
      responses: { 200: ok("Request rejected.", ref("Friendship")), ...errs(401, 404, 409, 500) },
    }),
  },
  "/api/friendships/{id}": {
    delete: op(T.friendships, "Unfriend", {
      parameters: [P.id],
      responses: { 200: ok("Friendship removed."), ...errs(401, 404, 500) },
    }),
  },

  // --- Notifications --------------------------------------------------------
  "/api/notifications": {
    get: op(T.notifications, "List own notifications", {
      parameters: pageParams,
      responses: { 200: paged("Notifications, newest first.", ref("Notification")), ...errs(401, 500) },
    }),
  },
  "/api/notifications/unread-count": {
    get: op(T.notifications, "Count unread notifications", {
      responses: {
        200: ok("Unread count.", { type: "object", properties: { count: { type: "integer" } } }),
        ...errs(401, 500),
      },
    }),
  },
  "/api/notifications/read-all": {
    patch: op(T.notifications, "Mark all notifications as read", {
      responses: {
        200: ok("Updated count.", { type: "object", properties: { updated: { type: "integer" } } }),
        ...errs(401, 500),
      },
    }),
  },
  "/api/notifications/{id}/read": {
    patch: op(T.notifications, "Mark one notification as read", {
      parameters: [P.id],
      responses: { 200: ok("Notification read.", ref("Notification")), ...errs(401, 404, 500) },
    }),
  },
  "/api/notifications/{id}": {
    delete: op(T.notifications, "Delete one notification", {
      parameters: [P.id],
      responses: { 200: ok("Notification deleted."), ...errs(401, 404, 500) },
    }),
  },

  // --- Sharing sessions -----------------------------------------------------
  "/api/sharing-sessions": {
    post: op(T.sharing, "Start a location sharing session", {
      description: "Empty body = share with all ACCEPTED friends for 120 minutes, no destination.",
      requestBody: body(
        {
          type: "object",
          properties: {
            viewerIds: { type: "array", minItems: 1, items: { type: "string" } },
            durationMinutes: { type: "integer", minimum: 1, maximum: 720, default: 120 },
            destination: ref("Destination"),
          },
        },
        {
          required: false,
          example: { durationMinutes: 60, destination: { name: "Kos", latitude: -6.2, longitude: 106.8 } },
        }
      ),
      responses: {
        201: ok("Session rows (one per viewer).", { type: "array", items: ref("SharingSession") }),
        ...errs(400, 401, 409, 422, 500),
      },
    }),
  },
  "/api/sharing-sessions/active": {
    get: op(T.sharing, "List active sessions (owner or viewer)", {
      parameters: pageParams,
      responses: { 200: paged("Active session rows.", ref("SharingSession")), ...errs(401, 500) },
    }),
  },
  "/api/sharing-sessions/{id}": {
    get: op(T.sharing, "Get session row detail (owner or viewer)", {
      parameters: [P.id],
      responses: { 200: ok("Session row.", ref("SharingSession")), ...errs(401, 404, 500) },
    }),
  },
  "/api/sharing-sessions/{id}/location": {
    get: op(T.sharing, "Get the owner's latest location (viewer only)", {
      parameters: [P.id],
      responses: {
        200: ok("Owner location.", {
          type: "object",
          properties: {
            sessionId: { type: "string" },
            ownerId: { type: "string" },
            ownerLocation: ref("OwnerLocation"),
          },
        }),
        ...errs(401, 404, 409, 500),
      },
    }),
  },
  "/api/sharing-sessions/{id}/stop": {
    patch: op(T.sharing, "Stop a session (owner only)", {
      description: "`arrived: true` notifies viewers with `SHARE_ARRIVED`.",
      parameters: [P.id],
      requestBody: body(
        { type: "object", properties: { arrived: { type: "boolean" } } },
        { required: false, example: { arrived: true } }
      ),
      responses: {
        200: ok("Stopped session rows.", { type: "array", items: ref("SharingSession") }),
        ...errs(401, 404, 409, 422, 500),
      },
    }),
  },

  // --- Live location --------------------------------------------------------
  "/api/location": {
    put: op(T.location, "Update own live location", {
      description: "Requires an active sharing session (otherwise 409). Limited to 30 requests per minute per user.",
      requestBody: body(
        { type: "object", required: ["latitude", "longitude"], properties: { latitude, longitude } },
        { example: { latitude: -6.2088, longitude: 106.8456 } }
      ),
      responses: { 200: ok("Location stored.", ref("LiveLocation")), ...errs(401, 409, 422, 429, 500) },
    }),
  },

  // --- Facilities -----------------------------------------------------------
  "/api/facilities": {
    get: op(T.facilities, "List nearby facilities", {
      description: "Ordered by distance (Haversine). No `page`; response has no `meta`.",
      parameters: [
        ...latLngQuery(true),
        radiusQuery,
        query(
          "type",
          { type: "string", example: "POLICE,HOSPITAL" },
          "One or more FacilityType values, comma separated (repeated params also accepted)."
        ),
        query("limit", { type: "integer", minimum: 1, maximum: 100, default: 30 }, "Max items (default 30, max 100)."),
      ],
      responses: {
        200: ok("Facilities with distanceKm.", { type: "array", items: ref("Facility") }),
        ...errs(401, 422, 500),
      },
    }),
    post: op(T.facilities, "Create a facility (admin)", {
      requestBody: body({ allOf: [ref("FacilityInput"), { required: ["name", "type", "latitude", "longitude"] }] }),
      responses: { 201: ok("Facility created.", ref("Facility")), ...errs(401, 403, 422, 500) },
    }),
  },
  "/api/facilities/{id}": {
    get: op(T.facilities, "Get facility detail", {
      parameters: [P.id],
      responses: { 200: ok("Facility.", ref("Facility")), ...errs(401, 404, 500) },
    }),
    put: op(T.facilities, "Update a facility (admin, partial)", {
      parameters: [P.id],
      requestBody: body({ allOf: [ref("FacilityInput"), { minProperties: 1 }] }),
      responses: { 200: ok("Facility updated.", ref("Facility")), ...errs(401, 403, 404, 422, 500) },
    }),
    delete: op(T.facilities, "Delete a facility (admin)", {
      parameters: [P.id],
      responses: { 200: ok("Facility deleted."), ...errs(401, 403, 404, 500) },
    }),
  },

  // --- Users ----------------------------------------------------------------
  "/api/users/search": {
    get: op(T.users, "Search users by username or full name", {
      parameters: [query("q", { type: "string", minLength: 1 }, "Search text.", true), ...pageParams],
      responses: { 200: paged("Matching users (excluding self).", ref("PublicUser")), ...errs(401, 422, 500) },
    }),
  },
  "/api/users/{id}": {
    get: op(T.users, "Get a public user profile", {
      parameters: [P.id],
      responses: { 200: ok("Public profile with friendshipStatus.", ref("PublicUserDetail")), ...errs(401, 404, 500) },
    }),
  },
  "/api/users/{id}/friends": {
    get: op(T.users, "List a user's friends", {
      parameters: [P.id, ...pageParams],
      responses: { 200: paged("Friends.", ref("PublicUser")), ...errs(401, 404, 500) },
    }),
  },

  // --- SOS ------------------------------------------------------------------
  "/api/sos": {
    post: op(T.sos, "Trigger SOS (idempotent)", {
      description: "201 creates a new ACTIVE alert and notifies friends/matching contacts; 200 updates the existing ACTIVE alert. Limited to 5 requests per minute per user.",
      requestBody: body(
        {
          type: "object",
          required: ["category", "latitude", "longitude"],
          properties: {
            category: ref("SosCategory"),
            latitude,
            longitude,
            message: { type: "string", nullable: true, maxLength: 500 },
          },
        },
        { example: { category: "MEDICAL", latitude: -6.2088, longitude: 106.8456, message: null } }
      ),
      responses: {
        201: ok("SOS alert triggered successfully.", ref("SosTriggerResult")),
        200: ok("Active SOS alert updated successfully.", ref("SosTriggerResult")),
        ...errs(401, 422, 429, 500),
      },
    }),
    get: op(T.sos, "List own SOS history", {
      parameters: pageParams,
      responses: { 200: paged("SOS alerts, newest first.", ref("SosAlert")), ...errs(401, 500) },
    }),
  },
  "/api/sos/active": {
    get: op(T.sos, "Get own active SOS", {
      responses: {
        200: ok("Active alert, or null.", { allOf: [ref("SosAlert")], nullable: true }),
        ...errs(401, 500),
      },
    }),
  },
  "/api/sos/{id}/resolve": {
    patch: op(T.sos, "Resolve or cancel own active SOS", {
      parameters: [P.id],
      requestBody: body({
        type: "object",
        required: ["status"],
        properties: { status: { type: "string", enum: ["RESOLVED", "CANCELLED"] } },
      }),
      responses: { 200: ok("SOS updated.", ref("SosAlert")), ...errs(401, 404, 409, 422, 500) },
    }),
  },

  // --- Admin ----------------------------------------------------------------
  "/api/admin/stats": {
    get: op(T.admin, "Dashboard statistics", {
      responses: { 200: ok("Statistics.", ref("AdminStats")), ...errs(401, 403, 500) },
    }),
  },
  "/api/admin/sos": {
    get: op(T.admin, "List all SOS alerts", {
      parameters: [
        query("status", ref("SosStatus"), "Filter by status."),
        query("category", ref("SosCategory"), "Filter by category."),
        ...pageParams,
      ],
      responses: { 200: paged("SOS alerts, newest first.", ref("AdminSosAlert")), ...errs(401, 403, 422, 500) },
    }),
  },
  "/api/admin/sos/{id}": {
    get: op(T.admin, "Get SOS detail with owner's emergency contacts", {
      parameters: [P.id],
      responses: { 200: ok("SOS detail.", ref("AdminSosAlert")), ...errs(401, 403, 404, 500) },
    }),
  },
  "/api/admin/sos/{id}/resolve": {
    patch: op(T.admin, "Resolve or cancel an active SOS", {
      description: "`status` defaults to RESOLVED. Notifies the owner (SYSTEM).",
      parameters: [P.id],
      requestBody: body(
        { type: "object", properties: { status: { type: "string", enum: ["RESOLVED", "CANCELLED"], default: "RESOLVED" } } },
        { required: false, example: { status: "RESOLVED" } }
      ),
      responses: { 200: ok("SOS updated.", ref("AdminSosAlert")), ...errs(401, 403, 404, 409, 422, 500) },
    }),
  },
  "/api/admin/reports": {
    get: op(T.admin, "List all reports (including REJECTED)", {
      parameters: [
        query("status", ref("ReportStatus"), "Filter by status."),
        query("category", ref("IncidentCategory"), "Filter by category."),
        ...pageParams,
      ],
      responses: { 200: paged("Reports, newest first.", ref("AdminReport")), ...errs(401, 403, 422, 500) },
    }),
  },
  "/api/admin/reports/{id}": {
    get: op(T.admin, "Get report detail (author always visible)", {
      parameters: [P.id],
      responses: { 200: ok("Report detail.", ref("AdminReport")), ...errs(401, 403, 404, 500) },
    }),
    delete: op(T.admin, "Delete a report and its media", {
      parameters: [P.id],
      responses: { 200: ok("Report deleted."), ...errs(401, 403, 404, 500) },
    }),
  },
  "/api/admin/reports/{id}/status": {
    patch: op(T.admin, "Change report status", {
      description: "A changed status notifies the reporter (REPORT).",
      parameters: [P.id],
      requestBody: body(
        {
          type: "object",
          required: ["status"],
          properties: {
            status: ref("ReportStatus"),
            statusNote: { type: "string", nullable: true, maxLength: 500 },
          },
        },
        { example: { status: "IN_REVIEW", statusNote: "Sedang diverifikasi." } }
      ),
      responses: { 200: ok("Report updated.", ref("AdminReport")), ...errs(401, 403, 404, 422, 500) },
    }),
  },
  "/api/admin/users": {
    get: op(T.admin, "List users", {
      parameters: [
        query("q", { type: "string" }, "Search username, full name, or email."),
        query("role", ref("UserRole"), "Filter by role."),
        ...pageParams,
      ],
      responses: { 200: paged("Users.", ref("AdminUser")), ...errs(401, 403, 422, 500) },
    }),
  },
};

// ---------------------------------------------------------------------------
// Document
// ---------------------------------------------------------------------------

const openapiSpec = {
  openapi: "3.0.3",
  info: {
    title: "ResQ Backend API",
    version: pkg.version,
    description:
      "REST API for the ResQ emergency and safety mobile app.\n\n" +
      "**How to try it:** call `POST /api/auth/login`, copy `data.accessToken`, " +
      "click **Authorize**, and paste the token (without the `Bearer ` prefix).\n\n" +
      "Every response uses the standard envelope (`SuccessResponse`, `PaginatedResponse`, " +
      "or `ErrorResponse`). Full business rules: `docs/API_REFERENCE.md`.",
  },
  servers: [
    { url: "/", description: "Current host (works locally and when deployed)" },
    { url: "http://localhost:3000", description: "Local development" },
  ],
  tags: Object.values(T).map((name) => ({ name })),
  security: [{ bearerAuth: [] }],
  components: {
    securitySchemes: {
      bearerAuth: { type: "http", scheme: "bearer", bearerFormat: "JWT" },
    },
    schemas,
    responses,
    parameters,
  },
  paths,
};

module.exports = { openapiSpec };
