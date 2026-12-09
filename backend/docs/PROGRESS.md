# ResQ Backend — Status Pengerjaan

> **Terakhir diperbarui:** 2026-12-10 (integrasi email Brevo API untuk Railway; sebelumnya T16 — Swagger/OpenAPI R-3.5)
> **Sumber kebenaran:** HANYA kode — seluruh `src/` (app.js, routes, controllers, services, validations, middleware, utils, config), `prisma/schema.prisma`, dan seluruh migrasi Prisma. Dokumentasi lama TIDAK dijadikan acuan.
> **Metode:** Setiap file di `src/` dibaca baris per baris. Jika dokumen lama bertentangan dengan kode, kode yang menang dan dokumen diperbarui mengikuti kode.
> **Aturan:** Setiap kali menyelesaikan atau mengubah fitur, perbarui tabel di bawah ini. Status yang jujur lebih berguna daripada status yang optimis.

## Ringkasan (kondisi backend saat ini)

Kode menyediakan route dan service untuk Authentication/Profile, Emergency Contact, Incident Report beserta media/like/komentar, Guide, Friendship, Notification, Sharing Session dan lokasi live, User Utility, SOS, hotspots, pencarian serta CRUD admin Facility, Admin SOS/Stats, Admin Report, dan Admin User. Dokumentasi Swagger/OpenAPI juga terpasang. Jumlah router Express di `src/routes/` adalah 18, termasuk router halaman browser.

**S1 ✅ (kode):** relationship kontak darurat, prioritas create otomatis, judul laporan bawaan, kategori laporan STREETLIGHT_OUT/CCTV_BROKEN, dan paparan phoneNumber terbatas pada teman ACCEPTED. Migrasi `20261202220000_s1_userflow_support` hanya dibuat sebagai SQL penambahan; **belum diterapkan**. Penerapan menunggu pemeriksaan dan tindakan manusia.

Infrastruktur lintas-sistem & keamanan:
- **Security Middlewares (Turn 2)**:
  - **Helmet**: proteksi HTTP security headers global di `app.js`.
  - **Morgan**: HTTP request logging (`dev` format).
  - **Rate Limiting**: `express-rate-limit` pada register/login/forgot/reset (default 20 req / 15 mnt), resend-verification (5), refresh (100), `POST /api/sos` (5 / menit per user), dan `PUT /api/location` (default 30 / menit per user; batas dapat diatur lewat env).
- **Standardized Pagination (Turn 2)**:
  - Utility `utils/pagination.js` (`parsePagination`, `buildPaginationMeta`) menormalisasi `page` & `limit` (default: 1 & 10, batas maksimal: 50).
  - Response helper `sendPaginated` di `utils/response.js` mengembalikan struktur `{ status: "success", data: [...], meta: { page, limit, total, totalPages } }`.
  - Terintegrasi pada listing laporan, komentar, panduan, notifikasi, pertemanan, user search/friends, sesi berbagi, kontak darurat, media laporan, dan endpoint admin SOS/reports/users.
- **Global error handler** (`middleware/error.middleware.js`) terpasang paling akhir di `app.js`.
- **Shared ServiceError** (`utils/service-error.js`) menggantikan duplikasi per-service.
- **asyncHandler** (`utils/async-handler.js`) membungkus seluruh controller CRUD (auth controller tetap `try/catch` lokal).
- **Role middleware** (`authorize`, `isAdmin`) dipakai di route tulis Guide dan Facility serta seluruh router admin SOS/Stats, Report, dan User.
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
| Phase 2 — Item 3 / T16 | Swagger/OpenAPI | ✅ (implementasi; runtime perlu diverifikasi setelah dependency tersedia) |
| Turn 2 (T2) — 0.2 | Core Security & Logging (Helmet, Morgan, Rate Limit) | ✅ |
| Turn 2 (T2) — 0.3 | Standardized Pagination & Metadata Response | ✅ |
| Turn 4 (T4) — 0.7 | `resend-verification`, halaman reset password, verify-email HTML, flag `AUTO_VERIFY_EMAIL` | ✅ |
| Turn 5 (T5) — 0.8 | Persiapan deploy (bagian kode + panduan): `trust proxy`, redaksi token di log, rate limit dapat diatur, `DEPLOYMENT.md` | ✅ (kode) / perlu diverifikasi (status deploy) |
| Turn 6 (T6) — 0.9 | Postman collection + environment (`postman/`) dan README akar (`README.md`) | ✅ |
| Turn 7 (T7) — 1.3 | Modul SOS (`/api/sos`) + util normalisasi nomor telepon (`utils/phone.js`) | ✅ |
| Turn 9 (T9) — 1.2 | Lokasi live + Safe Companion (`PUT /api/location`, `GET /sharing-sessions/:id/location`, `ownerLocation`, expiry lazy, `arrived`) | ✅ |
| Turn 10 (T10) — 2.1 | Fasilitas: `GET /api/facilities` (Haversine, `$queryRaw`) + `GET /api/facilities/:id` + seed awal 77 fasilitas Jabodetabek | ✅ |
| R-2.2 — Hotspots | `GET /api/reports/hotspots`; agregat anonim per grid, filter radius dan hari, hanya laporan bukan `REJECTED` | ✅ (route, controller, service, validasi ada) |
| R-2.3a — Admin SOS dan statistik (T11) | `/api/admin/sos` (list/detail/resolve) dan `/api/admin/stats`; route memakai `authenticate` lalu `isAdmin` | ✅ (kode ada) |
| R-2.3b — Admin laporan, user, dan fasilitas (T12) | `/api/admin/reports` (moderasi dan hapus), `/api/admin/users` (read-only), POST/PUT/DELETE `/api/facilities` untuk admin | ✅ (kode ada) |
| F1 — Audit T8-T10 | Perbaikan `REJECTED`, limiter lokasi, jarak 2 desimal, bentuk/hitungan laporan, privasi profil, Postman, dan dokumentasi | ✅ (termasuk verifikasi PostgreSQL read-only Task 6b) |
| F2 — Sumber data fasilitas OSM | Skrip fetch per jenis dengan retry dan `--bbox`; batas `POLICE` 80 / `HOSPITAL` 80 / `CLINIC` 100 / `FIRE_STATION` 50 / `BUS_STOP` 200 / `TRAIN_STATION` 80; `CLINIC`: `amenity=clinic`, `healthcare=clinic/centre`; checker target 8 per jenis/80 total; seed additive-only mencocokkan nama+jenis+koordinat bulat 6 desimal; atribusi dan panduan OSM | ✅ (kode & skrip; dataset belum diganti) |
| T13 — Tes otomatis minimal (auth, reports, SOS) | Runner bawaan Node (`node:test`); tes auth, reports, SOS dan OpenAPI tersedia di `test/` | 🟡 (di giliran sinkronisasi, `npm test` gagal memuat `swagger-ui-express` yang belum terpasang di `node_modules`; 19 tes lain lulus) |
| T14 — 3.1 Like dan komentar laporan | Route/service/validasi like dan komentar; like idempoten, komentar maks 500 karakter, penghapusan oleh penulis atau ADMIN; tes service memakai mock Prisma | ✅ (kode dan berkas tes ada; operasi database tidak diverifikasi di sini) |
| T15 — 3.2 Seed data demo | `prisma/seed/demo.json` dan `seedDemoData()` di `prisma/seed.js`, aktif bila `SEED_DEMO_PASSWORD` terisi; data ditambahkan secara idempoten | ✅ (kode dan fixture ada; seed tidak dijalankan pada giliran ini) |
| T15 — 3.3 Database export | `database/resq_dump.sql` dan `npm run db:dump` (`scripts/db-dump.js`); langkah restore ada di README dan PROJECT_OVERVIEW | ✅ (skrip dan dump ada; restore tidak diverifikasi pada giliran ini) |
| T16 — R-3.5 Swagger/OpenAPI | `GET /api-docs` dan `/api-docs.json`; spec di `src/docs/openapi.js`, terdaftar di `app.js`, dependency `swagger-ui-express` terdaftar di `package.json` | ✅ (kode ada; uji runtime perlu diulang setelah dependency tersedia) |

## Status Per Fitur

| Fitur | Status | Catatan (berdasarkan kode) |
| --- | --- | --- |
| **Authentication** | ✅ | register, login (email/username), refresh, logout, verify-email (HTML untuk browser, JSON untuk API), resend-verification, forgot/reset-password (+ halaman browser `GET /reset-password`). Diproteksi rate limiter (default maks 20 req/15 min; resend-verification 5 req/15 min; refresh 100 req/15 min; semuanya dapat diatur lewat env). Controller auth masih `try/catch` lokal. |
| **User Profile** | ✅ | Bagian modul auth: `GET/PUT/DELETE /api/auth/profile`. Update terbatas `fullName`, `phoneNumber`, `profilePicture`. DELETE menolak ADMIN (403). |
| **Emergency Contact** | ✅ | CRUD penuh. Maks 5/user, `priority` unik 1-5 dan otomatis memilih nilai terkecil yang bebas saat create bila tidak dikirim, `relationship` opsional maks 50, `phoneNumber` unik per user. Operasi create/update memakai advisory lock per user di transaksi. Listing mendukung paginasi & meta. |
| **Incident Report** | ✅ | Feed publik, `/mine`, detail, CRUD owner-only; title create opsional dengan label lokal bawaan; enum IncidentCategory memuat STREETLIGHT_OUT dan CCTV_BROKEN; `REJECTED` terbatas pada pemilik; anonimitas author; hitungan like/komentar; hotspot agregat anonim; like/unlike idempoten dan komentar (maks 500 karakter). Admin dapat melihat identitas author pada moderasi; route admin terpisah. |
| **Report Media** | ✅ | Upload (Multer→Cloudinary), list, delete. Hapus asset best-effort lalu hapus baris DB. Listing mendukung paginasi & meta. |
| **Guide** | ✅ | `GET /` & `GET /:id` publik; `POST`/`PUT`/`DELETE` admin (`authenticate` + `isAdmin`). Kategori enum `GuideCategory`. Listing mendukung paginasi & meta. |
| **Friendship** | ✅ | request, list friends, list incoming requests, accept, reject, remove. Cek dua arah; revive `REJECTED`→`PENDING`. Listing mendukung paginasi & meta. |
| **Notification** | ✅ | list, unread-count, read, read-all, delete. Dibuat via event bisnis (bukan endpoint create langsung). Listing mendukung paginasi & meta. |
| **Sharing Session** | ✅ | start (`viewerIds` subset teman ACCEPTED / default semua, `durationMinutes` default 120 maks 720 → `expiresAt`, `destination`), list active (+`ownerLocation` untuk baris viewer), detail, `GET /:id/location` (viewer), stop (`arrived` → `SHARE_ARRIVED`, lokasi owner dihapus). Satu sesi aktif per owner (kunci advisory per owner). Kedaluwarsa lazy tanpa cron. Listing aktif mendukung paginasi & meta. |
| **Lokasi Live (R-1.2)** | ✅ | `PUT /api/location` memperbarui `lastLatitude/lastLongitude/locationUpdatedAt`; **409** tanpa sesi berbagi aktif; limiter 30 request per menit per user (env `LOCATION_RATE_LIMIT_MAX`, counter per proses). |
| **Facility (R-2.1, R-2.3b)** | ✅ | GET terdekat/detail untuk user; POST/PUT/DELETE hanya admin. GET memakai `lat`+`lng`, radius default 5/maks 50 km, filter jenis, limit default 30/maks 100; jarak Haversine 2 desimal. Seed OSM belum diganti otomatis; jalankan alur F2 oleh manusia untuk memperbarui data. |
| **Hotspots (R-2.2)** | ✅ | `GET /api/reports/hotspots` memerlukan auth; agregat anonim dari laporan bukan `REJECTED`, filter `lat/lng/radiusKm/days`, maksimum 200 sel. |
| **Admin SOS & Stats (R-2.3a / T11)** | ✅ | `/api/admin/sos` list/detail/resolve dan `/api/admin/stats`; semua memakai auth + `isAdmin`. |
| **Admin Reports & Users (R-2.3b / T12)** | ✅ | `/api/admin/reports` list/detail/status/delete dan `/api/admin/users` read-only; role admin wajib. Moderasi menampilkan author walau laporan anonim. |
| **Report Like & Comment (R-3.1 / T14)** | ✅ | Like/unlike idempoten; komentar list/create/delete, batas 500 karakter dan hapus oleh penulis atau admin. |
| **User Utility** | ✅ | search (by username/fullName), detail (+`friendshipStatus`), list friends. Hanya field publik. Search & friends list mendukung paginasi & meta. |
| **Notification Integration** | ✅ | friendship (FRIEND_REQUEST, FRIEND_ACCEPTED) & sharing session (SHARE_SESSION, SHARE_ARRIVED) membuat notifikasi best-effort via `notification.service`. |
| **Security & Logging** | ✅ | Helmet secure headers, Morgan HTTP request logging (nilai `?token=` diganti `[REDACTED]`), express-rate-limit pada auth (batas dapat diatur via env), SOS (5/menit per user), dan lokasi (30/menit per user; `LOCATION_RATE_LIMIT_MAX`), `trust proxy` via env `TRUST_PROXY`. |
| **Standardized Pagination** | ✅ | Helper `utils/pagination.js` (`parsePagination`, `buildPaginationMeta`) + `sendPaginated` di `utils/response.js`. Capped limit 50. |
| **Global Error Handler** | ✅ | `middleware/error.middleware.js` terdaftar terakhir di `app.js`; map `ServiceError` + 500 generik tanpa bocor stack. |
| **Shared ServiceError** | ✅ | `utils/service-error.js`; tiap service import & re-export. Tidak ada lagi duplikasi kelas. |
| **asyncHandler** | ✅ | `utils/async-handler.js`; dipakai semua controller CRUD. Auth controller pengecualian (try/catch lokal). |
| **Admin / Role Middleware** | ✅ | `isAdmin` melindungi Guide write, Facility write, `/api/admin/sos`, `/api/admin/stats`, `/api/admin/reports`, dan `/api/admin/users`; seluruh router admin memakai auth lalu role check. |
| **Upload Middleware** | ✅ | multer memory storage, limit 20MB, filter `image/*` & `video/*`. |
| **Auth Middleware** | ✅ | verifikasi Bearer, isi `req.user = { id, role }`, gagal → 401. |
| **Cloudinary** | ✅ | `uploadBuffer`, `deleteAsset`, `publicIdFromUrl`. |
| **JWT** | ✅ | 4 tipe token: access, refresh, email-verification, password-reset. |
| **Mail** | ✅ | Nodemailer (lazy), email verifikasi & reset. Link reset mengarah ke `APP_URL/reset-password?token=`. |
| **Prisma** | ✅ | Singleton client + verifikasi `SELECT 1` saat start. Skema + migrasi `init`. |
| **API Reference (markdown)** | ✅ | `docs/API_REFERENCE.md` mendokumentasikan route API, halaman browser, hotspot, interaksi laporan, fasilitas/admin, admin SOS/stats/report/user, dan Swagger/OpenAPI. |
| **Swagger / OpenAPI (R-3.5)** | ✅ (kode) | `swagger-ui-express` di `app.js`: `GET /api-docs` (UI interaktif, tombol **Authorize** untuk Bearer JWT, *Try it out* memakai server relatif `/`) dan `GET /api-docs.json`. Spesifikasi ditulis manual di `src/docs/openapi.js`. Helmet memakai CSP longgar **hanya** untuk path `/api-docs*` (`style-src 'unsafe-inline'`, `img-src data:`, tanpa `upgrade-insecure-requests`); route lain tetap memakai CSP default helmet, dan `/reset-password` tetap memakai CSP nonce miliknya. `test/openapi.test.js` gagal bila ada route di `app.js` yang tidak tercantum di spesifikasi (atau sebaliknya). |
| **Testing** | 🟡 | Ada 23 deklarasi tes Node.js di `test/`. Pada verifikasi sinkronisasi, 19 lulus dan file OpenAPI gagal dimuat karena `swagger-ui-express` tidak tersedia di `node_modules`; jalankan ulang setelah dependensi terpasang. |
| **Documentation** | ✅ | Folder `docs/` diaudit ulang & disinkronkan dengan kode pada tanggal di atas. |
| **R-1.1 Migrasi skema** | ✅ | Migrasi menambahkan `SosAlert`, `Facility`, `ReportLike`, `ReportComment`, field baru di `User`, `SharingSession`, `IncidentReport`, serta enum/index. Saat migrasi dibuat, model-model ini belum memiliki API; sekarang SOS, Facility, like, dan komentar digunakan route/service yang tercatat pada tugas lanjutannya. |
| **Seed Data Demo (R-3.2)** | ✅ (kode) | `seedDemoData()` membaca `prisma/seed/demo.json`, memvalidasi data dan menambahnya secara idempoten bila `SEED_DEMO_PASSWORD` terisi. Seed tidak memakai operasi hapus. Perilaku aktual pada database tidak diverifikasi di giliran sinkronisasi ini. |
| **Database Export (R-3.3)** | ✅ (skrip dan artefak) | `database/resq_dump.sql` tersedia; `npm run db:dump` menjalankan `pg_dump` tanpa shell, menerima `PG_DUMP_PATH`, dan membersihkan parameter URL Prisma serta baris khusus versi PostgreSQL/psql. Proses restore tidak dijalankan di giliran sinkronisasi ini. |
| **Like & Komentar Laporan (R-3.1)** | ✅ | `POST /api/reports/:id/like` dan `DELETE` idempoten (200; `createMany` + `skipDuplicates` → `ON CONFLICT DO NOTHING`, tidak crash pada unique constraint); respons memuat `liked` dan `likeCount`. `GET /:id/comments` paginasi standar, terlama dulu, `author` whitelist publik + `isMine`; `POST` validasi `content` wajib, di-trim, maks 500 karakter (code point, sama dengan `VARCHAR(500)`) → 422; `DELETE /:id/comments/:commentId` hanya penulis atau ADMIN, selain itu 404 `"Comment not found."`. Laporan tidak ada atau `REJECTED` milik orang lain → 404 untuk semua endpoint, termasuk ADMIN. Komentar pemilik pada laporan anonim tampil tanpa `author` bagi user lain. `likeCount`/`commentCount`/`likedByMe` di feed, `/mine`, dan detail tetap dihitung dari relasi. |
| **Feed publik laporan (T8 / R-1.4)** | ✅ | `GET /api/reports` = feed publik terbaru dulu; filter `category`, empat status publik (tanpa `REJECTED`), `days`, `lat`+`lng`+`radiusKm` (default 5, maks 50), `sort` (`latest`/`distance`). Feed dan detail mengecualikan `REJECTED` milik orang lain; `/mine` tetap memuat laporan sendiri. Filter jarak via `$queryRaw` ter-bind. Item: media pertama, anonimitas author, `isMine`, hitungan relasi, dan jarak 2 desimal. Bentuk `/mine` sama dengan feed. Verifikasi read-only PostgreSQL F1 Task 6b: `EXPLAIN` feed jarak (baris dan `COUNT`), fasilitas, serta select Prisma feed, `/mine`, dan detail semuanya OK. Nilai hasil pada data nyata dan `_count`/`likes` pada laporan yang memiliki relasi belum diverifikasi. |
| **SOS (R-1.3)** | ✅ | `POST /` (idempoten: 201 baru / 200 diperbarui), `GET /active`, `GET /` (paginasi), `PATCH /:id/resolve`. Notifikasi `SOS_ALERT` ke teman `ACCEPTED` + pengguna yang nomornya cocok dengan kontak darurat. Rate limit 5/menit per user. |

## Catatan Roadmap

- **Email Railway (Brevo API via HTTPS) ✅** — `utils/mailer.js` memakai Brevo transactional email API bila `BREVO_API_KEY` tersedia; fallback Nodemailer/SMTP tetap dipakai untuk lokal. Endpoint auth, format respons, tautan verifikasi/reset, dan frontend tidak berubah. Railway Variables membutuhkan API key Brevo dan sender terverifikasi; jangan gunakan SMTP key. `DEPLOYMENT.md`, `.env.example`, README, dan ringkasan environment disinkronkan. Integrasi API belum diuji dengan kredensial Brevo pengguna.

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
- **R-0.8 (bagian kode) Persiapan deploy** — kode `trust proxy`, redaksi token log, rate limit terkonfigurasi, dan panduan deploy ada di repo. Status layanan/URL deploy serta dukungan SMTP di platform target tidak dapat dipastikan dari kode dan perlu dicek manusia; `DEPLOYMENT.md` berisi langkah verifikasi dan catatan kebijakan platform yang dapat berubah.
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
  - Pada saat migrasi dibuat, model baru disiapkan untuk tugas API berikutnya. Kondisi kode saat ini: `SosAlert` dipakai modul SOS/admin SOS/stats; `Facility` dipakai fasilitas user/admin; `ReportLike` dan `ReportComment` dipakai route interaksi laporan.

## Endpoint yang tersedia (diverifikasi dari `app.js` dan `src/routes/`)

Jumlah inventaris: **77 kombinasi method + path**, terdiri dari 74 route pada 18 berkas router dan 3 route eksplisit app (`GET /`, `GET /api-docs.json`, serta UI Swagger di `/api-docs/*`). Tabel lengkap route, middleware, dan controller untuk giliran sinkronisasi disimpan sementara di `/tmp/resq-t13-route-inventory.md`.

- **Health & API docs (publik)**: `GET /`, `GET /api-docs`, `GET /api-docs.json`; halaman reset `GET /reset-password`.
- **Auth** `/api/auth`: register, login, refresh, forgot/reset password, resend/verify email, profile GET/PUT/DELETE, logout.
- **Emergency contacts** `/api/emergency-contacts`: GET/POST, PUT/DELETE `/:id` (auth).
- **Reports** `/api/reports`: GET feed, POST create, GET `/mine`, GET/PUT/DELETE `/:id`, POST/DELETE `/:id/like`, GET/POST `/:id/comments`, DELETE `/:id/comments/:commentId`, GET `/hotspots` (semua auth).
- **Report media** `/api/reports/:reportId/media`: GET/POST, DELETE `/:mediaId` (auth; upload menerima file `file`).
- **Guides** `/api/guides`: GET list/detail publik; POST/PUT/DELETE admin.
- **Friendships** `/api/friendships`: POST `/request`, GET list/`requests`, PATCH accept/reject, DELETE `/:id` (auth).
- **Notifications** `/api/notifications`: GET list/`unread-count`, PATCH `read-all`/`:id/read`, DELETE `/:id` (auth).
- **Sharing sessions** `/api/sharing-sessions`: POST, GET `/active`/`:id`/`:id/location`, PATCH `/:id/stop` (auth).
- **Location** `/api/location`: PUT (auth + limiter).
- **Facilities** `/api/facilities`: GET list/detail (auth); POST/PUT/DELETE (auth + admin).
- **User utility** `/api/users`: GET `/search`, `/:id`, `/:id/friends` (auth).
- **SOS** `/api/sos`: POST (auth + limiter), GET list/`active`, PATCH `/:id/resolve` (auth).
- **Admin SOS** `/api/admin/sos`: GET list/detail, PATCH `/:id/resolve`; **Admin Stats** `/api/admin/stats`: GET; **Admin Reports** `/api/admin/reports`: GET list/detail, PATCH status, DELETE; **Admin Users** `/api/admin/users`: GET list. Semua endpoint admin memakai `authenticate` lalu `isAdmin`.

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

## Yang Belum / Perlu Diverifikasi

- `npm test` belum hijau di lingkungan sinkronisasi ini: 19 tes lulus, lalu `test/openapi.test.js` gagal dimuat karena dependency `swagger-ui-express` tidak tersedia di `node_modules`. Package tercantum di `package.json`; pasang dependency dari lockfile dan ulangi suite sebelum menyatakan gate T13 lulus.
- T17 / roadmap 3.6: uji alur penuh dari perangkat nyata dan server yang dipakai demo belum diverifikasi pada giliran dokumentasi ini.
- Status deploy dan perilaku integrasi nyata (email, Cloudinary, database setelah restore) perlu dicek manusia di lingkungan target.
- `prisma/seed/facilities.json` masih dataset lama; data OSM berlaku setelah manusia mengikuti prosedur F2 di `docs/DATA_SOURCES.md`.

## Rencana Lanjutan

1. Jalankan ulang `npm test` setelah dependency tersedia dan tindak lanjuti kegagalannya bila ada.
2. Selesaikan T17 / roadmap 3.6: uji alur daftar → verifikasi → SOS → berbagi lokasi → laporan → moderasi admin pada perangkat dan server demo.
3. Perbarui status deploy dan data fasilitas setelah diverifikasi oleh manusia.

Istilah **"Phase"** merujuk pekerjaan lama; **"Fase"** merujuk roadmap. Status tugas hanya dinaikkan setelah bukti implementasi atau verifikasi yang sesuai tersedia.
