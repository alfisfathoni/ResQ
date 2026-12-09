# ResQ Backend — Project Overview

## Apa Ini?

**ResQ Backend** adalah REST API untuk aplikasi mobile **ResQ**, sebuah aplikasi keselamatan/darurat (emergency & safety). API menangani autentikasi pengguna, kontak darurat, laporan insiden beserta media/like/komentar, hotspots anonim, panduan keselamatan, notifikasi, pertemanan, SOS, pencarian fasilitas dan CRUD fasilitas admin, sesi berbagi lokasi live, serta dashboard dan moderasi admin.

## Tujuan Fungsional

- Pengguna dapat mendaftar, verifikasi email, login, dan mengelola profil.
- Pengguna dapat menyimpan daftar **kontak darurat** berprioritas.
- Pengguna dapat membuat **laporan insiden** (kriminal, kecelakaan, kebakaran, medis, bencana, dll.) lengkap dengan lokasi (lat/long) dan media.
- Pengguna dapat membaca **panduan keselamatan** (dikelola admin), menerima **notifikasi**, mengelola **pertemanan**, serta memulai **sesi berbagi lokasi** ke teman yang sudah diterima.
- Terdapat **utilitas user** (cari user, lihat profil publik + status pertemanan, lihat daftar teman user) dan endpoint admin untuk SOS, statistik, moderasi laporan, serta daftar user.
- API dilengkapi dokumentasi Swagger/OpenAPI di `/api-docs` dan kumpulan tes otomatis berbasis `node:test` di `test/`.

## Tech Stack

| Komponen | Teknologi |
| --- | --- |
| Runtime | Node.js (CommonJS) |
| Framework | Express 5 |
| ORM | Prisma 6 |
| Database | PostgreSQL (Neon, serverless) |
| Auth | JWT (access + refresh), bcrypt untuk hashing |
| Upload media | Multer + Cloudinary |
| Email | Brevo transactional API (HTTPS) atau Nodemailer (SMTP fallback) |
| HTTP/security | cors, helmet, express-rate-limit, morgan |
| API docs | OpenAPI 3.0 + swagger-ui-express (`/api-docs`) |
| Test runner | `node:test` bawaan Node.js (`npm test`) |
| Dev tooling | nodemon |

## Arsitektur (Layered)

Alur request mengikuti pola berlapis yang jelas:

```
Route  ->  Middleware  ->  Controller  ->  Service  ->  Prisma  ->  Database
                               |
                          Validation
```

- **Routes** (`src/routes/`): mendefinisikan endpoint + memasang middleware.
- **Middleware** (`src/middleware/`): autentikasi, otorisasi role, upload file.
- **Controllers** (`src/controllers/`): menangani `req`/`res`, memanggil service, memformat respons. Tidak ada logika bisnis di sini.
- **Services** (`src/services/`): berisi logika bisnis murni dan akses database via Prisma. **Tidak pernah menyentuh `req`/`res`.**
- **Validations** (`src/validations/`): sanitasi dan validasi input.
- **Utils** (`src/utils/`): helper pendukung:
  - `response.js` — `sendSuccess`/`sendError`, envelope respons konsisten.
  - `hash.js` — bcrypt (salt rounds dari env, default 10).
  - `jwt.js` — sign/verify 4 jenis token: access, refresh, email-verification, password-reset. Keempat secret wajib ada di env (tanpa fallback).
  - `mailer.js` — Nodemailer (transport lazy) + template email verifikasi & reset.
  - `cloudinary.js` — upload buffer, delete asset, derive `public_id` dari URL.
  - `phone.js` — `normalizePhone()` (`08…`/`628…`/`+628…` → `+628…`) dan `phoneVariants()`; dipakai SOS untuk mencocokkan kontak darurat dengan pengguna terdaftar.
  - `service-error.js` — kelas **`ServiceError` bersama** dipakai seluruh service.
  - `async-handler.js` — **`asyncHandler`** pembungkus handler async agar error diteruskan ke global error handler.
- **Config** (`src/config/`):
  - `prisma.js` — satu instance PrismaClient dipakai bersama (hemat koneksi untuk serverless Neon).
  - `db.js` — `verifyDatabaseConnection()` jalankan `SELECT 1` saat start; gagal tidak memblokir server.

### Middleware
- `request-logger.middleware.js` — logging `morgan` dengan token kustom `safe-url` dan `safe-referrer` yang mengganti nilai parameter `token` menjadi `[REDACTED]` (format `dev` dan produksi).
- `rate-limit.middleware.js` — `authLimiter`, `emailLimiter`, `refreshLimiter` (batasnya dapat diatur lewat env, lihat "Variabel Lingkungan"), `sosLimiter` (5 request / menit per user untuk `POST /api/sos`, tidak dapat diatur lewat env), dan `locationLimiter` (30 request / menit per user untuk `PUT /api/location`, diatur lewat `LOCATION_RATE_LIMIT_MAX`).
- `auth.middleware.js` — verifikasi `Authorization: Bearer <token>`, isi `req.user = { id, role }`; gagal → 401.
- `upload.middleware.js` — multer memory storage, limit 20MB, hanya `image/*` & `video/*`.
- `role.middleware.js` — `authorize(...roles)` **sudah diimplementasikan** (cek `req.user.role`; tanpa identitas → 401, role tak diizinkan → 403) + guard `isAdmin` untuk route admin.
- `error.middleware.js` — **global error handler** (`errorHandler`), middleware error terakhir di `app.js`.

### Penanganan error (kondisi saat ini)
- **Ada global error handler** di `app.js` (`error.middleware.js`), terdaftar paling akhir. Ia memetakan `ServiceError` ke respons standar dan mengubah error tak terduga menjadi **500** generik tanpa membocorkan stack trace.
- **`ServiceError` sudah di-share** di `utils/service-error.js`; setiap service mengimpor & meng-ekspor ulang dari sana.
- **Ada `asyncHandler`** (`utils/async-handler.js`); seluruh controller CRUD dibungkus dengannya sehingga error diteruskan ke error handler global. Pengecualian: controller **auth** masih memakai `try/catch` lokal (respons tetap sama).
- Swagger UI tersedia di `/api-docs`; spesifikasi mentah di `/api-docs.json`, dengan definisi pada `src/docs/openapi.js`.

## Struktur Folder

```
backend/
├── database/
│   └── resq_dump.sql         # Dump PostgreSQL (struktur + data seed demo), siap restore ke DB kosong
├── docs/                     # Dokumentasi proyek (folder ini)
├── postman/                  # Collection seluruh route dan environment local
├── prisma/
│   ├── schema.prisma         # Skema database (source of truth untuk model)
│   ├── seed.js               # Seed idempoten: admin, panduan, fasilitas, user + data demo (`npm run seed`)
│   ├── seed/guides.json      # Konten panduan untuk seed
│   ├── seed/facilities.json  # Fasilitas Jabodetabek untuk seed
│   ├── seed/demo.json        # Data demo: kontak, pertemanan, laporan, like, komentar, SOS
│   └── migrations/           # Migrasi database
├── scripts/                  # Skrip fasilitas OSM + db-dump.js (`npm run db:dump`)
├── src/
│   ├── app.js                # Setup Express app + registrasi route
│   ├── server.js             # Entry point: start server + koneksi DB
│   ├── config/               # prisma.js, db.js, env.js (validasi env saat start)
│   ├── controllers/          # controller per modul, termasuk hotspots dan endpoint admin
│   ├── middleware/           # auth, role, upload, error
│   ├── routes/               # definisi endpoint (18 router, termasuk page)
│   ├── services/             # logika bisnis
│   ├── utils/                # jwt, hash, mailer, cloudinary, response, service-error, async-handler
│   ├── validations/          # validasi input per fitur
│   └── docs/openapi.js       # spesifikasi OpenAPI 3.0
├── test/                     # tes otomatis auth, reports, SOS, interaksi, dan OpenAPI
├── test-support/             # helper mock untuk tes
├── uploads/                  # tidak dipakai kode (hanya .gitkeep); upload memakai Multer memoryStorage, tanpa disk
├── .env.example              # daftar nama variabel lingkungan (tanpa nilai rahasia)
├── .env                      # variabel lingkungan (JANGAN di-commit)
└── package.json
```

## Entitas Database (dari `schema.prisma`)

| Model | Keterangan | Status implementasi |
| --- | --- | --- |
| `User` | Akun pengguna (role USER/ADMIN, verifikasi email, lokasi terakhir) | Dipakai penuh |
| `RefreshToken` | Penyimpanan refresh token untuk revoke/logout | Dipakai penuh |
| `EmergencyContact` | Kontak darurat milik user, relationship opsional, prioritas unik 1-5 (otomatis memilih nilai bebas terkecil bila tidak dikirim) | Dipakai penuh |
| `IncidentReport` | Laporan insiden berkategori dan berlokasi; title boleh kosong/tidak dikirim dan dibuat dari label kategori | Dipakai penuh |
| `ReportMedia` | Media (IMAGE/VIDEO) milik laporan | Dipakai penuh |
| `Guide` | Panduan keselamatan berkategori | Dipakai penuh (baca publik, tulis admin) |
| `Notification` | Notifikasi ke pengguna | Dipakai penuh (dibuat via event bisnis) |
| `Friendship` | Relasi pertemanan (PENDING/ACCEPTED/REJECTED) | Dipakai penuh |
| `SharingSession` | Sesi berbagi lokasi owner -> viewer, termasuk masa berlaku dan tujuan perjalanan | Dipakai penuh (API sesi live) |
| `SosAlert` | Peringatan SOS (kategori, status, lokasi) milik user | Dipakai penuh (`/api/sos`; satu SOS `ACTIVE` per user ditegakkan di service) |
| `Facility` | Fasilitas publik (polisi, rumah sakit, halte, dll.) dengan koordinat | Dipakai penuh (GET untuk user; CRUD untuk admin) |
| `ReportLike` | Like pada laporan insiden (unik per laporan + user) | Dipakai penuh (`POST/DELETE /api/reports/:id/like`, idempoten) |
| `ReportComment` | Komentar pada laporan insiden | Dipakai penuh (`/api/reports/:id/comments`) |

## Variabel Lingkungan (`.env`)

Kunci yang dibutuhkan (nilai rahasia tidak ditulis di sini). Daftar lengkap dengan komentar ada di `.env.example`; salin menjadi `.env` lalu isi.

- **Server**: `PORT`, `NODE_ENV`, `APP_URL`, `TRUST_PROXY` (opsional; isi angka jumlah proxy, mis. `1`, saat di balik proxy hosting agar rate limit membaca IP klien yang benar; kosong = tidak dipercaya)
- **Rate limit**: `AUTH_RATE_LIMIT_MAX` (20), `EMAIL_RATE_LIMIT_MAX` (5), `REFRESH_RATE_LIMIT_MAX` (100) mengatur maks request per IP per 15 menit; `LOCATION_RATE_LIMIT_MAX` (default 30) mengatur `PUT /api/location` per user per menit.
- **Demo**: `AUTO_VERIFY_EMAIL` (default `false`; jangan aktif di luar demo)
- **Database**: `DATABASE_URL` (**wajib**; Neon PostgreSQL, wajib `sslmode=require`)
- **JWT**: `JWT_SECRET`, `JWT_REFRESH_SECRET`, `JWT_EMAIL_VERIFICATION_SECRET`, `JWT_PASSWORD_RESET_SECRET` (**keempatnya wajib**, tanpa fallback), serta masa berlaku opsional `JWT_EXPIRES_IN`, `JWT_REFRESH_EXPIRES_IN`, `JWT_EMAIL_VERIFICATION_EXPIRES_IN`, `JWT_PASSWORD_RESET_EXPIRES_IN`
- **Hashing**: `BCRYPT_SALT_ROUNDS`
- **Cloudinary**: `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET`, `CLOUDINARY_REPORT_FOLDER` (opsional)
- **Email via Brevo API**: `BREVO_API_KEY`, `BREVO_SENDER_EMAIL`, `BREVO_SENDER_NAME`; bila API key kosong, backend memakai fallback SMTP (`SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_PASS`, `SMTP_FROM`)
- **Seed (`ADMIN_*` dan `SEED_*`, hanya dibaca oleh `npm run seed`)**:
  - `ADMIN_EMAIL`, `ADMIN_PASSWORD` — **wajib** untuk seed.
  - `ADMIN_USERNAME` (default `admin`), `ADMIN_FULL_NAME` (default `ResQ Admin`), `ADMIN_PHONE` (opsional, harus unik dan sesuai `^\+?\d{7,15}$`) — opsional.
  - `SEED_RESET_ADMIN_PASSWORD` — isi `true` hanya bila ingin menimpa password admin yang sudah ada (default: tidak menimpa).
  - `SEED_DEMO_PASSWORD` — bila diisi, seed membuat 3 user demo (`demo.user1@example.com` sampai `demo.user3@example.com`) beserta data demo; kosong = user dan data demo dilewati.
- **Export (`npm run db:dump`)**: memakai `DATABASE_URL`; `PG_DUMP_PATH` opsional (path ke `pg_dump` bila tidak ada di PATH). Variabel ini dibaca oleh skrip export dan belum dicantumkan di `.env.example`.

**Validasi saat start:** server (`src/config/env.js`) menolak start di **semua environment** bila `DATABASE_URL` atau salah satu `JWT_*_SECRET` kosong; pesan error hanya menyebut nama variabel.

> Catatan keamanan: `.env` berisi kredensial asli (DB, JWT secret, Cloudinary, Brevo/SMTP, password admin). Jangan commit ke repository dan jangan tampilkan nilainya di dokumentasi. `.env.example` hanya berisi nama variabel.

## Menjalankan Proyek

```bash
cp .env.example .env         # lalu isi nilainya (jangan commit .env)
npm install                  # otomatis menjalankan `prisma generate` (postinstall)
npm run dev                  # development dengan nodemon (tidak menjalankan migrasi)
npm start                    # production: `prisma migrate deploy` lalu `node src/server.js`
npm run seed                 # isi akun admin, panduan, fasilitas, dan (opsional) user + data demo
npm run db:dump              # export DATABASE_URL ke database/resq_dump.sql (pg_dump)
```

- `npm start` menerapkan migrasi yang tertunda sebelum server berjalan. Karena itu paket `prisma` (CLI) berada di `dependencies`, bukan `devDependencies`.
- `npm run seed` idempoten dan hanya menambah data (aman diulang, tidak menghapus). Butuh `ADMIN_EMAIL` dan `ADMIN_PASSWORD` di `.env`. Panduan yang sudah ada (judul + kategori sama) tidak ditimpa. Untuk database baru, jalankan migrasi dulu (`npx prisma migrate deploy` atau `npm start`).
- Akun admin hanya dibuat lewat seed (tidak ada pendaftaran admin dari API). Login memakai `POST /api/auth/login` dan FE membaca `data.user.role`.

### Data seed demo (R-3.2)

Dengan `SEED_DEMO_PASSWORD` terisi, seed menambahkan data fiktif di Jabodetabek dari `prisma/seed/demo.json`. Data ini mendukung SDG 3, 5, dan 11:

- 3 user demo, masing-masing dengan 2 kontak darurat, dan 3 pertemanan `ACCEPTED`.
- 22 laporan insiden dengan 9 kategori, 4 status publik, serta laporan anonim dan tidak anonim.
- 12 like dan 7 komentar.
- 6 SOS: `RESOLVED`/`CANCELLED`, ditambah 1 `ACTIVE` milik `demo_user3`.

Laporan dibentuk menjadi klaster untuk `GET /api/reports/hotspots`: Tanah Abang 10 laporan dalam satu sel grid 0,005° (`HIGH`), Blok M 5 laporan (`MEDIUM`), dan titik lain (`LOW`). Seed tetap idempoten dan hanya menambah: tiap baris dicocokkan dengan kunci uniknya sebelum `create`, dan seed tidak menghapus atau mengubah baris. Rincian lengkap ada di `README.md` (bagian "Cakupan data seed demo").

### Database export dan restore (R-3.3)

`database/resq_dump.sql` dihasilkan dengan `npm run db:dump` dari database bersih setelah `npx prisma migrate deploy` + `npm run seed` (admin + data demo). Dump dibuat dengan `pg_dump --no-owner --no-privileges --clean --if-exists`. Isinya struktur lengkap (10 enum, 13 tabel, `_prisma_migrations`) dan data seed. Password hanya berupa hash bcrypt, dan dump tidak berisi secret maupun refresh token.

Restore ke database **kosong** lokal/demo (jangan ke Neon bersama atau produksi, karena `--clean` men-drop tabel ResQ yang sudah ada):

```bash
createdb resq_demo
psql -v ON_ERROR_STOP=1 "postgresql://USER:PASSWORD@HOST:5432/resq_demo" -f database/resq_dump.sql
# set DATABASE_URL ke resq_demo, lalu:
npx prisma migrate deploy   # "No pending migrations to apply."
npm run dev
```

Tanggal di dump bersifat tetap. Setelah 30 hari, panggil hotspots dengan `days=365`. Kredensial akun di dump tidak ditulis di repo dan disampaikan lewat laporan atau video demo.

Untuk menjalankan backend di hosting cloud (HTTPS, URL publik), ikuti panduan di [`DEPLOYMENT.md`](DEPLOYMENT.md).

Health check: `GET /` mengembalikan `{ success: true, message: "ResQ Backend API is running" }`.

> Catatan: semua `JWT_*_SECRET` dan `DATABASE_URL` wajib diisi; server menolak start bila ada yang kosong (tidak ada lagi fallback secret).
