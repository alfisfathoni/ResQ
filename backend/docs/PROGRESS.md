# ResQ Backend — Status Pengerjaan

> **Terakhir diperbarui:** 2026-11-29 (T16 — Swagger/OpenAPI R-3.5; sebelumnya T15 — seed data demo R-3.2 dan database export R-3.3)
> **Sumber kebenaran:** HANYA kode — seluruh `src/` (app.js, routes, controllers, services, validations, middleware, utils, config), `prisma/schema.prisma`, dan seluruh migrasi Prisma. Dokumentasi lama TIDAK dijadikan acuan.
> **Metode:** Setiap file di `src/` dibaca baris per baris. Jika dokumen lama bertentangan dengan kode, kode yang menang dan dokumen diperbarui mengikuti kode.
> **Aturan:** Setiap kali menyelesaikan atau mengubah fitur, perbarui tabel di bawah ini. Status yang jujur lebih berguna daripada status yang optimis.

## Ringkasan (kondisi backend saat ini)

Backend ResQ kini memiliki **sebelas modul fitur yang berfungsi penuh** end-to-end (route → controller → service → validasi → Prisma):
**Authentication (termasuk User Profile)**, **Emergency Contact**, **Incident Report**, **Report Media**, **Guide**, **Friendship**, **Notification**, **Sharing Session** (+ Lokasi Live, R-1.2), **User Utility**, **SOS** (R-1.3), dan **Facility** (baca, R-2.1). Semua model lama, `SosAlert`, `Facility` (baca), serta `ReportLike` dan `ReportComment` (R-3.1, bagian modul Incident Report) sudah memiliki API; CRUD admin fasilitas menyusul di roadmap 2.3.

Infrastruktur lintas-sistem & keamanan:
- **Security Middlewares (Turn 2)**:
  - **Helmet**: proteksi HTTP security headers global di `app.js`.
  - **Morgan**: HTTP request logging (`dev` format).
  - **Rate Limiting**: `express-rate-limit` pada endpoint autentikasi publik (maks 20 req / 15 mnt), `POST /api/sos` (5 / menit per user), dan `PUT /api/location` (30 / menit per user; `LOCATION_RATE_LIMIT_MAX`).
- **Standardized Pagination (Turn 2)**:
  - Utility `utils/pagination.js` (`parsePagination`, `buildPaginationMeta`) menormalisasi `page` & `limit` (default: 1 & 10, batas maksimal: 50).
  - Response helper `sendPaginated` di `utils/response.js` mengembalikan struktur `{ status: "success", data: [...], meta: { page, limit, total, totalPages } }`.
  - Terintegrasi di seluruh listing endpoint (reports, guides, notifications, friendships, users search/friends, sharing sessions, emergency contacts, report media).
- **Global error handler** (`middleware/error.middleware.js`) terpasang paling akhir di `app.js`.
- **Shared ServiceError** (`utils/service-error.js`) menggantikan duplikasi per-service.
- **asyncHandler** (`utils/async-handler.js`) membungkus seluruh controller CRUD (auth controller tetap `try/catch` lokal).
- **Role middleware** (`authorize`, `isAdmin`) sudah diimplementasikan dan dipakai di route admin Guide.
- **Notification business integration**: event pertemanan & sharing session membuat notifikasi secara best-effort.

- **API Documentation interaktif (T16 / R-3.5)**: Swagger UI di `GET /api-docs` dan spesifikasi OpenAPI 3.0 mentah di `GET /api-docs.json` (publik, tanpa token).

Legenda status:
- ✅ **Selesai** — terimplementasi penuh (route, controller, service, validasi) dan diverifikasi dari kode.
- 🟡 **Sebagian** — ada sebagian, masih ada TODO / placeholder.
- ⬜ **Belum** — belum ada implementasi sama sekali.

## Peta Fase

| Fase | Item | Status |
| --- | --- | --- |
| Phase 1 — Item 1 | Guide Module | ✅ |
| Phase 1 — Item 2 | Emergency Contact Module | ✅ |
| Phase 1 — Item 3 | Friendship Module | ✅ |
| Phase 1 — Item 4 | Notification Module | ✅ |
| Phase 1 — Item 5 | Sharing Session Module | ✅ |
| Phase 1 — Item 6 | User Utility Module | ✅ |
| Phase 2 — Item 1 | Notification Business Integration | ✅ |
| Phase 2 — Item 2 | Global Error Handling | ✅ |
| Turn 2 (T2) — 0.2 | Core Security & Logging (Helmet, Morgan, Rate Limit) | ✅ |
| Turn 2 (T2) — 0.3 | Standardized Pagination & Metadata Response | ✅ |
| Turn 4 (T4) — 0.7 | `resend-verification`, halaman reset password, verify-email HTML, flag `AUTO_VERIFY_EMAIL` | ✅ |
| Turn 5 (T5) — 0.8 | Persiapan deploy (bagian kode + panduan): `trust proxy`, redaksi token di log, rate limit dapat diatur, `DEPLOYMENT.md`. **Deploy belum dilakukan.** | ✅ (kode) / ⬜ (deploy) |
| Turn 6 (T6) — 0.9 | Postman collection + environment (`postman/`) dan README akar (`README.md`) | ✅ |
| Turn 7 (T7) — 1.3 | Modul SOS (`/api/sos`) + util normalisasi nomor telepon (`utils/phone.js`) | ✅ |
| Turn 9 (T9) — 1.2 | Lokasi live + Safe Companion (`PUT /api/location`, `GET /sharing-sessions/:id/location`, `ownerLocation`, expiry lazy, `arrived`) | ✅ |
| Turn 10 (T10) — 2.1 | Fasilitas: `GET /api/facilities` (Haversine, `$queryRaw`) + `GET /api/facilities/:id` + seed awal 77 fasilitas Jabodetabek | ✅ |
| F1 — Audit T8-T10 | Perbaikan `REJECTED`, limiter lokasi, jarak 2 desimal, bentuk/hitungan laporan, privasi profil, Postman, dan dokumentasi | ✅ (termasuk verifikasi PostgreSQL read-only Task 6b) |
| F2 — Sumber data fasilitas OSM | Skrip fetch per jenis dengan retry dan `--bbox`; batas `POLICE` 80 / `HOSPITAL` 80 / `CLINIC` 100 / `FIRE_STATION` 50 / `BUS_STOP` 200 / `TRAIN_STATION` 80; `CLINIC`: `amenity=clinic`, `healthcare=clinic/centre`; checker target 8 per jenis/80 total; seed additive-only mencocokkan nama+jenis+koordinat bulat 6 desimal; atribusi dan panduan OSM | ✅ (kode & skrip; dataset belum diganti) |
| T13 — Tes otomatis minimal (auth, reports, SOS) | Node.js built-in test runner (`npm test`); tes validator/middleware auth dan login, privasi/akses report, validasi dan resolusi SOS menggunakan mock Prisma; tidak membutuhkan database atau dependensi baru | ✅ (13 tes lokal lulus) |
| T14 — 3.1 Like dan komentar laporan | `POST/DELETE /api/reports/:id/like` (idempoten), `GET/POST /api/reports/:id/comments` (paginasi, maks 500 karakter), `DELETE /api/reports/:id/comments/:commentId` (penulis atau ADMIN); aturan visibilitas `REJECTED` sama dengan detail; 6 tes baru dengan mock Prisma | ✅ (19 tes lokal lulus; belum diuji pada PostgreSQL asli) |
| T15 — 3.2 Seed data demo | `prisma/seed/demo.json` + `seedDemoData()` di `prisma/seed.js` (hanya bila `SEED_DEMO_PASSWORD` terisi): 3 user demo, 6 kontak darurat, 3 pertemanan `ACCEPTED`, 22 laporan Jabodetabek (9 kategori, 4 status, anonim/tidak), klaster hotspots `HIGH`/`MEDIUM`/`LOW`, 12 like, 7 komentar, 6 SOS (1 `ACTIVE`). Idempoten dan additive-only | ✅ (diuji pada PostgreSQL 17 lokal: seed 2x tanpa duplikasi, hotspots menghasilkan HIGH 10 / MEDIUM 5 / LOW) |
| T15 — 3.3 Database export | `database/resq_dump.sql` (pg_dump `--no-owner --no-privileges --clean --if-exists`) + `npm run db:dump` (`scripts/db-dump.js`); restore didokumentasikan di README dan PROJECT_OVERVIEW | ✅ (direstore ke DB kosong tanpa error; jumlah baris semua tabel sama; `migrate deploy` tanpa migrasi tertunda; server + login/feed/hotspots/admin SOS OK pada DB hasil restore) |
| Phase 2 — Item 3 / T16 — R-3.5 | API Documentation (Swagger/OpenAPI): `GET /api-docs` (Swagger UI) + `GET /api-docs.json`; spesifikasi di `src/docs/openapi.js` mencakup 74 operasi, `bearerAuth`, envelope standar, dan enum; CSP khusus `/api-docs`; tes cakupan route | ✅ (23 tes lokal lulus; spesifikasi lolos `swagger-parser`; UI dirender di Chrome headless tanpa pelanggaran CSP) |

## Status Per Fitur

| Fitur | Status | Catatan (berdasarkan kode) |
| --- | --- | --- |
| **Authentication** | ✅ | register, login (email/username), refresh, logout, verify-email (HTML untuk browser, JSON untuk API), resend-verification, forgot/reset-password (+ halaman browser `GET /reset-password`). Diproteksi rate limiter (default maks 20 req/15 min; resend-verification 5 req/15 min; refresh 100 req/15 min; semuanya dapat diatur lewat env). Controller auth masih `try/catch` lokal. |
| **User Profile** | ✅ | Bagian modul auth: `GET/PUT/DELETE /api/auth/profile`. Update terbatas `fullName`, `phoneNumber`, `profilePicture`. DELETE menolak ADMIN (403). |
| **Emergency Contact** | ✅ | CRUD penuh. Maks 5/user, `priority` unik 1-5, `phoneNumber` unik per user. Listing mendukung paginasi & meta. |
| **Incident Report** | ✅ | CRUD penuh. `category` enum (termasuk `HARASSMENT`, `PUBLIC_FACILITY`), `isAnonymous`, `status` default `SUBMITTED` (tidak bisa diubah pelapor). Koordinat divalidasi & di-serialize ke `Number`. Feed/detail publik kecuali `REJECTED` (hanya pemilik; selain pemilik termasuk ADMIN mendapat 404); `/mine` tetap memuat `REJECTED` sendiri. Item memuat `isMine` dan hitungan sosial dari relasi; jarak 2 desimal. PUT/DELETE owner-only. Listing mendukung paginasi & meta. |
| **Report Media** | ✅ | Upload (Multer→Cloudinary), list, delete. Hapus asset best-effort lalu hapus baris DB. Listing mendukung paginasi & meta. |
| **Guide** | ✅ | `GET /` & `GET /:id` publik; `POST`/`PUT`/`DELETE` admin (`authenticate` + `isAdmin`). Kategori enum `GuideCategory`. Listing mendukung paginasi & meta. |
| **Friendship** | ✅ | request, list friends, list incoming requests, accept, reject, remove. Cek dua arah; revive `REJECTED`→`PENDING`. Listing mendukung paginasi & meta. |
| **Notification** | ✅ | list, unread-count, read, read-all, delete. Dibuat via event bisnis (bukan endpoint create langsung). Listing mendukung paginasi & meta. |
| **Sharing Session** | ✅ | start (`viewerIds` subset teman ACCEPTED / default semua, `durationMinutes` default 120 maks 720 → `expiresAt`, `destination`), list active (+`ownerLocation` untuk baris viewer), detail, `GET /:id/location` (viewer), stop (`arrived` → `SHARE_ARRIVED`, lokasi owner dihapus). Satu sesi aktif per owner (kunci advisory per owner). Kedaluwarsa lazy tanpa cron. Listing aktif mendukung paginasi & meta. |
| **Lokasi Live (R-1.2)** | ✅ | `PUT /api/location` memperbarui `lastLatitude/lastLongitude/locationUpdatedAt`; **409** tanpa sesi berbagi aktif; limiter 30 request per menit per user (env `LOCATION_RATE_LIMIT_MAX`, counter per proses). |
| **Facility (R-2.1)** | ✅ | `GET /` (wajib `lat`+`lng`; `radiusKm` default 5 maks 50; `type` banyak dipisah koma; `limit` default 30 maks 100) terurut jarak; `distanceKm` 2 desimal; `GET /:id` (404 bila tidak ada). Hanya baca; CRUD admin di roadmap 2.3. File seed masih berisi 77 fasilitas lama berkoordinat perkiraan sampai manusia menjalankan alur F2. |
| **User Utility** | ✅ | search (by username/fullName), detail (+`friendshipStatus`), list friends. Hanya field publik. Search & friends list mendukung paginasi & meta. |
| **Notification Integration** | ✅ | friendship (FRIEND_REQUEST, FRIEND_ACCEPTED) & sharing session (SHARE_SESSION, SHARE_ARRIVED) membuat notifikasi best-effort via `notification.service`. |
| **Security & Logging** | ✅ | Helmet secure headers, Morgan HTTP request logging (nilai `?token=` diganti `[REDACTED]`), express-rate-limit pada auth (batas dapat diatur via env), SOS (5/menit per user), dan lokasi (30/menit per user; `LOCATION_RATE_LIMIT_MAX`), `trust proxy` via env `TRUST_PROXY`. |
| **Standardized Pagination** | ✅ | Helper `utils/pagination.js` (`parsePagination`, `buildPaginationMeta`) + `sendPaginated` di `utils/response.js`. Capped limit 50. |
| **Global Error Handler** | ✅ | `middleware/error.middleware.js` terdaftar terakhir di `app.js`; map `ServiceError` + 500 generik tanpa bocor stack. |
| **Shared ServiceError** | ✅ | `utils/service-error.js`; tiap service import & re-export. Tidak ada lagi duplikasi kelas. |
| **asyncHandler** | ✅ | `utils/async-handler.js`; dipakai semua controller CRUD. Auth controller pengecualian (try/catch lokal). |
| **Admin / Role Middleware** | ✅ | `role.middleware.js` — `authorize(...roles)` + `isAdmin`. Dipakai di route admin Guide. (Dulu placeholder 501.) |
| **Upload Middleware** | ✅ | multer memory storage, limit 20MB, filter `image/*` & `video/*`. |
| **Auth Middleware** | ✅ | verifikasi Bearer, isi `req.user = { id, role }`, gagal → 401. |
| **Cloudinary** | ✅ | `uploadBuffer`, `deleteAsset`, `publicIdFromUrl`. |
| **JWT** | ✅ | 4 tipe token: access, refresh, email-verification, password-reset. |
| **Mail** | ✅ | Nodemailer (lazy), email verifikasi & reset. Link reset mengarah ke `APP_URL/reset-password?token=`. |
| **Prisma** | ✅ | Singleton client + verifikasi `SELECT 1` saat start. Skema + migrasi `init`. |
| **API Reference (markdown)** | ✅ | `docs/API_REFERENCE.md` mencakup seluruh 9 modul (diverifikasi ulang terhadap route/controller/validasi). |
| **Swagger / OpenAPI (R-3.5)** | ✅ | `swagger-ui-express` di `app.js`: `GET /api-docs` (UI interaktif, tombol **Authorize** untuk Bearer JWT, *Try it out* memakai server relatif `/`) dan `GET /api-docs.json`. Spesifikasi ditulis manual di `src/docs/openapi.js`. Helmet memakai CSP longgar **hanya** untuk path `/api-docs*` (`style-src 'unsafe-inline'`, `img-src data:`, tanpa `upgrade-insecure-requests`); route lain tetap memakai CSP default helmet, dan `/reset-password` tetap memakai CSP nonce miliknya. `test/openapi.test.js` gagal bila ada route di `app.js` yang tidak tercantum di spesifikasi (atau sebaliknya). |
| **Testing** | ✅ (T13, T14, T16) | `npm test` memakai `node:test`; 23 tes auth, reports, like/komentar laporan, SOS, dan OpenAPI lulus. Service diuji dengan mock; tidak ada koneksi atau operasi database. |
| **Documentation** | ✅ | Folder `docs/` diaudit ulang & disinkronkan dengan kode pada tanggal di atas. |
| **R-1.1 Migrasi skema** | ✅ | Migrasi tunggal `resq_extend_schema`: model baru `SosAlert`, `Facility`, `ReportLike`, `ReportComment`; field baru di `User`, `SharingSession`, `IncidentReport`; enum baru dan nilai enum tambahan. `SosAlert` kini punya API (R-1.3), `Facility` punya API baca (R-2.1), `ReportLike` dan `ReportComment` punya API (R-3.1). |
| **Seed Data Demo (R-3.2)** | ✅ | `seedDemoData()` membaca `prisma/seed/demo.json`, memvalidasi enum, koordinat Jabodetabek, referensi user/judul, panjang komentar, dan maksimal 1 SOS `ACTIVE` per user. Sebelum `create`, setiap baris dicocokkan dengan kuncinya: laporan (user + kategori + judul + koordinat 6 desimal), SOS (user + kategori + status + koordinat; `ACTIVE` dilewati bila user sudah punya SOS aktif), komentar (laporan + penulis + isi), kontak (user + nomor/prioritas, batas 5), pertemanan (dua arah, status apa pun), like (`createMany` + `skipDuplicates`). Seed tidak memakai `deleteMany`/`truncate` dan tidak mengubah baris lama. `createdAt` relatif terhadap waktu seed (0-18 hari), sehingga masuk jendela default hotspots 30 hari. Tanpa `SEED_DEMO_PASSWORD`, user dan data demo dilewati dengan log yang jelas. |
| **Database Export (R-3.3)** | ✅ | `database/resq_dump.sql`: struktur (10 enum, 13 tabel + `_prisma_migrations`) + data seed (1 admin, 3 user demo, 13 panduan, 567 fasilitas, data demo). Password hanya berupa hash bcrypt `$2b$`; tidak ada secret, URL database, atau refresh token. `npm run db:dump` menjalankan `pg_dump` tanpa shell (`PG_DUMP_PATH` opsional), membuang parameter URL khusus Prisma, serta menghapus `SET transaction_timeout` dan `\restrict` agar kompatibel dengan psql/PostgreSQL versi lama. Restore diuji dengan `psql -v ON_ERROR_STOP=1` ke DB kosong (juga restore ulang di atasnya) tanpa error. |
| **Like & Komentar Laporan (R-3.1)** | ✅ | `POST /api/reports/:id/like` dan `DELETE` idempoten (200; `createMany` + `skipDuplicates` → `ON CONFLICT DO NOTHING`, tidak crash pada unique constraint); respons memuat `liked` dan `likeCount`. `GET /:id/comments` paginasi standar, terlama dulu, `author` whitelist publik + `isMine`; `POST` validasi `content` wajib, di-trim, maks 500 karakter (code point, sama dengan `VARCHAR(500)`) → 422; `DELETE /:id/comments/:commentId` hanya penulis atau ADMIN, selain itu 404 `"Comment not found."`. Laporan tidak ada atau `REJECTED` milik orang lain → 404 untuk semua endpoint, termasuk ADMIN. Komentar pemilik pada laporan anonim tampil tanpa `author` bagi user lain. `likeCount`/`commentCount`/`likedByMe` di feed, `/mine`, dan detail tetap dihitung dari relasi. |
| **Feed publik laporan (T8 / R-1.4)** | ✅ | `GET /api/reports` = feed publik terbaru dulu; filter `category`, empat status publik (tanpa `REJECTED`), `days`, `lat`+`lng`+`radiusKm` (default 5, maks 50), `sort` (`latest`/`distance`). Feed dan detail mengecualikan `REJECTED` milik orang lain; `/mine` tetap memuat laporan sendiri. Filter jarak via `$queryRaw` ter-bind. Item: media pertama, anonimitas author, `isMine`, hitungan relasi, dan jarak 2 desimal. Bentuk `/mine` sama dengan feed. Verifikasi read-only PostgreSQL F1 Task 6b: `EXPLAIN` feed jarak (baris dan `COUNT`), fasilitas, serta select Prisma feed, `/mine`, dan detail semuanya OK. Nilai hasil pada data nyata dan `_count`/`likes` pada laporan yang memiliki relasi belum diverifikasi. |
| **SOS (R-1.3)** | ✅ | `POST /` (idempoten: 201 baru / 200 diperbarui), `GET /active`, `GET /` (paginasi), `PATCH /:id/resolve`. Notifikasi `SOS_ALERT` ke teman `ACCEPTED` + pengguna yang nomornya cocok dengan kontak darurat. Rate limit 5/menit per user. |

## Catatan Roadmap

- **F1 ✅ Audit T8-T10 (F1-1 sampai F1-8):** feed/detail tidak membuka laporan `REJECTED` kepada non-pemilik (termasuk ADMIN), pemilik tetap melihatnya di `/mine`; limiter lokasi 30/menit per user; jarak feed/fasilitas 2 desimal; item laporan memuat `isMine` dan hitungan relasi, dengan `/mine` memakai bentuk feed; koordinat live dihapus dari profil; Postman dan enam dokumen disinkronkan. Identitas pelapor anonim untuk ADMIN diputuskan pada giliran admin (2.3). Pemeriksaan eksplorasi, preservasi, dan loopback memakai mock. Task 6b: `EXPLAIN` feed jarak (baris dan `COUNT`), fasilitas, serta select Prisma feed, `/mine`, dan detail pada PostgreSQL asli semuanya OK. Nilai hasil pada data nyata dan `_count`/`likes` pada laporan berisi relasi belum diverifikasi.

- **R-0.1 ✅ Environment dan hapus fallback secret JWT** — `utils/jwt.js` tidak lagi punya nilai default untuk keempat secret (`JWT_SECRET`, `JWT_REFRESH_SECRET`, `JWT_EMAIL_VERIFICATION_SECRET`, `JWT_PASSWORD_RESET_SECRET`) dan melempar error bila kosong. `config/env.js` (`validateEnv()`) dipanggil di awal `server.js`, sebelum `app.js` dimuat: server berhenti (exit 1) dengan pesan yang hanya menyebut **nama** variabel bila `DATABASE_URL` atau salah satu `JWT_*_SECRET` kosong. Berlaku di **semua environment**. Ditambah `.env.example` (hanya nama variabel). `.gitignore` sudah meng-ignore `.env`, `.env.*` (kecuali `.env.example`), dan isi `uploads/` (kecuali `.gitkeep`).
  - **Temuan keamanan "fallback default secret JWT" (risiko pada audit, `AUDIT_REPORT.md`): ✅ sudah diperbaiki.** Tidak ada lagi secret yang jatuh ke nilai default atau saling meminjam secret lain.
- **R-0.4 ✅ Script `package.json`** — `postinstall: prisma generate`; `start` = `prisma migrate deploy && node src/server.js`; `seed` = `node prisma/seed.js` (tanpa blok `prisma.seed`). Paket `prisma` (CLI) dipindah dari `devDependencies` ke `dependencies` agar `generate` dan `migrate deploy` tetap jalan di hosting yang tidak memasang devDependencies.
- **R-0.5 ✅ Seed** — `prisma/seed.js` + `prisma/seed/guides.json`. Idempoten dan hanya menambah (tidak ada operasi hapus). (1) Akun `ADMIN` dari `ADMIN_EMAIL`/`ADMIN_PASSWORD` (`isVerified=true`); bila email sudah ada hanya dipromosikan, password tidak ditimpa kecuali `SEED_RESET_ADMIN_PASSWORD=true`. (2) 13 panduan Bahasa Indonesia mencakup `SAFETY`, `FIRST_AID`, `DISASTER`, `EMERGENCY`, `LEGAL` (2 item `LEGAL`); dibuat hanya bila kombinasi `title` + `category` belum ada. (3) User demo hanya bila `SEED_DEMO_PASSWORD` terisi (kini 3 user + data demo, lihat R-3.2). Validator panduan kini menerima `LEGAL`. Konten panduan masih perlu diverifikasi manusia sebelum dipakai di produksi.
- **R-0.6 ✅ `role` di respons login dan profil** — `role` (`USER`/`ADMIN`) sudah ada di `POST /api/auth/login` (`data.user`) dan `GET /api/auth/profile`. `toPublicUser()` diubah dari "buang password" menjadi whitelist (`PUBLIC_USER_SELECT`, juga dipakai `getProfile` dan `updateProfile`), sehingga field baru di model `User` tidak bocor tanpa disengaja. Payload JWT dan `auth.middleware.js` tidak diubah.
- **R-0.7 ✅ Resend verifikasi, halaman reset password, flag `AUTO_VERIFY_EMAIL`** —
  - `POST /api/auth/resend-verification` (body `{ email }`): kirim token verifikasi baru hanya bila user ada dan belum terverifikasi; **selalu 200** dengan pesan generik (anti-enumerasi). Limiter ketat baru `emailLimiter` (5 req / 15 menit per IP) di `rate-limit.middleware.js`.
  - `GET /reset-password?token=` (router baru `page.routes.js` → `page.controller.js`, dipasang di root `app.js`): halaman HTML minimal ramah HP yang memanggil `POST /api/auth/reset-password`. Link di `utils/mailer.js` diubah ke path ini.
  - `GET /api/auth/verify-email`: content negotiation (`req.accepts`) — browser dapat halaman HTML, klien API tetap JSON; status code sama.
  - Util baru `utils/html-page.js` (render halaman + escape HTML + header CSP nonce dan `no-store`, karena CSP default helmet memblokir script inline).
  - Flag `AUTO_VERIFY_EMAIL` (default `false`, ditambahkan ke `.env.example`): bila `true` akun baru langsung `isVerified=true` dan email verifikasi tidak dikirim. Hanya untuk dev/demo.
- **R-0.8 ✅ (bagian kode) Persiapan deploy: trust proxy, redaksi log, rate limit dapat diatur, panduan deploy** — **Bagian kode sudah selesai.** **Deploy itu sendiri BELUM dilakukan dan sengaja ditunda sampai mendekati demo** (belum ada URL hidup). Platform final belum dikunci (rencana: Railway), dan `DEPLOYMENT.md` berstatus DRAF yang akan diperbarui saat deploy dilakukan. Catatan: Render dan Railway gratis memblokir SMTP, jadi email di hosting kemungkinan perlu API HTTPS penyedia email (perubahan `utils/mailer.js`, belum dikerjakan). Status deploy diperbarui manual setelah layanan hidup dan checklist di `DEPLOYMENT.md` lolos.
  - `TRUST_PROXY` (angka jumlah hop, mis. `1`; `true`/`false` juga diterima; kosong = perilaku lama) → `app.set("trust proxy", ...)` di `app.js`, parser di `config/env.js`. Dengan angka, `express-rate-limit` 8.x tidak melempar galat validasi `X-Forwarded-For`; `true` hanya memunculkan peringatan `ERR_ERL_PERMISSIVE_TRUST_PROXY` di log.
  - `middleware/request-logger.middleware.js`: token morgan `safe-url` dan `safe-referrer` mengganti nilai parameter `token` menjadi `[REDACTED]` pada format `dev` dan `combined` (produksi). `console.*` lain di `src/` sudah diperiksa: tidak ada yang mencetak URL atau token.
  - Rate limit: keadaan awal hardcoded (`authLimiter` 20, `emailLimiter` 5 per 15 menit, dan `/refresh` ikut `authLimiter`). Kini `AUTH_RATE_LIMIT_MAX` (20), `EMAIL_RATE_LIMIT_MAX` (5), dan limiter terpisah `refreshLimiter` untuk `POST /api/auth/refresh` via `REFRESH_RATE_LIMIT_MAX` (100). Respons 429 tetap lewat `sendError`.
  - `package.json`: `engines.node` = `>=22`.
  - Panduan lengkap: `docs/DEPLOYMENT.md`.

- **R-0.9 ✅ Postman collection + README akar** —
  - `postman/ResQ.postman_collection.json` (Collection v2.1) dan `postman/ResQ.postman_environment.json` (environment **ResQ Local**). Bearer `{{accessToken}}` diatur di level collection; request publik memakai No Auth; request admin (tulis Guide) memakai `{{adminAccessToken}}`. Collection mencakup endpoint yang tersedia; folder Reports dan Sharing Sessions disinkronkan serta folder Location dan Facilities ditambahkan pada F1. Perbandingan route lengkap dilaporkan di Task 8. Script test menyimpan token dan `id` hasil create ke environment, dan tiap request punya test status code + `success`.
  - Environment tidak berisi kredensial: semua nilai kosong kecuali `baseUrl` (`http://localhost:3000`; ganti dengan URL deploy setelah deploy, emulator Android memakai `http://10.0.2.2:3000`).
  - `README.md` di root backend: deskripsi, SDG 3/5/11, tech stack, prasyarat, langkah lokal, script, struktur folder, cara memakai Postman, alur autentikasi, dan catatan akun admin/demo tanpa kata sandi nyata.

- **R-2.1 ✅ Fasilitas + Haversine + seed awal** — file baru: `validations/facility.validation.js`, `services/facility.service.js`, `controllers/facility.controller.js`, `routes/facility.routes.js` (terdaftar di `/api/facilities`), `utils/geo.js`, `prisma/seed/facilities.json`. Diubah: `prisma/seed.js`, `services/report.service.js`. Tanpa perubahan skema/migrasi (memakai tabel `facility` dan index `[latitude, longitude]` dari R-1.1).
  - **`GET /api/facilities`**: `lat`, `lng` wajib; `radiusKm` (default 5, maks 50); `type` (boleh banyak, dipisah koma atau parameter berulang); `limit` (default 30, maks 100). Hasil terurut jarak, tiap item memuat `distanceKm`. Tanpa paginasi `page` (hanya `limit`).
  - **Query:** `prisma.$queryRaw` dengan bounding box di `WHERE` (memakai index `[latitude, longitude]`), Haversine di `SELECT`, filter radius tepat, `ORDER BY` jarak, `LIMIT`. Semua nilai parameter ter-bind (`Prisma.sql`), filter `type` lewat `CAST(... AS "facility_type")` per nilai. Koordinat `Decimal` dikonversi ke `Number`.
  - **`GET /api/facilities/:id`**: detail; tidak ada → **404**.
  - **`utils/geo.js`:** `boundingBox`, `boundingBoxConditions`, `haversineKmSql` dipindah dari `report.service.js` agar dipakai bersama feed laporan dan fasilitas. SQL feed laporan yang dihasilkan diverifikasi identik sebelum/sesudah refactor.
  - **Seed:** `prisma/seed/facilities.json` saat ini memuat **77** fasilitas Jabodetabek (17 `HOSPITAL`, 10 `CLINIC`, 12 `POLICE`, 10 `FIRE_STATION`, 16 `TRAIN_STATION`, 12 `BUS_STOP`). `seed.js` memvalidasi enum dan koordinat; fasilitas yang sudah ada dicocokkan dengan `name` + `type` + `latitude` + `longitude` setelah koordinat Decimal diubah ke Number dan dibulatkan ke 6 desimal. Nama+jenis sama pada lokasi berbeda dianggap fasilitas berbeda. Seed hanya menambah dan tidak menimpa atau menghapus baris.
  - **Batasan data seed lama:** file saat ini masih memuat 77 nama fasilitas yang disusun manual dengan koordinat perkiraan dan alamat parsial. F2 menambahkan alat untuk menghasilkan pengganti dari OSM, tetapi tidak menjalankan fetch dan tidak mengubah file atau database; OSM baru berlaku setelah manusia menjalankan `fetch:facilities` (opsional `--bbox south,west,north,east`) → `check:facilities` → verifikasi peta → reset tabel `facility` → seed.
  - **Pengujian:** validator, bentuk SQL (bounding box, Haversine, parameter ter-bind, filter tipe, `ORDER BY`/`LIMIT`), 404 detail, dan idempotensi seed diuji dengan Prisma tiruan; jalur HTTP 401/422 diuji tanpa database. Pada F1 Task 6b, `EXPLAIN` feed jarak baris/`COUNT` dan fasilitas serta select Prisma feed, `/mine`, dan detail pada PostgreSQL sungguhan semuanya OK. Nilai hasil nyata dan hitungan relasi pada laporan yang berisi like/komentar tidak dibaca. Postman collection disinkronkan pada F1.

- **R-1.2 ✅ Lokasi live + Safe Companion** — file baru: `validations/location.validation.js`, `services/location.service.js`, `controllers/location.controller.js`, `routes/location.routes.js` (terdaftar di `/api/location`). Diubah: `validations/sharing-session.validation.js`, `services/sharing-session.service.js`, `controllers/sharing-session.controller.js`, `routes/sharing-session.routes.js`. Tanpa perubahan skema/migrasi (memakai `User.locationUpdatedAt` dan field `SharingSession` dari R-1.1).
  - **`PUT /api/location`**: body `{ latitude, longitude }`; memperbarui `lastLatitude`, `lastLongitude`, `locationUpdatedAt`. Ditolak **409** bila user tidak punya sesi aktif yang belum kedaluwarsa.
  - **`POST /api/sharing-sessions`**: `viewerIds` (subset teman `ACCEPTED`, default semua; id bukan teman → **422**), `durationMinutes` (default 120, maks 720, mengisi `expiresAt`), `destination { name, latitude, longitude }`. Aturan satu sesi aktif per owner tetap.
  - **`GET /api/sharing-sessions/active`**: baris di mana user adalah viewer memuat `ownerLocation { latitude, longitude, updatedAt }` (`null` bila owner belum mengirim lokasi).
  - **`GET /api/sharing-sessions/:id/location`** (viewer): bukan viewer atau tidak ada → **404**; sesi berhenti/kedaluwarsa → **409**.
  - **`PATCH /api/sharing-sessions/:id/stop`**: body opsional `{ arrived: true }` → notifikasi `SHARE_ARRIVED` ke tiap viewer (best-effort). Saat berhenti, `lastLatitude`, `lastLongitude` (dan `locationUpdatedAt`) owner di-set `null`.
  - **Kedaluwarsa lazy (tanpa cron):** setiap baca sesi/lokasi, baris aktif dengan `expiresAt < now()` dinonaktifkan per grup owner (`isActive=false`, `endedAt` diisi) dan lokasi owner dihapus. Penghapusan lokasi hanya untuk owner yang sudah tidak punya sesi aktif, sehingga tidak menghapus lokasi sesi baru yang dimulai bersamaan.
  - **Respons sesi**: field `destinationName/destinationLatitude/destinationLongitude` disajikan sebagai objek `destination` (koordinat `number`) atau `null`; `expiresAt` ikut dikembalikan.
  - **Serialisasi:** start, stop, dan `PUT /api/location` berjalan dalam transaksi dengan `pg_advisory_xact_lock` per owner, sehingga stop tidak bisa diselingi pembaruan lokasi yang meninggalkan lokasi basi, dan dua start bersamaan tidak membuat dua sesi aktif.
  - **Pengujian:** logika service diuji dengan Prisma tiruan (404/409/422, expiry, serialisasi, notifikasi) dan jalur HTTP 401/422 diuji tanpa database. Task 6b memeriksa SQL laporan/fasilitas dan select Prisma laporan, bukan transaksi lokasi atau sesi; perilaku database untuk lokasi/sesi masih belum diverifikasi. Postman untuk lokasi dan sesi disinkronkan pada F1.

- **R-1.3 ✅ Modul SOS** — file: `validations/sos.validation.js`, `services/sos.service.js`, `controllers/sos.controller.js`, `routes/sos.routes.js` (terdaftar di `/api/sos`), `utils/phone.js`, dan `sosLimiter` di `middleware/rate-limit.middleware.js`. Tanpa perubahan skema/migrasi (memakai tabel `sos_alert` dari R-1.1).
  - **Idempoten:** user dengan SOS `ACTIVE` yang memanggil `POST /api/sos` lagi **memperbarui** SOS itu (200: lokasi, kategori, dan `message` bila dikirim), bukan membuat baru (201). Notifikasi hanya dikirim saat SOS baru dibuat, atau saat `category` berubah pada SOS yang diperbarui; pembaruan lokasi biasa tidak mengirim notifikasi.
  - **Serialisasi anti-duplikat:** cek-lalu-buat dijalankan dalam transaksi dengan `pg_advisory_xact_lock` per user, karena skema tidak punya constraint unik "satu SOS aktif per user". Lihat catatan batasan di bawah.
  - **Notifikasi `SOS_ALERT` (best-effort):** ke teman `ACCEPTED` + pengguna yang `phoneNumber`-nya cocok dengan kontak darurat pengirim **dan** berakun `isVerified = true` dengan role `USER` (nomor dinormalisasi lalu dicocokkan dengan `IN` pada varian `+62…`, `62…`, `0…`). Teman `ACCEPTED` tetap penerima tanpa syarat tambahan. Tanpa duplikat dan tanpa pengirim. Field `Notification`: `userId` = penerima, `senderId` = pengirim, `type = SOS_ALERT`, `title`, `message` (nama, kategori, tautan peta).
  - **Respons** memuat `alert`, `emergencyContacts` (urut `priority`), dan `shareText`.
  - **Rate limit:** `sosLimiter` maks 5 request / menit **per user** (kunci `req.user.id`, dipasang setelah `authenticate`), termasuk pembaruan lokasi lewat `POST`.
  - **Resolve:** hanya pemilik (bukan pemilik atau tidak ada → 404), hanya dari `ACTIVE` (selain itu 409), mengisi `resolvedAt`; pembaruan status bersifat kondisional sehingga dua resolve bersamaan tidak keduanya berhasil.
  - **Batasan yang diketahui (nomor telepon belum diverifikasi OTP):** `User.phoneNumber` hanya divalidasi formatnya saat register dan tidak dibuktikan kepemilikannya (tidak ada OTP). Siapa pun bisa mendaftar dengan nomor orang lain. Mitigasi sebagian: pencocokan lewat nomor kontak darurat hanya menjangkau akun `isVerified = true` (email terverifikasi) dan role `USER`, bukan akun yang belum terverifikasi atau ADMIN. Ini **belum** menjamin pemilik nomor yang sebenarnya; akun terverifikasi email tetap bisa memakai nomor milik orang lain. Penjaminan penuh butuh verifikasi nomor (OTP), di luar lingkup saat ini.
  - **Batasan yang diketahui (anti-duplikat):** kunci advisory hanya melindungi request yang lewat kode ini. Penjaminan di tingkat database (partial unique index `(user_id) WHERE status = 'ACTIVE'`) butuh migrasi skema dan sengaja tidak dibuat di tugas ini.

- **R-1.1 ✅ Migrasi skema tunggal (SosAlert, Facility, ReportLike, ReportComment, field baru, enum baru)** — folder migrasi `prisma/migrations/20261026053638_resq_extend_schema/`, hanya berisi penambahan (tanpa `DROP`). Perubahan:
  - Enum baru: `ReportStatus`, `SosCategory`, `SosStatus`, `FacilityType`. Nilai baru: `GuideCategory.LEGAL`, `IncidentCategory.HARASSMENT`/`PUBLIC_FACILITY`, `NotificationType.SOS_ALERT`/`SHARE_ARRIVED`.
  - `User.locationUpdatedAt`; `SharingSession.expiresAt`, `destinationName`, `destinationLatitude`, `destinationLongitude`; `IncidentReport.status` (default `SUBMITTED`), `statusNote`, `isAnonymous` (default `false`) beserta index `createdAt`, `category`, `status`, `[latitude, longitude]`.
  - **Model baru dan field baru belum dipakai oleh API mana pun.** `SosAlert`, `Facility`, `ReportLike`, `ReportComment` baru disiapkan di database (API menyusul di tugas roadmap 1.3, 2.1, dan 3.1). Endpoint lama tidak berubah perilakunya.

## Endpoint yang tersedia (diverifikasi dari route + controller)

- **Health**: `GET /`.
- **Halaman browser**: `GET /reset-password?token=` (HTML).
- **Auth** `/api/auth`: `POST /register`, `POST /login`, `POST /refresh`, `POST /forgot-password`, `POST /resend-verification`, `POST /reset-password`, `GET /verify-email` (HTML/JSON), `GET /profile`*, `PUT /profile`*, `DELETE /profile`*, `POST /logout`*. (Endpoint publik dilindungi rate limiter).
- **Emergency Contact** `/api/emergency-contacts`* : `POST /`, `GET /` (paginasi), `PUT /:id`, `DELETE /:id`.
- **Incident Report** `/api/reports`* : `POST /`, `GET /` (paginasi), `GET /:id`, `PUT /:id`, `DELETE /:id`.
- **Report Media** `/api/reports/:reportId/media`* : `POST /`, `GET /` (paginasi), `DELETE /:mediaId`.
- **Guide** `/api/guides`: `GET /` (publik, paginasi), `GET /:id` (publik), `POST /` (admin), `PUT /:id` (admin), `DELETE /:id` (admin).
- **Friendship** `/api/friendships`* : `POST /request`, `GET /` (paginasi), `GET /requests` (paginasi), `PATCH /:id/accept`, `PATCH /:id/reject`, `DELETE /:id`.
- **Notification** `/api/notifications`* : `GET /` (paginasi), `GET /unread-count`, `PATCH /read-all`, `PATCH /:id/read`, `DELETE /:id`.
- **Sharing Session** `/api/sharing-sessions`* : `POST /`, `GET /active` (paginasi, +`ownerLocation`), `GET /:id`, `GET /:id/location`, `PATCH /:id/stop`.
- **Lokasi Live** `/api/location`* : `PUT /`.
- **Fasilitas** `/api/facilities`* : `GET /` (terdekat, `limit` maks 100), `GET /:id`.
- **User Utility** `/api/users`* : `GET /search` (paginasi), `GET /:id`, `GET /:id/friends` (paginasi).
- **SOS** `/api/sos`* : `POST /` (201 baru / 200 diperbarui; 5 req/menit per user), `GET /active`, `GET /` (paginasi), `PATCH /:id/resolve`.

(* = butuh `Authorization: Bearer <accessToken>`)

Seluruh router di atas terdaftar di `app.js` (12 feature router + router halaman browser + health check), dan `errorHandler` global terpasang paling akhir.

## Detail Terverifikasi

### Pola arsitektur (konsisten di semua modul)
- Setiap modul: `routes → controller → service → prisma`, plus `validations/`.
- Service melempar `ServiceError` **bersama** (`utils/service-error.js`); diteruskan ke global error handler.
- Controller CRUD dibungkus `asyncHandler`; hanya validasi gagal yang dikembalikan langsung (**422**). Auth controller tetap `try/catch` lokal.
- Validator buatan sendiri (tanpa library) mengembalikan `{ valid, errors, data }`.
- Listing controller menggunakan `parsePagination(req.query)` dan `buildPaginationMeta(...)` dari `utils/pagination.js`, lalu merespons dengan `sendPaginated` dari `utils/response.js`.

### Keamanan & Logging (Turn 2)
- **Helmet**: mengamankan header HTTP standar di root `app.js`.
- **Morgan**: mencatat request HTTP masuk (`dev` format).
- **Rate limiting**: `express-rate-limit` dipasang di `auth.routes.js`: register, login, forgot/reset password memakai `authLimiter` (default 20 request / 15 menit), `resend-verification` memakai `emailLimiter` (default 5), `refresh` memakai `refreshLimiter` (default 100). Batas diatur lewat `AUTH_RATE_LIMIT_MAX`, `EMAIL_RATE_LIMIT_MAX`, `REFRESH_RATE_LIMIT_MAX`. Melebihi kuota menghasilkan status **429** (`sendError`).
- **Morgan**: token `?token=` pada URL dan referrer diganti `[REDACTED]` agar tidak masuk log.

### Paginasi & Metadata Response (Turn 2)
- Format respons paginasi:
  ```json
  {
    "status": "success",
    "data": [...],
    "meta": {
      "page": 1,
      "limit": 10,
      "total": 42,
      "totalPages": 5
    }
  }
  ```
- Nilai default: `page = 1`, `limit = 10`. Batas maksimal `limit` = **50**.

## Rencana Lanjutan

Pengerjaan selanjutnya mengikuti `docs/RESQ_BACKEND_ROADMAP.md` (Fase 0-3 dan ID tugas di sana).

- Istilah **"Phase"** di dokumen ini merujuk pekerjaan lama yang sudah selesai.
- Istilah **"Fase"** di roadmap merujuk pekerjaan baru yang akan dikerjakan.
- Setiap tugas roadmap yang selesai dicatat dengan menyebut ID tugasnya (contoh: "SOS (R-1.3) ✅").
