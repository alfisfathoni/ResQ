# ResQ Backend

REST API untuk **ResQ**, aplikasi mobile tanggap darurat dan keselamatan. Backend ini menyediakan autentikasi/profil, kontak darurat, laporan dan media, like/komentar laporan, hotspots anonim, panduan, pertemanan, notifikasi, sesi berbagi lokasi, lokasi live, fasilitas peta, SOS, serta endpoint admin untuk SOS/statistik, moderasi laporan, daftar user, dan CRUD fasilitas. Status serta batas verifikasi tercatat di [`docs/PROGRESS.md`](docs/PROGRESS.md).

**SDG yang ditargetkan:** SDG 3 (Kehidupan Sehat dan Sejahtera), SDG 5 (Kesetaraan Gender), dan SDG 11 (Kota dan Permukiman yang Berkelanjutan).

## Tech Stack

| Komponen | Teknologi |
| --- | --- |
| Runtime | Node.js 22 atau lebih baru (CommonJS) |
| Framework | Express 5 |
| ORM | Prisma 6 |
| Database | PostgreSQL di Neon (serverless) |
| Autentikasi | JWT (access + refresh), bcrypt |
| Media | Multer (memori) + Cloudinary |
| Email | Brevo API transaksional (HTTPS) atau Nodemailer (fallback SMTP) |
| Keamanan dan log | helmet, express-rate-limit, morgan |
| Dokumentasi API | OpenAPI 3.0 + swagger-ui-express (`/api-docs`) |

## Modul API

| Modul | Route utama | Akses |
| --- | --- | --- |
| Auth dan profil | `/api/auth` | Publik untuk alur akun; profile/logout memakai token |
| Kontak darurat, laporan/media/interaksi, pertemanan, notifikasi, sharing, SOS, lokasi, user utility | `/api/emergency-contacts`, `/api/reports`, `/api/friendships`, `/api/notifications`, `/api/sharing-sessions`, `/api/sos`, `/api/location`, `/api/users` | Umumnya perlu Bearer access token |
| Guide | `/api/guides` | GET publik; perubahan admin |
| Facilities | `/api/facilities` | GET user; POST/PUT/DELETE admin |
| Hotspots | `/api/reports/hotspots` | User terautentikasi; respons agregat anonim |
| Admin SOS, statistik, laporan, user | `/api/admin/sos`, `/api/admin/stats`, `/api/admin/reports`, `/api/admin/users` | `authenticate` lalu `isAdmin` |
| Health dan dokumentasi | `/`, `/api-docs`, `/api-docs.json`, `/reset-password` | Publik |

## Prasyarat

- **Node.js 22+** dan npm (`node -v`).
- Akun dan kredensial untuk layanan eksternal:
  - **Neon**: database PostgreSQL (connection string dengan `sslmode=require`).
  - **Cloudinary**: upload foto/video laporan.
  - **Brevo**: API key untuk email verifikasi dan reset password di Railway; SMTP tetap tersedia sebagai fallback lokal.

## Menjalankan di Lokal

> **Peringatan: database cloud (Neon) dipakai bersama oleh seluruh tim dan oleh hosting.** Jangan menjalankan `prisma migrate reset` atau `prisma db push`, dan jangan menghapus data sembarangan. Perubahan skema hanya dilakukan lewat migrasi oleh pemilik skema.

```bash
# 1. Clone repo (berisi folder backend/ dan frontend/), lalu masuk ke backend
git clone <URL_REPO>
cd ResQ/backend

# 2. Pasang dependensi (otomatis menjalankan `prisma generate`)
npm install

# 3. Salin template environment lalu isi nilainya (lihat tabel di bawah)
cp .env.example .env

# 4. Generate Prisma Client (sudah otomatis oleh `npm install`; ulangi bila perlu)
npx prisma generate

# 5. Terapkan migrasi yang belum terpasang (aman diulang, tidak menghapus data)
npx prisma migrate deploy

# 6. Isi akun admin, panduan, fasilitas, dan (opsional) user + data demo. Idempoten, hanya menambah data
#    (alternatif untuk database lokal kosong: restore database/resq_dump.sql, lihat "Database Export dan Restore")
npm run seed

# 7. Jalankan server (nodemon)
npm run dev
```

Server berjalan di `http://localhost:3000` (atau `PORT` di `.env`). Cek dengan `GET /`: respons `{ "success": true, "message": "ResQ Backend API is running" }`.

**Dokumentasi API interaktif (Swagger UI):** buka [`http://localhost:3000/api-docs`](http://localhost:3000/api-docs) di browser. Login lewat `POST /api/auth/login` dengan *Try it out*, salin `data.accessToken`, klik **Authorize**, lalu endpoint terproteksi bisa langsung dicoba. Spesifikasi OpenAPI 3.0 mentah tersedia di `/api-docs.json` (bisa diimpor ke Postman/Insomnia). Keduanya tidak butuh token.

### Isi `.env`

Nilai tidak pernah ditulis di repo. Template lengkap beserta komentar ada di [`.env.example`](.env.example). Kelompok variabel:

| Kelompok | Variabel | Keterangan |
| --- | --- | --- |
| Server | `PORT`, `NODE_ENV`, `APP_URL`, `TRUST_PROXY` | `APP_URL` dipakai untuk link di email. `TRUST_PROXY` hanya diisi di balik proxy hosting |
| Database | `DATABASE_URL` | **Wajib**, Neon dengan `sslmode=require` |
| JWT | `JWT_SECRET`, `JWT_REFRESH_SECRET`, `JWT_EMAIL_VERIFICATION_SECRET`, `JWT_PASSWORD_RESET_SECRET` | **Wajib semua**, nilai acak dan berbeda satu sama lain. Server menolak start bila kosong. Masa berlaku opsional lewat `JWT_*_EXPIRES_IN` |
| Hashing | `BCRYPT_SALT_ROUNDS` | Opsional (default 10) |
| Cloudinary | `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET`, `CLOUDINARY_REPORT_FOLDER` | Dibutuhkan untuk upload media laporan |
| Email | `BREVO_API_KEY`, `BREVO_SENDER_EMAIL`, `BREVO_SENDER_NAME` atau `SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_PASS`, `SMTP_FROM` | Brevo API dipakai bila `BREVO_API_KEY` diisi; selain itu email memakai SMTP fallback |
| Rate limit | `AUTH_RATE_LIMIT_MAX`, `EMAIL_RATE_LIMIT_MAX`, `REFRESH_RATE_LIMIT_MAX`, `LOCATION_RATE_LIMIT_MAX` | Opsional. Tiga batas pertama per IP per 15 menit; lokasi per user per menit (default 30) |
| Demo | `AUTO_VERIFY_EMAIL` | Default `false`. `true` = akun baru langsung terverifikasi. Hanya untuk dev/demo saat email belum tersedia |
| Seed | `ADMIN_*`, `SEED_*` | Hanya dibaca oleh `npm run seed` (lihat bagian Akun Demo dan Admin) |

Bila email belum siap saat mencoba di lokal, isi `AUTO_VERIFY_EMAIL=true` sementara agar bisa login tanpa email verifikasi.

## Script `package.json`

| Script | Fungsi |
| --- | --- |
| `npm run dev` | Server development dengan nodemon (tidak menjalankan migrasi) |
| `npm start` | Produksi: `prisma migrate deploy` lalu `node src/server.js` |
| `npm test` | Jalankan tes bawaan Node.js (`node:test`) untuk auth, reports, SOS, interaksi laporan, dan OpenAPI |
| `npm run seed` | Seed idempoten: akun admin, panduan, fasilitas, user + data demo (opsional, bila `SEED_DEMO_PASSWORD` diisi) |
| `npm run db:dump [-- <file>]` | Export database `DATABASE_URL` (struktur + data) ke `database/resq_dump.sql` dengan `pg_dump`. Butuh PostgreSQL client; isi `PG_DUMP_PATH` bila `pg_dump` tidak ada di PATH |
| `npm run fetch:facilities` | Ambil fasilitas OSM lewat Overpass dan hasilkan `prisma/seed/facilities.json` (dijalankan manual) |
| `npm run check:facilities` | Periksa isi file fasilitas tanpa koneksi database |
| `npm run reset:facilities -- --confirm` | Hapus isi tabel `facility` saja; dilarang di production |
| `postinstall` | Otomatis dijalankan setelah `npm install`: `prisma generate` |

## Data Fasilitas dan Atribusi

Data fasilitas OSM diatribusikan kepada **© OpenStreetMap contributors** dan dilisensikan di bawah ODbL. Fetch memakai bounding box default Jabodetabek `-6.8,106.3,-5.9,107.3`; area dapat diubah dengan `npm run fetch:facilities -- --bbox south,west,north,east`. Batas seleksi per jenis: `POLICE` 80, `HOSPITAL` 80, `CLINIC` 100, `FIRE_STATION` 50, `BUS_STOP` 200, `TRAIN_STATION` 80. Pemetaan `CLINIC` hanya memakai `amenity=clinic`, `healthcare=clinic`, dan `healthcare=centre`. Seed mencocokkan `name` + `type` + koordinat setelah pembulatan enam desimal (Decimal Prisma dikonversi ke Number), sehingga lokasi bernama sama tetap dapat ditambahkan; seed hanya menambah dan tidak menghapus. File seed tidak diperbarui otomatis. Prosedur lengkap ada di [`docs/DATA_SOURCES.md`](docs/DATA_SOURCES.md).

## Struktur Folder

```
backend/
├── database/        # resq_dump.sql: dump PostgreSQL siap restore (struktur + data seed demo)
├── docs/            # Dokumentasi proyek
├── postman/         # Postman collection dan environment
├── prisma/          # schema.prisma, migrations/, seed.js, seed/guides.json, seed/facilities.json, seed/demo.json
├── scripts/         # Skrip fasilitas OSM dan db-dump.js (npm run db:dump)
├── src/
│   ├── app.js       # Setup Express + registrasi route
│   ├── server.js    # Entry point
│   ├── config/      # prisma, db, validasi env
│   ├── routes/      # Definisi endpoint
│   ├── controllers/ # Menangani req/res
│   ├── services/    # Logika bisnis + akses database
│   ├── validations/ # Validasi input
│   ├── middleware/  # auth, role, upload, rate limit, logger, error
│   └── utils/       # jwt, hash, mailer, cloudinary, response, dll.
├── .env.example     # Template variabel lingkungan (tanpa nilai)
└── package.json
```

Pola berlapis: `route -> middleware -> controller -> service -> Prisma`. Aturan lengkap ada di [`docs/CONVENTIONS.md`](docs/CONVENTIONS.md).

## Alur Autentikasi

1. **Register**: `POST /api/auth/register`. Akun dibuat dengan `isVerified=false` dan email verifikasi dikirim.
2. **Verifikasi email**: buka link di email (`GET /api/auth/verify-email?token=...`). Bila email tidak sampai, minta ulang lewat `POST /api/auth/resend-verification`.
3. **Login**: `POST /api/auth/login` dengan email atau username. Respons berisi `accessToken`, `refreshToken`, dan `user` (termasuk `role` `USER` atau `ADMIN`). Akun yang belum terverifikasi ditolak (403).
4. **Memakai API**: kirim header `Authorization: Bearer <accessToken>` ke endpoint yang butuh login.
5. **Token habis**: access token berumur pendek. Minta yang baru dengan `POST /api/auth/refresh` memakai `refreshToken`. `POST /api/auth/logout` mencabut refresh token.
6. **Lupa password**: `POST /api/auth/forgot-password` mengirim email berisi link ke halaman `GET /reset-password?token=...`, yang menyetel password baru lewat `POST /api/auth/reset-password`.

Satu pintu login dipakai user dan admin; aplikasi membaca `data.user.role` untuk memilih halaman awal.

## Akun Demo dan Admin

- **Akun admin tidak didaftarkan lewat API.** Akun `ADMIN` dibuat oleh `npm run seed` dari variabel `ADMIN_EMAIL` dan `ADMIN_PASSWORD` (opsional `ADMIN_USERNAME`, `ADMIN_FULL_NAME`, `ADMIN_PHONE`) yang Anda isi di `.env` lokal. Akun ini langsung terverifikasi.
- Bila `SEED_DEMO_PASSWORD` diisi, seed juga membuat tiga user demo (`demo_user1`, `demo_user2`, `demo_user3`; email `demo.userN@example.com`) beserta data demo dari [`prisma/seed/demo.json`](prisma/seed/demo.json). Bila kosong, user demo dan seluruh data demo dilewati, dan log menyebutkannya.
- **Tidak ada kata sandi nyata di repo ini.** Kredensial akun demo dan admin untuk penilai disampaikan di laporan atau video demo, bukan di repo. Gunakan password khusus demo.
- Seed tidak menimpa password admin yang sudah ada kecuali `SEED_RESET_ADMIN_PASSWORD=true`.

### Cakupan data seed demo

Semua data fiktif dan berlokasi di Jabodetabek. Data ini relevan dengan SDG 3 (kesehatan), SDG 5 (keamanan perempuan), dan SDG 11 (kota aman).

| Data | Isi |
| --- | --- |
| Kontak darurat | 2 per user demo. Kontak prioritas 1 memakai nomor user demo lain, sehingga SOS langsung mengirim notifikasi ke akun demo |
| Pertemanan | 3 relasi `ACCEPTED` (1-2, 1-3, 3-2), siap untuk Safe Companion dan SOS |
| Laporan insiden | 22 laporan; 9 kategori; status `SUBMITTED`, `IN_REVIEW`, `FORWARDED`, `RESOLVED`; anonim dan tidak anonim; waktu kejadian 0-18 hari sebelum seed dijalankan |
| Klaster hotspots (grid 0,005°) | Tanah Abang (Jakarta Pusat): 10 laporan → `HIGH`. Blok M (Jakarta Selatan): 5 laporan → `MEDIUM`. Margonda (Depok): 2 laporan → `LOW`. Grogol, Tambora, Kemang, Tangerang, dan Bekasi: 1 laporan per titik → `LOW` |
| Like dan komentar | 12 like dan 7 komentar pada laporan demo |
| SOS | 6 alert `POLICE`/`MEDICAL`/`FIRE`: riwayat `RESOLVED` dan `CANCELLED`, ditambah 1 `ACTIVE` milik `demo_user3` (maksimal 1 aktif per user) |

Contoh uji hotspots: `GET /api/reports/hotspots?lat=-6.2&lng=106.83&radiusKm=50`.

Seed demo **idempoten dan hanya menambah**. Seed tidak memakai `deleteMany` atau `truncate`, dan baris yang sudah ada tidak diubah. Kunci pencocokan:

- Laporan: user + kategori + judul + koordinat (6 desimal).
- SOS: user + kategori + status + koordinat.
- Komentar: laporan + penulis + isi.
- Kontak: user + nomor atau prioritas yang sama.
- Pertemanan: pasangan user dua arah, status apa pun.
- Like: unique `(reportId, userId)`.

SOS `ACTIVE` dilewati bila user tersebut sudah punya SOS aktif.

## Database Export dan Restore

[`database/resq_dump.sql`](database/resq_dump.sql) adalah dump PostgreSQL berformat SQL biasa. Isinya:

- Struktur lengkap: 10 enum, 13 tabel, index, foreign key, dan tabel `_prisma_migrations`.
- Data hasil `npx prisma migrate deploy` + `npm run seed` dengan data demo aktif: 1 admin, 3 user demo, 13 panduan, 567 fasilitas, serta data demo di atas.

Password di tabel `user` hanya berupa hash bcrypt. Dump tidak berisi refresh token, secret, atau API key. Akun di dump: admin `admin@example.com`, serta `demo_user1`, `demo_user2`, dan `demo_user3`. Kata sandinya tidak ditulis di repo dan disampaikan kepada penilai lewat laporan atau video demo.

> **Hanya untuk database lokal atau demo yang kosong.** Dump dibuat dengan `--clean --if-exists`, jadi restore **menghapus lalu membuat ulang** tabel ResQ di database tujuan. Jangan restore ke database Neon bersama atau produksi.

**Restore** (butuh PostgreSQL client `psql`):

```bash
# 1. Buat database kosong, mis. resq_demo
createdb resq_demo                    # atau: psql -c "CREATE DATABASE resq_demo"

# 2. Restore. ON_ERROR_STOP menghentikan proses pada error pertama
psql -v ON_ERROR_STOP=1 "postgresql://USER:PASSWORD@HOST:5432/resq_demo" -f database/resq_dump.sql

# 3. Arahkan DATABASE_URL di .env ke database tersebut, lalu jalankan aplikasi
npx prisma migrate deploy             # harus menampilkan "No pending migrations to apply."
npm run dev
```

Tanggal di dump bersifat tetap. Endpoint hotspots secara default hanya menghitung laporan 30 hari terakhir. Bila dump sudah lebih tua dari itu, tambahkan `&days=365`, atau buat data baru dengan `npm run seed` di database kosong yang sudah dimigrasi.

**Export ulang** (setelah ada migrasi baru atau perubahan seed):

```bash
# Database kosong + migrasi + seed (isi ADMIN_EMAIL, ADMIN_PASSWORD, SEED_DEMO_PASSWORD di .env)
npx prisma migrate deploy
npm run seed
# Dump ke database/resq_dump.sql (DATABASE_URL dibaca dari .env dan tidak dicetak)
npm run db:dump
# Windows tanpa pg_dump di PATH (PowerShell):
#   $env:PG_DUMP_PATH = "C:\Program Files\PostgreSQL\17\bin\pg_dump.exe"; npm run db:dump
```

`npm run db:dump` menjalankan `pg_dump --no-owner --no-privileges --clean --if-exists --encoding=UTF8` tanpa shell. Parameter URL khusus Prisma (mis. `?schema=public`) dibuang. Agar dump tetap bisa direstore oleh psql/PostgreSQL versi lama, skrip juga menghapus baris `SET transaction_timeout` (khusus PostgreSQL 17) dan perintah `\restrict` (khusus psql 17.6+). Sebelum commit, pastikan dump tidak memuat secret: `grep -n -i -E "api_key|secret|postgresql://" database/resq_dump.sql` harus kosong.

## Postman Collection

File ada di folder [`postman/`](postman/):
- `ResQ.postman_collection.json`: seluruh endpoint, dikelompokkan per modul, beserta test otomatis.
- Collection mencakup seluruh 77 kombinasi method/path yang terpetakan dari route saat ini, termasuk Admin, Hotspots, fasilitas admin, interaksi laporan, dan API Docs.
- `ResQ.postman_environment.json`: variabel environment (nilai awal kosong, kecuali `baseUrl`).

Cara memakai:
1. Di Postman, **Import** kedua file, lalu pilih environment **ResQ Local** di pojok kanan atas.
2. `baseUrl` default `http://localhost:3000`. Setelah backend di-deploy, ganti dengan URL deploy. Emulator Android memakai `http://10.0.2.2:3000`.
3. Isi `email` dan `password` dengan akun uji Anda (simpan hanya di environment lokal, **jangan commit**).
4. Jalankan **Auth -> Register**, verifikasi email, lalu **Auth -> Login**. Token disimpan otomatis ke `accessToken` dan `refreshToken`; request user terautentikasi memakai Bearer itu.
5. Untuk request admin (panduan, SOS, statistik, moderasi laporan, daftar user, dan CRUD fasilitas), isi `adminEmail` dan `adminPassword` secara lokal lalu jalankan **Auth -> Login Admin**. `adminAccessToken` hanya disimpan ke environment lokal.
6. Request create (kontak, laporan, komentar, fasilitas admin, permintaan teman, sesi berbagi) menyimpan id hasilnya ke variabel agar request lanjutan dapat menggunakannya.

Catatan:
- Alur pertemanan butuh dua akun (accept/reject dijalankan dengan token penerima), dan sesi berbagi butuh minimal satu teman `ACCEPTED`.
- Request bertanda ⚠️ bersifat **destruktif dan permanen**: hapus akun, laporan/media, panduan admin, laporan admin, dan fasilitas admin. Periksa database dan id sebelum menjalankannya. Database dipakai bersama, jadi pakai hanya akun dan data uji.
- Variabel panduan dipisah: `guideId` untuk membaca (List/Get Guide) dan `createdGuideId` untuk menulis. Create Guide menyimpan id ke `createdGuideId`, dan Update/Delete Guide hanya memakainya, sehingga panduan seed tidak ikut berubah atau terhapus.
- **Report Media -> Upload Media** mengunggah file ke Cloudinary; pilih file di tab Body.
- **SOS -> Trigger SOS** mengirim notifikasi ke teman dan kontak darurat yang terdaftar. Pakai akun uji dan akhiri dengan **Resolve SOS**.
- Sebelum menjalankan folder Guides, pastikan `npm run seed` sudah dijalankan di database yang dipakai.

## Dokumentasi

| File | Isi |
| --- | --- |
| [`docs/API_REFERENCE.md`](docs/API_REFERENCE.md) | Daftar endpoint, payload, aturan validasi, status code |
| `/api-docs` (server berjalan) | Swagger UI interaktif; spesifikasi di [`src/docs/openapi.js`](src/docs/openapi.js), JSON di `/api-docs.json` |
| [`docs/PROJECT_OVERVIEW.md`](docs/PROJECT_OVERVIEW.md) | Tujuan, arsitektur, entitas database, variabel lingkungan |
| [`docs/DATA_SOURCES.md`](docs/DATA_SOURCES.md) | Sumber OSM dan prosedur data fasilitas |
| [`docs/PROGRESS.md`](docs/PROGRESS.md) | Status pengerjaan per fitur dan per tugas roadmap |
| [`docs/CONVENTIONS.md`](docs/CONVENTIONS.md) | Aturan penulisan kode dan pola yang dipakai |
| [`docs/RESQ_BACKEND_ROADMAP.md`](docs/RESQ_BACKEND_ROADMAP.md) | Rencana pengerjaan lanjutan dan spesifikasi endpoint baru |
| [`docs/DEPLOYMENT.md`](docs/DEPLOYMENT.md) | Panduan deploy ke hosting cloud (draf) |
| [`docs/RESQ_WORKFLOW.md`](docs/RESQ_WORKFLOW.md) | Urutan giliran dan proses serah-terima |
