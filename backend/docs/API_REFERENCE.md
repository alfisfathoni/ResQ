# ResQ Backend — API Reference

Base URL: `http://localhost:3000` (lihat `PORT` di `.env`).

**Dokumentasi interaktif:** Swagger UI di [`/api-docs`](http://localhost:3000/api-docs) (coba endpoint langsung lewat *Try it out*; isi token lewat tombol **Authorize**) dan spesifikasi OpenAPI 3.0 mentah di [`/api-docs.json`](http://localhost:3000/api-docs.json) untuk diimpor ke Postman/Insomnia. Keduanya publik (tanpa token). Spesifikasi ditulis di `src/docs/openapi.js`; file ini tetap menjadi acuan aturan bisnis lengkap.
Semua endpoint diawali `/api`. Endpoint terproteksi butuh header:

```
Authorization: Bearer <accessToken>
```

## Format Respons (selalu konsisten)

Semua respons melewati helper `utils/response.js`.

### Sukses standar (`sendSuccess`):
```json
{
  "status": "success",
  "success": true,
  "message": "...",
  "data": <payload-atau-null>
}
```

### Listing dengan paginasi standar (`sendPaginated`):
```json
{
  "status": "success",
  "success": true,
  "message": "...",
  "data": [...],
  "meta": {
    "page": 1,
    "limit": 10,
    "total": 42,
    "totalPages": 5
  }
}
```

### Gagal (`sendError`):
```json
{
  "success": false,
  "message": "...",
  "errors": <detail-atau-null>
}
```

- Field `data` **selalu ada** pada respons sukses (bernilai `null` jika tidak ada payload).
- Seluruh listing endpoint mendukung query parameters `page` (default: 1) dan `limit` (default: 10, batas maksimal: 50).
- Endpoint autentikasi publik dilindungi oleh rate limiting per IP (`express-rate-limit`, jendela 15 menit); melebihi kuota menghasilkan status **429**. Default: register, login, forgot/reset password maks **20** (`AUTH_RATE_LIMIT_MAX`); `resend-verification` maks **5** (`EMAIL_RATE_LIMIT_MAX`); `refresh` maks **100** (`REFRESH_RATE_LIMIT_MAX`). Semua dapat diatur lewat env.
- `PUT /api/location` dibatasi **30 request per menit per user** (bukan per IP), default dapat diubah lewat `LOCATION_RATE_LIMIT_MAX`. Counter memakai memory store per proses; bila aplikasi berjalan di beberapa instance, batas berlaku per instance. Melebihi batas menjawab **429** lewat `sendError`.
- Header HTTP diamankan secara terpusat menggunakan middleware `helmet`.
- Log request HTTP dicatat menggunakan `morgan` (`dev` format pada development).
- Field `errors` berisi map `{ namaField: pesan }` saat validasi gagal; `null` untuk error umum.
- Error validasi menggunakan status **422** dengan `message: "Validation failed."`.
- Error tak terduga menggunakan status **500** dengan `message: "Something went wrong."`.

> Dokumen ini hanya mencakup endpoint yang **sudah terimplementasi** (diverifikasi baris per baris dari kode). Perbarui saat menambah endpoint baru.

### Penanganan error terpusat

Sejak Phase 2, penanganan error dipusatkan:
- Semua controller CRUD membungkus handler dengan **`asyncHandler`** (`utils/async-handler.js`). `ServiceError` yang dilempar service diteruskan ke **global error handler** (`middleware/error.middleware.js`, terdaftar paling akhir di `app.js`) yang memetakannya ke respons standar; error tak terduga → **500** generik tanpa membocorkan stack trace.
- `ServiceError` kini **satu definisi bersama** di `utils/service-error.js` (dipakai semua service).
- Pengecualian: modul **auth** masih memakai `try/catch` lokal di controllernya (perilaku respons tetap sama).

## Health Check

| Method | Path | Auth | Status | Keterangan |
| --- | --- | --- | --- | --- |
| GET | `/` | — | 200 | Cek apakah API hidup |

---

## Autentikasi — `/api/auth`

Rate limit per IP dalam jendela 15 menit (melebihi batas: status 429). Batas dapat diatur lewat env; angka di bawah adalah default:
- `POST /register`, `/login`, `/forgot-password`, `/reset-password`: maks **20** request (`AUTH_RATE_LIMIT_MAX`).
- `POST /resend-verification`: limiter ketat tersendiri, maks **5** request (`EMAIL_RATE_LIMIT_MAX`).
- `POST /refresh`: limiter terpisah yang lebih longgar, maks **100** request (`REFRESH_RATE_LIMIT_MAX`), dan tidak memakai jatah login.
- Di balik proxy hosting, set `TRUST_PROXY=1` agar IP klien terbaca benar (lihat `DEPLOYMENT.md`).

### POST `/register` — publik
Membuat akun baru (role default `USER`, `isVerified=false`) lalu mengirim email verifikasi.
- **Flag demo `AUTO_VERIFY_EMAIL`** (env, default `false`): bila `true`, akun langsung dibuat dengan `isVerified=true`, email verifikasi **tidak** dikirim, dan pesan respons menjadi `"Registration successful. You can now log in."`. Hanya untuk dev lokal / demo saat SMTP mati — **jangan aktifkan di produksi**.
Payload & aturan validasi:
- `fullName` — wajib, maks 255 karakter.
- `username` — wajib, 3-100 karakter, hanya huruf/angka/underscore/titik.
- `email` — wajib, format email valid, maks 255, disimpan lowercase.
- `phoneNumber` — wajib, pola `^\+?\d{7,15}$` (opsional `+`, 7-15 digit).
- `password` — wajib, 8-72 karakter.
- Sukses: **201**, `data` = user tanpa password (termasuk `role`, selalu `USER` untuk pendaftaran lewat API; akun `ADMIN` hanya dibuat lewat seed). Duplikat username/email/phone: **409** dengan `errors` per-field.

### POST `/login` — publik
- `identifier` — email **atau** username (juga menerima `email`/`username` sebagai alias). Wajib.
- `password` — wajib.
- Sukses: **200**, `data` = `{ accessToken, refreshToken, user }`.
- `user` memuat field **`role`** (`USER` atau `ADMIN`). Satu pintu login untuk user dan admin: FE membaca `data.user.role` untuk memilih halaman awal. Field `password`, `lastLatitude`, dan `lastLongitude` tidak pernah ikut; lokasi live hanya tersedia bagi viewer sesi berbagi yang berhak. Contoh (dipersingkat):
  ```json
  {
    "success": true,
    "message": "Login successful.",
    "data": {
      "accessToken": "...",
      "refreshToken": "...",
      "user": { "id": "...", "fullName": "...", "username": "...", "email": "...", "role": "USER", "isVerified": true }
    }
  }
  ```
- Kredensial salah: **401** (`"Invalid credentials."`). Akun belum verifikasi: **403**.

### POST `/refresh` — publik
- `refreshToken` — wajib. Harus masih tersimpan di tabel `RefreshToken` (belum di-revoke).
- Sukses: **200**, `data` = `{ accessToken }` (refresh token tidak diganti).
- Token kadaluarsa/invalid/sudah dicabut: **401**.

### POST `/forgot-password` — publik
- `email` — wajib & valid.
- **Selalu** balas **200** dengan pesan generik (cegah enumerasi akun), apa pun hasilnya.
- Link di email mengarah ke halaman browser `APP_URL/reset-password?token=...` (lihat [Halaman Browser](#halaman-browser-dari-link-email)).

### POST `/resend-verification` — publik
Mengirim ulang email verifikasi untuk akun yang belum terverifikasi.
- `email` — wajib & valid (disimpan lowercase).
- Bila user ada **dan** `isVerified=false`: token verifikasi baru dibuat dan email dikirim. User tidak ada atau sudah terverifikasi: tidak ada aksi.
- **Selalu** balas **200** dengan pesan generik `"If an unverified account exists with that email, a new verification link has been sent."` (cegah enumerasi), termasuk bila SMTP gagal.
- Validasi gagal: **422**. Rate limit ketat: maks **5 request / 15 menit per IP**, lebih dari itu **429**.

### POST `/reset-password` — publik
- `resetToken` — wajib (JWT bertipe `password_reset`).
- `newPassword` — wajib, 8-72 karakter.
- Sukses: **200**; semua refresh token user dihapus (semua sesi logout). Token invalid/kadaluarsa: **400**.
- Endpoint ini juga dipanggil oleh form di halaman browser `GET /reset-password`.

### GET `/verify-email?token=...` — publik
- `token` — dari query string (JWT bertipe `email_verification`).
- Sukses: **200**, `data` = user terverifikasi. Sudah terverifikasi: **409**. Token invalid/kadaluarsa/kosong: **400**. User tidak ada: **404**.
- **Respons ganda (content negotiation via header `Accept`)**, status code sama di kedua format:
  - Browser (`Accept: text/html`, mis. user membuka link di email) → halaman **HTML** ramah: "Email verified" (200), "Already verified" (409), atau "Verification failed" (400/404/500).
  - Klien API (`Accept: application/json`, atau wildcard `*/*` seperti default Postman) → **JSON** standar (`sendSuccess`/`sendError`) seperti sebelumnya.

### GET `/profile` — butuh auth
- Sukses: **200**, `data` = profil terkini (dibaca dari DB, bukan dari token). Memuat field **`role`** (`USER` atau `ADMIN`) dan tidak pernah memuat `password`, `lastLatitude`, atau `lastLongitude`. `PUT /profile` mengembalikan bentuk yang sama. Lokasi live hanya dikembalikan lewat sesi berbagi kepada viewer yang berhak.
- Contoh ringkas `data`: `{ "id": "...", "fullName": "...", "username": "...", "email": "...", "phoneNumber": "...", "profilePicture": null, "role": "USER", "isVerified": true }`.

### PUT `/profile` — butuh auth
Update parsial, minimal satu field:
- `fullName` — opsional, maks 255.
- `phoneNumber` — opsional, pola phone; ditolak **409** jika sudah dipakai user lain.
- `profilePicture` — opsional, string atau `null` (untuk menghapus).
- Tanpa field apa pun: **422**.

### DELETE `/profile` — butuh auth
- Hapus akun sendiri. Akun `ADMIN` ditolak **403**. Data terkait terhapus via cascade DB.

### POST `/logout` — butuh auth
- `refreshToken` — wajib. Mencabut token milik user tsb (idempoten, tetap **200** jika sudah tidak ada).

---

## Halaman Browser (dari link email)

Halaman HTML minimal (ramah HP) di root aplikasi, **bukan** di bawah `/api`. Header: `Cache-Control: no-store` dan CSP ketat (hanya script inline milik halaman via nonce, request hanya ke origin sendiri).

| Method | Path | Auth | Status | Keterangan |
| --- | --- | --- | --- | --- |
| GET | `/reset-password?token=...` | — | 200 | Form "New password" + "Confirm password". Saat submit, JavaScript halaman memanggil `POST /api/auth/reset-password` dengan `{ resetToken, newPassword }` lalu menampilkan pesan inline (sukses: "Password reset successfully. You can now log in from the app."; gagal: pesan dari API). Validasi di sisi halaman: 8-72 karakter dan kedua field harus sama. Token tidak dicek saat halaman dibuka, hanya saat submit. Tanpa `token` → pesan "link invalid" dan form disembunyikan. |

---

## Kontak Darurat — `/api/emergency-contacts` (semua butuh auth)

| Method | Path | Status sukses | Keterangan |
| --- | --- | --- | --- |
| POST | `/` | 201 | Tambah kontak |
| GET | `/` | 200 | Daftar kontak user (paginasi: `page`, `limit`), diurut `priority` naik |
| PUT | `/:id` | 200 | Update parsial |
| DELETE | `/:id` | 200 | Hapus kontak |

Aturan bisnis & validasi:
- `contactName` — wajib (create), maks 255.
- `phoneNumber` — wajib (create), pola `^\+?\d{7,15}$`, **unik di antara kontak milik user**.
- `relationship` — opsional, string atau `null`, di-trim, maks 50 karakter.
- `priority` — opsional (create), integer **1-5**, **unik per user**. Jika tidak dikirim, server memberi nilai terkecil yang belum dipakai.
- Maksimal **5 kontak per user** (melebihi → **400**).
- Konflik priority/phone → **409**. Kontak milik user lain atau tidak ada → **404**.
- Semua respons kontak menyertakan `relationship` (bisa `null`). PUT bersifat parsial: minimal satu dari `contactName`/`phoneNumber`/`priority`/`relationship`.
- Pembuatan tanpa `priority` diserialisasi per user dalam transaksi. Penulis di luar aplikasi tidak dilindungi constraint unik database.

---

## Laporan Insiden — `/api/reports` (semua butuh auth)

Baca bersifat **publik** untuk semua user terautentikasi (feed sosial); ubah/hapus hanya pemilik.

| Method | Path | Status sukses | Keterangan |
| --- | --- | --- | --- |
| POST | `/` | 201 | Buat laporan (`status` selalu `SUBMITTED`) |
| GET | `/` | 200 | **Feed publik** laporan semua user, terbaru dulu (paginasi + filter, lihat di bawah) |
| GET | `/mine` | 200 | Laporan milik user sendiri (paginasi: `page`, `limit`), terbaru dulu |
| GET | `/:id` | 200 | Detail satu laporan (semua user boleh baca) |
| PUT | `/:id` | 200 | Update parsial (hanya pemilik) |
| DELETE | `/:id` | 200 | Hapus laporan, hanya pemilik (media, like, dan komentar ikut terhapus via cascade) |
| POST | `/:id/like` | 200 | Like laporan (idempoten) |
| DELETE | `/:id/like` | 200 | Batalkan like (idempoten) |
| GET | `/:id/comments` | 200 | Daftar komentar (paginasi), terlama dulu |
| POST | `/:id/comments` | 201 | Tambah komentar |
| DELETE | `/:id/comments/:commentId` | 200 | Hapus komentar (penulis atau ADMIN) |

### Payload POST / PUT
- `category` — wajib saat POST, salah satu enum: `CRIME, ACCIDENT, FIRE, MEDICAL, DISASTER, SUSPICIOUS, OTHER, HARASSMENT, PUBLIC_FACILITY, STREETLIGHT_OUT, CCTV_BROKEN`.
- `title` — opsional saat POST, maks 255. Jika tidak dikirim, kosong, atau hanya whitespace, server membuat `Laporan <label kategori>` dalam Bahasa Indonesia. Jika dikirim non-kosong, nilai di-trim. Pada PUT, `title` tetap tidak boleh kosong.
- `description` — opsional, string atau `null`.
- `latitude` — wajib saat POST, angka/numeric string dalam rentang **-90..90**.
- `longitude` — wajib saat POST, angka/numeric string dalam rentang **-180..180**.
- `isAnonymous` — opsional, boolean (atau `"true"`/`"false"`), default `false`. Bila `true`, identitas pelapor disembunyikan dari user lain.
- `status` — **tidak dapat** dikirim pelapor. Laporan baru selalu `SUBMITTED`; mengirim `status` di POST atau PUT → **422**. Nilai enum: `SUBMITTED, IN_REVIEW, FORWARDED, RESOLVED, REJECTED` (akan diubah lewat moderasi admin, roadmap 2.3).
- PUT bersifat parsial: minimal satu field (`category, title, description, latitude, longitude, isAnonymous`).
- Koordinat dikembalikan sebagai **number** (bukan string Decimal).
- PUT/DELETE pada laporan milik user lain atau yang tidak ada → **404** (tidak membocorkan keberadaan data).

### GET `/` — feed publik
Query (semua opsional; nilai tidak valid → **422**):
- `page`, `limit` — paginasi standar (default 1 & 10, maks 50).
- `category` — salah satu enum kategori di atas.
- `status` — salah satu enum status di atas.
- `days` — bilangan bulat 1..365; hanya laporan dengan `createdAt` dalam N hari terakhir.
- `lat`, `lng` — harus dikirim berdua; mengaktifkan filter jarak.
- `radiusKm` — > 0 dan maks 50, default **5** (butuh `lat`/`lng`).
- `sort` — `latest` (default, `createdAt` terbaru dulu) atau `distance` (terdekat dulu, butuh `lat`/`lng`).

Filter jarak memakai `prisma.$queryRaw`: *bounding box* di `WHERE` (index `[latitude, longitude]`), jarak Haversine di `SELECT`, disaring tepat ke `radiusKm`, lalu `ORDER BY` + `LIMIT`/`OFFSET`. Semua nilai memakai parameter ter-bind.

Tiap item feed:
```json
{
  "id": "...", "userId": "...", "category": "HARASSMENT", "title": "...", "description": "...",
  "latitude": -6.2088, "longitude": 106.8456,
  "status": "SUBMITTED", "statusNote": null, "isAnonymous": false,
  "createdAt": "...", "updatedAt": "...",
  "author": { "id": "...", "username": "...", "fullName": "...", "profilePicture": null },
  "media": { "id": "...", "mediaUrl": "...", "mediaType": "IMAGE", "createdAt": "..." },
  "isMine": false,
  "likeCount": 0, "commentCount": 0, "likedByMe": false,
  "distanceKm": 1.23
}
```
- `media` — media **pertama** (terlama) laporan, atau `null`. Daftar lengkap lewat `/api/reports/:reportId/media` (masih owner-only).
- `author` dan `userId` — `null` bila `isAnonymous = true` dan peminta **bukan** pemilik.
- `isMine` — `true` bila laporan dimiliki pembaca. Dihitung sebelum `userId` disamarkan untuk laporan anonim.
- `likeCount`, `commentCount`, `likedByMe` — dihitung langsung dari relasi like dan komentar setiap request, jadi selalu sinkron dengan endpoint like/komentar di bawah; saat belum ada data nilainya `0`, `0`, `false`.
- `distanceKm` — hanya ada bila `lat`/`lng` dikirim (km, 2 desimal); filter dan urutan tetap memakai jarak presisi penuh.
- Laporan `REJECTED` tidak muncul di feed maupun `meta.total`. Filter feed menerima `SUBMITTED`, `IN_REVIEW`, `FORWARDED`, `RESOLVED`; `status=REJECTED` menghasilkan **422** dengan `errors.status`.

### GET `/mine`
- Hanya laporan milik user, terbaru dulu, paginasi `page`/`limit`. Item memakai bentuk yang sama dengan feed, termasuk `author`, `media`, hitungan sosial, dan `isMine: true`; tidak memuat `distanceKm`. Laporan `REJECTED` milik sendiri tetap tampil.

### GET `/:id`
- Semua user terautentikasi boleh membaca laporan selain `REJECTED`. Tidak ada atau `REJECTED` milik user lain → **404** `"Incident report not found."`, termasuk untuk ADMIN. Pemilik tetap dapat membaca `REJECTED` miliknya.
- Bentuk respons sama dengan item feed (tanpa `distanceKm`), termasuk `isMine` dan hitungan sosial. `author`/`userId` di-`null`-kan bila `isAnonymous = true`, **kecuali** peminta adalah pemilik.

### Like dan Komentar — `/:id/like`, `/:id/comments` (R-3.1)

Aturan akses untuk kelima endpoint sama dengan `GET /:id`: laporan tidak ada, atau `REJECTED` dan peminta bukan pemiliknya (termasuk ADMIN) → **404** `"Incident report not found."`. Pemilik tetap dapat berinteraksi dengan laporan `REJECTED` miliknya.

#### POST `/:id/like` dan DELETE `/:id/like`
- **Idempoten.** Like kedua kali tetap **200** (tidak 409, tidak ada baris ganda); unlike saat belum me-like juga **200**.
- Tanpa body. `data` berisi status terbaru untuk menyinkronkan UI:
```json
{
  "status": "success",
  "success": true,
  "message": "Incident report liked.",
  "data": { "reportId": "...", "liked": true, "likeCount": 3 }
}
```
- Unlike: `message` `"Incident report unliked."`, `data.liked` `false`.

#### GET `/:id/comments`
- Query: `page`, `limit` (paginasi standar, default 1 & 10, maks 50).
- Urutan kronologis: `createdAt` terlama dulu (lalu `id`), cocok untuk thread komentar.
```json
{
  "status": "success",
  "success": true,
  "message": "Comments retrieved successfully.",
  "data": [
    {
      "id": "...",
      "reportId": "...",
      "content": "Hati-hati, jalannya gelap.",
      "createdAt": "2026-11-29T10:00:00.000Z",
      "author": { "id": "...", "username": "budi", "fullName": "Budi", "profilePicture": null },
      "isMine": false
    }
  ],
  "meta": { "page": 1, "limit": 10, "total": 1, "totalPages": 1 }
}
```
- `author` hanya berisi `id`, `username`, `fullName`, `profilePicture` (tanpa email, nomor telepon, password, atau lokasi).
- `isMine` — `true` bila komentar ditulis peminta (FE dapat menampilkan tombol hapus; ADMIN juga boleh menghapus semua komentar).
- Laporan anonim: komentar yang ditulis **pemilik laporan** tampil dengan `author: null` bagi user lain, agar identitas pelapor tidak terbuka lewat komentar. Pemilik tetap melihat `author` miliknya.

#### POST `/:id/comments`
- Body: `{ "content": "..." }` — wajib string, di-trim, tidak boleh kosong, maks **500 karakter**.
- Gagal validasi → **422**:
```json
{ "success": false, "message": "Validation failed.", "errors": { "content": "Content must be at most 500 characters." } }
```
- Sukses → **201** `"Comment created successfully."`, `data` berbentuk sama dengan item list (`isMine: true`).

#### DELETE `/:id/comments/:commentId`
- Hanya **penulis komentar** atau **ADMIN**. Pemilik laporan yang bukan penulis tidak dapat menghapus komentar orang lain.
- Komentar tidak ada, bukan milik laporan `:id`, atau peminta tidak berhak → **404** `"Comment not found."`.
- Sukses → **200** `"Comment deleted successfully."`, `data: null`.
- `commentCount` pada feed/detail langsung berkurang karena dihitung dari relasi.

### GET `/hotspots` — kepadatan laporan untuk peta

`GET /api/reports/hotspots` memerlukan access token user. Query wajib `lat` (-90..90) dan `lng` (-180..180); opsional `radiusKm` (> 0..50, default **5**) dan `days` (integer 1..365, default **30**). Nilai tidak valid → **422** dengan `errors` per field.

Hanya laporan yang bukan `REJECTED`, dibuat dalam jumlah hari tersebut, dan berada dalam radius Haversine yang dihitung setelah penyaringan bounding box. Laporan dikelompokkan pada grid `0.005°`; pusat hotspot adalah rata-rata koordinat laporan dalam sel. Respons diurutkan berdasarkan `count` menurun dan dibatasi 200 sel. Kategori terbanyak menjadi `topCategory`; jika seri, kategori berurutan alfabetis. `level`: `HIGH` untuk count ≥ 10, `MEDIUM` untuk count ≥ 4, selainnya `LOW`. Tidak ada id laporan, judul, atau data pelapor pada hasil.

Contoh respons (angka contoh):
```json
{
  "status": "success",
  "success": true,
  "message": "Report hotspots retrieved successfully.",
  "data": [
    { "latitude": -6.2, "longitude": 106.8, "count": 5, "topCategory": "MEDICAL", "level": "MEDIUM" }
  ]
}
```

---

## Media Laporan — `/api/reports/:reportId/media` (semua butuh auth)

Upload via `multipart/form-data`, field bernama `file`.

| Method | Path | Status sukses | Keterangan |
| --- | --- | --- | --- |
| POST | `/` | 201 | Upload 1 media ke Cloudinary |
| GET | `/` | 200 | Daftar media laporan (paginasi: `page`, `limit`), diurut `createdAt` terlama dulu |
| DELETE | `/:mediaId` | 200 | Hapus 1 media |

Aturan:
- Hanya tipe `image/*` dan `video/*`; maksimal **20 MB**. Pelanggaran → **422**.
- `mediaType` di DB (`IMAGE`/`VIDEO`) ditentukan otomatis dari MIME file.
- Upload gagal ke Cloudinary → **502**.
- Saat hapus: asset Cloudinary dihapus best-effort (kegagalan tidak membatalkan hapus baris DB), lalu baris DB dihapus.
- Laporan bukan milik user → **404**. Media tidak ada / bukan milik laporan tsb → **404**.

---

## Panduan — `/api/guides`

Konten panduan keselamatan yang dikelola admin. **Baca bersifat publik; tulis hanya admin** (`authenticate` + `isAdmin`).

| Method | Path | Auth | Status sukses | Keterangan |
| --- | --- | --- | --- | --- |
| GET | `/` | — (publik) | 200 | Daftar semua panduan (paginasi: `page`, `limit`), diurut `createdAt` terbaru dulu |
| GET | `/:id` | — (publik) | 200 | Detail satu panduan |
| POST | `/` | admin | 201 | Buat panduan |
| PUT | `/:id` | admin | 200 | Update parsial |
| DELETE | `/:id` | admin | 200 | Hapus panduan |

Payload & validasi (create):
- `title` — wajib, maks 255.
- `category` — wajib, salah satu enum `GuideCategory`: `SAFETY, FIRST_AID, DISASTER, EMERGENCY, LEGAL`.
- `content` — wajib, string.
- `thumbnail` — opsional, string atau `null`.
- PUT bersifat parsial: minimal satu field; panduan tidak ada → **404**.
- Non-admin yang mengakses route tulis → **403**; tanpa token → **401**.

---

## Pertemanan — `/api/friendships` (semua butuh auth)

| Method | Path | Status sukses | Keterangan |
| --- | --- | --- | --- |
| POST | `/request` | 201 | Kirim permintaan pertemanan (`body.addresseeId` wajib) |
| GET | `/` | 200 | Daftar teman (status `ACCEPTED`, paginasi: `page`, `limit`), diurut `updatedAt` terbaru dulu |
| GET | `/requests` | 200 | Daftar permintaan masuk (`PENDING`, paginasi: `page`, `limit`), terbaru dulu |
| PATCH | `/:id/accept` | 200 | Terima permintaan (hanya addressee) |
| PATCH | `/:id/reject` | 200 | Tolak permintaan (hanya addressee) |
| DELETE | `/:id` | 200 | Hapus (unfriend) pertemanan `ACCEPTED` yang melibatkan user |

Aturan bisnis & validasi:
- `addresseeId` — wajib (POST `/request`).
- Tidak bisa berteman dengan diri sendiri → **400**.
- User target tidak ada → **404**.
- Sudah berteman (`ACCEPTED`) atau sudah ada permintaan (`PENDING`) di arah mana pun → **409**.
- Baris `REJECTED` di arah yang sama akan "dihidupkan" kembali menjadi `PENDING`.
- Accept/reject: hanya addressee; bukan addressee atau tidak ada → **404**; bukan `PENDING` lagi → **409**.
- DELETE: baris tidak ada / bukan `ACCEPTED` / tidak melibatkan user → **404**.
- Respons GET `/` menyertakan `phoneNumber` hanya pada preview teman yang ACCEPTED (bukan preview pembaca). Respons permintaan masuk, permintaan baru, accept/reject, dan preview requester/addressee non-ACCEPTED tidak menyertakan nomor telepon.
- Efek samping: kirim permintaan → notifikasi `FRIEND_REQUEST`; accept → notifikasi `FRIEND_ACCEPTED` (best-effort, tidak membatalkan operasi utama).

---

## Notifikasi — `/api/notifications` (semua butuh auth)

| Method | Path | Status sukses | Keterangan |
| --- | --- | --- | --- |
| GET | `/` | 200 | Daftar notifikasi user (paginasi: `page`, `limit`), terbaru dulu (termasuk preview `sender`) |
| GET | `/unread-count` | 200 | `data = { count }` jumlah belum dibaca |
| PATCH | `/read-all` | 200 | Tandai semua sebagai dibaca; `data = { updated }` |
| PATCH | `/:id/read` | 200 | Tandai satu sebagai dibaca (idempoten jika sudah dibaca) |
| DELETE | `/:id` | 200 | Hapus satu notifikasi |

Aturan:
- `:id` wajib (route param). Notifikasi tidak ada / milik user lain → **404**.
- Notifikasi dibuat oleh event bisnis (pertemanan, sharing session), bukan oleh endpoint create langsung.
- Route literal (`/unread-count`, `/read-all`) dideklarasikan sebelum route `/:id`.

---

## Sesi Berbagi Lokasi — `/api/sharing-sessions` (semua butuh auth)

Model data: satu baris `SharingSession` per pasangan (owner, viewer). Satu "sesi" owner = sekumpulan baris dengan `startedAt` sama — satu baris per viewer. Semua baris satu sesi berbagi `expiresAt` dan `destination` yang sama. Lokasi live owner disimpan di `User` (`lastLatitude`, `lastLongitude`, `locationUpdatedAt`) dan dikirim lewat `PUT /api/location` (lihat bagian **Lokasi Live**).

| Method | Path | Akses | Status sukses | Keterangan |
| --- | --- | --- | --- | --- |
| POST | `/` | user | 201 | Mulai sesi; `data` = array baris sesi aktif |
| GET | `/active` | user | 200 | Daftar sesi aktif (paginasi: `page`, `limit`) di mana user adalah owner atau viewer; baris viewer memuat `ownerLocation` |
| GET | `/:id` | owner/viewer | 200 | Detail satu baris sesi |
| GET | `/:id/location` | viewer | 200 | Lokasi terakhir owner untuk sesi ini |
| PATCH | `/:id/stop` | owner | 200 | Hentikan sesi; menonaktifkan seluruh grup sesi dan menghapus lokasi owner |

### Bentuk baris sesi
```json
{
  "id": "...", "ownerId": "...", "viewerId": "...",
  "isActive": true,
  "startedAt": "2026-11-12T03:00:00.000Z",
  "endedAt": null,
  "expiresAt": "2026-11-12T05:00:00.000Z",
  "destination": { "name": "Kos", "latitude": -6.2, "longitude": 106.8 },
  "owner":  { "id": "...", "fullName": "...", "username": "...", "profilePicture": null },
  "viewer": { "id": "...", "fullName": "...", "username": "...", "profilePicture": null }
}
```
- `destination` bernilai `null` bila tidak diisi saat mulai. Koordinat selalu **number**.
- `ownerLocation` hanya ada di `GET /active` pada baris di mana user adalah **viewer** (lihat di bawah). Field lokasi mentah owner tidak pernah muncul di dalam `owner`.

### Kedaluwarsa (lazy, tanpa cron)
Setiap kali sesi atau lokasi dibaca (`POST /`, `GET /active`, `GET /:id`, `GET /:id/location`, `PATCH /:id/stop`, `PUT /api/location`), baris aktif dengan `expiresAt < now()` dinonaktifkan dulu (`isActive = false`, `endedAt` diisi) untuk seluruh grup sesi owner tersebut, dan lokasi owner (`lastLatitude`, `lastLongitude`, `locationUpdatedAt`) di-set `null`. Sesi yang sudah kedaluwarsa tetapi belum dinonaktifkan tidak menghalangi owner memulai sesi baru.

### POST `/` — mulai sesi
Body opsional (body kosong = berbagi ke semua teman `ACCEPTED` selama 120 menit, tanpa tujuan):
- `viewerIds` — opsional, array id user tidak kosong (duplikat dibuang). Semua harus teman `ACCEPTED`; bila ada yang bukan → **422** dengan `errors.viewerIds` menyebut id yang ditolak. Default: semua teman `ACCEPTED`.
- `durationMinutes` — opsional, integer 1..720 (default **120**). Mengisi `expiresAt = startedAt + durationMinutes`.
- `destination` — opsional, objek `{ name?, latitude, longitude }` atau `null`. `latitude` (-90..90) dan `longitude` (-180..180) wajib bila `destination` dikirim; `name` opsional, maks 255 karakter. Error per field memakai kunci `destination.latitude`, `destination.longitude`, `destination.name`.

Aturan:
- Body harus objek JSON → jika tidak **422**. Validasi field gagal → **422**.
- Sudah punya sesi aktif (yang belum kedaluwarsa) → **409**. Tidak punya teman `ACCEPTED` → **400**.
- Satu sesi aktif per owner tetap berlaku; permintaan bersamaan dari owner yang sama diserialkan (kunci per owner).
- Efek samping: notifikasi `SHARE_SESSION` ke tiap viewer terpilih (best-effort).

### GET `/active`
- **200**, `data` = array baris sesi aktif (owner atau viewer), terbaru dulu, dengan `meta` paginasi.
- Pada baris di mana user adalah **viewer**, ada tambahan:
  ```json
  "ownerLocation": { "latitude": -6.2088, "longitude": 106.8456, "updatedAt": "2026-11-12T03:05:00.000Z" }
  ```
  `ownerLocation` bernilai `null` bila owner belum mengirim lokasi sejak sesi dimulai. Baris milik user sendiri (owner) tidak memiliki field ini. Dengan ini peta FE cukup satu panggilan.

### GET `/:id`
- Bukan owner/viewer atau tidak ada → **404**. Sesi yang sudah kedaluwarsa dikembalikan dengan `isActive: false`.

### GET `/:id/location` — lokasi owner (viewer saja)
- **200**:
  ```json
  {
    "sessionId": "...",
    "ownerId": "...",
    "ownerLocation": { "latitude": -6.2088, "longitude": 106.8456, "updatedAt": "2026-11-12T03:05:00.000Z" }
  }
  ```
  `ownerLocation` bernilai `null` bila owner belum mengirim lokasi.
- Sesi tidak ada **atau** user bukan viewer sesi itu (termasuk owner-nya sendiri) → **404**.
- Sesi sudah dihentikan atau kedaluwarsa → **409**.

### PATCH `/:id/stop` — hentikan sesi (owner saja)
- Body opsional `{ "arrived": true }`. `arrived` harus boolean → jika tidak **422**.
- Menonaktifkan semua baris grup sesi (`isActive = false`, `endedAt` diisi) dan men-set `lastLatitude`, `lastLongitude`, `locationUpdatedAt` owner menjadi `null`.
- Bila `arrived: true`, tiap viewer menerima notifikasi `SHARE_ARRIVED` (best-effort): judul `Arrived safely`, isi `<nama> has arrived safely at <nama tujuan>.` (tanpa ` at …` bila tujuan tidak bernama).
- Bukan owner atau tidak ada → **404**; sesi sudah berhenti atau kedaluwarsa → **409**.
- `data` = array baris sesi yang dihentikan.

---

## Lokasi Live — `/api/location` (butuh auth)

| Method | Path | Status sukses | Keterangan |
| --- | --- | --- | --- |
| PUT | `/` | 200 | Perbarui lokasi live user (owner sesi berbagi) |

### PUT `/`
- Body: `latitude` (wajib, -90..90) dan `longitude` (wajib, -180..180), angka atau string numerik → jika tidak **422**.
- Memperbarui `lastLatitude`, `lastLongitude`, dan `locationUpdatedAt` user.
- User tidak punya sesi berbagi aktif (atau sesinya sudah kedaluwarsa) → **409**. Lokasi hanya disimpan selama ada viewer yang berhak melihatnya.
- **200**, `data`:
  ```json
  { "latitude": -6.2088, "longitude": 106.8456, "updatedAt": "2026-11-12T03:05:00.000Z" }
  ```

### Panduan untuk FE
- Owner: `POST /api/sharing-sessions` → kirim `PUT /api/location` berkala (mis. tiap 10-15 detik) selama sesi aktif → `PATCH /api/sharing-sessions/:id/stop` (dengan `{ "arrived": true }` bila sampai tujuan). **409** dari `PUT /api/location` berarti sesi sudah berhenti/kedaluwarsa: hentikan pengiriman lokasi.
- Viewer: polling `GET /api/sharing-sessions/active` (semua sesi + `ownerLocation` dalam satu panggilan) atau `GET /api/sharing-sessions/:id/location` untuk satu sesi. **409** berarti sesi berakhir.
- `PUT /api/location` dibatasi 30 request per menit per user (default; env `LOCATION_RATE_LIMIT_MAX`). Melebihi batas → **429** lewat `sendError`. Counter berada di memory store per proses/instance.

---

## Utilitas User — `/api/users` (semua butuh auth)

Pencarian dan daftar teman milik user lain mengembalikan field publik (`id, fullName, username, profilePicture, createdAt`) tanpa `phoneNumber`. Detail `GET /:id` menyertakan `phoneNumber` hanya bila `friendshipStatus = FRIENDS`. `GET /:id/friends` tidak menyertakan nomor telepon.

| Method | Path | Status sukses | Keterangan |
| --- | --- | --- | --- |
| GET | `/search?q=<kata>` | 200 | Cari user by `username`/`fullName` (case-insensitive, paginasi: `page`, `limit`), kecuali diri sendiri; diurut `username` |
| GET | `/:id` | 200 | Profil publik + `friendshipStatus` relatif terhadap user |
| GET | `/:id/friends` | 200 | Daftar teman `ACCEPTED` user tsb (paginasi: `page`, `limit`), diurut `username` |

Aturan:
- `q` — wajib & non-kosong → jika tidak **422**.
- `friendshipStatus` bernilai salah satu: `FRIENDS`, `PENDING_SENT`, `PENDING_RECEIVED`, `NONE` (status `REJECTED` disembunyikan sebagai `NONE`).
- `phoneNumber` pada detail hanya hadir untuk teman `ACCEPTED` dari pembaca; tidak hadir untuk diri sendiri, non-teman, permintaan pending, pencarian, atau daftar teman milik user lain.
- User tidak ada (detail / friends) → **404**.
- Route literal `/search` dideklarasikan sebelum route `/:id`.

---

## SOS — `/api/sos` (semua butuh auth)

Peringatan darurat (tombol SOS). Satu user hanya punya **satu SOS `ACTIVE`** pada satu waktu.

| Method | Path | Status sukses | Keterangan |
| --- | --- | --- | --- |
| POST | `/` | 201 (SOS baru) / 200 (SOS aktif diperbarui) | Memicu SOS (idempoten) |
| GET | `/active` | 200 | SOS aktif milik user, atau `data: null` bila tidak ada |
| GET | `/` | 200 | Riwayat SOS user, terbaru dulu (paginasi: `page`, `limit`) |
| PATCH | `/:id/resolve` | 200 | Akhiri SOS aktif (`RESOLVED` atau `CANCELLED`) |

### POST `/` — memicu SOS
Payload & validasi:
- `category` — wajib, salah satu `POLICE`, `MEDICAL`, `FIRE`.
- `latitude` — wajib, angka atau string numerik, -90..90.
- `longitude` — wajib, angka atau string numerik, -180..180.
- `message` — opsional, string atau `null`, maks 500 karakter (string kosong disimpan sebagai `null`).
- Validasi gagal: **422**. Koordinat dikembalikan sebagai **number**.

Aturan idempoten:
- **Belum ada SOS `ACTIVE`:** dibuat SOS baru (`status = ACTIVE`), respons **201**, dan notifikasi dikirim.
- **Sudah ada SOS `ACTIVE`:** SOS itu diperbarui (bukan dibuat baru), respons **200**. `latitude` dan `longitude` selalu diperbarui; `category` mengikuti request; `message` hanya berubah bila field dikirim. Notifikasi **tidak** dikirim ulang untuk pembaruan lokasi biasa; notifikasi baru dikirim hanya bila `category` berubah.
- Dua request hampir bersamaan dari user yang sama diserialkan di server (kunci per user), sehingga tidak terbentuk dua SOS aktif.

Rate limit khusus: maks **5 request per menit per user** (berdasarkan user, bukan IP); lebih dari itu **429**. Batas ini juga berlaku untuk pembaruan lokasi lewat `POST /api/sos`.

Efek samping (notifikasi `SOS_ALERT`, best-effort; kegagalan tidak menggagalkan SOS):
- Penerima: semua teman berstatus `ACCEPTED`, ditambah pengguna terdaftar yang `phoneNumber`-nya cocok dengan salah satu kontak darurat pengirim **dan** berakun terverifikasi (`isVerified = true`) dengan role `USER`. Penerima tidak duplikat dan **tidak termasuk pengirim**. Pencocokan lewat nomor tidak mengirim ke akun yang belum terverifikasi atau berole `ADMIN`, karena nomor telepon belum diverifikasi (lihat `PROGRESS.md`).
- Pencocokan nomor melalui normalisasi (`08…`, `628…`, dan `+628…` dianggap sama; lihat `utils/phone.js`).
- Judul `Peringatan SOS: <label>`; isi memuat nama pengirim, label kategori, tautan peta, dan `message` bila ada. `senderId` = pengirim.

Contoh respons sukses:
```json
{
  "status": "success",
  "success": true,
  "message": "SOS alert triggered successfully.",
  "data": {
    "alert": {
      "id": "...", "category": "MEDICAL", "status": "ACTIVE",
      "latitude": -6.2088, "longitude": 106.8456, "message": null,
      "createdAt": "2026-10-30T03:00:00.000Z", "resolvedAt": null
    },
    "emergencyContacts": [
      { "contactName": "...", "phoneNumber": "...", "priority": 1 }
    ],
    "shareText": "SOS ResQ: <nama> membutuhkan bantuan (Medis). Lokasi: https://maps.google.com/?q=-6.2088,106.8456"
  }
}
```
- `emergencyContacts`: kontak milik pengirim, urut `priority` naik. Dipakai FE bersama `shareText` untuk membuka intent SMS/WhatsApp ke kontak yang belum terdaftar.
- Label kategori di `shareText` dan notifikasi: `POLICE` = "Kejahatan/Pelecehan", `MEDICAL` = "Medis", `FIRE` = "Kebakaran". Bila `message` ada, `shareText` diakhiri ` Pesan: <message>`.
- Pesan sukses: `"SOS alert triggered successfully."` (201) atau `"Active SOS alert updated successfully."` (200).

### Panduan untuk FE
- **Kirim SOS sekali saat tombol ditekan.** Simpan `data.alert.id` dari respons untuk resolve/cancel nanti.
- **Pemanggilan ulang saat SOS masih aktif hanya memperbarui SOS yang sama** (lokasi, kategori, dan `message` bila dikirim), dengan respons **200**. Pemanggilan ulang dibatasi maks **5 per menit per user**; lebih dari itu **429**.
- **Jangan memakai `POST /api/sos` untuk pembaruan lokasi berkala** (mis. tiap 5-10 detik): batas 5 per menit akan terlampaui. Gunakan POST ulang hanya untuk koreksi sesekali, misalnya mengganti kategori atau menambah pesan.
- **Lokasi berkelanjutan memakai sesi berbagi lokasi** (`/api/sharing-sessions`), bukan SOS. SOS adalah peringatan sekali kirim dengan lokasi saat itu.
- Setelah bantuan datang atau SOS tertekan tanpa sengaja, panggil `PATCH /api/sos/:id/resolve` (`RESOLVED` atau `CANCELLED`). Cek SOS yang masih aktif (mis. setelah aplikasi dibuka ulang) dengan `GET /api/sos/active`.
- Notifikasi in-app hanya menjangkau teman `ACCEPTED` dan kontak darurat yang akunnya terdaftar dan terverifikasi. Untuk kontak lain, kirim `data.shareText` lewat intent SMS/WhatsApp ke nomor di `data.emergencyContacts`.

### GET `/active`
- **200**, `data` = objek SOS aktif (`id, category, status, latitude, longitude, message, createdAt, resolvedAt`), atau `null` bila tidak ada.

### GET `/`
- **200**, `data` = array SOS milik user (semua status), terbaru dulu, dengan `meta` paginasi. Tiap item berbentuk sama dengan `alert` di atas.

### PATCH `/:id/resolve`
- `status` — wajib, hanya `RESOLVED` (selesai) atau `CANCELLED` (salah tekan); selain itu **422**.
- Sukses: **200**, `data` = SOS yang diperbarui (`status` baru dan `resolvedAt` terisi).
- SOS tidak ada **atau** milik user lain: **404** (sama, tidak membocorkan keberadaan). SOS yang sudah tidak `ACTIVE`: **409**.

---

## Fasilitas — `/api/facilities` (GET user; tulis admin)

Fasilitas keselamatan publik untuk peta: kantor polisi, rumah sakit, klinik/puskesmas, pemadam kebakaran, halte bus, stasiun kereta.

| Method | Path | Auth | Status sukses | Keterangan |
| --- | --- | --- | --- | --- |
| GET | `/?lat=&lng=` | user | 200 | Fasilitas dalam radius, terdekat dulu; tiap item memuat `distanceKm` |
| GET | `/:id` | user | 200 | Detail satu fasilitas |
| POST | `/` | admin | 201 | Buat fasilitas |
| PUT | `/:id` | admin | 200 | Update parsial; minimal satu field |
| DELETE | `/:id` | admin | 200 | Hapus fasilitas |

### GET `/` — fasilitas terdekat
Query:
- `lat` — **wajib**, -90..90.
- `lng` — **wajib**, -180..180.
- `radiusKm` — opsional, > 0 dan ≤ 50 (default **5**).
- `type` — opsional, satu atau lebih dari `POLICE`, `HOSPITAL`, `CLINIC`, `FIRE_STATION`, `BUS_STOP`, `TRAIN_STATION`. Pisahkan dengan koma (`type=POLICE,HOSPITAL`); parameter berulang (`type=POLICE&type=HOSPITAL`) juga diterima. Duplikat dibuang. Tanpa `type` = semua jenis.
- `limit` — opsional, integer 1..100 (default **30**).
- Nilai tidak valid (termasuk `type` di luar daftar) → **422** dengan `errors` per field.

Perilaku:
- Hanya fasilitas dengan jarak ≤ `radiusKm` yang dikembalikan, diurut `distanceKm` naik (seri: `id`), maksimal `limit` item. Tidak ada paginasi `page`; respons memakai `sendSuccess` (tanpa `meta`).
- Jarak dihitung dengan rumus Haversine (radius bumi 6371 km) dalam kilometer. `distanceKm` pada respons berupa **number dengan 2 desimal**; filter dan urutan tetap memakai jarak presisi penuh. Implementasi: `$queryRaw` dengan bounding box di `WHERE` (memakai index `[latitude, longitude]`) dan Haversine di `SELECT`; semua nilai berupa parameter ter-bind.
- Hasil kosong → **200** dengan `data: []`.

Contoh respons:
```json
{
  "status": "success",
  "success": true,
  "message": "Facilities retrieved successfully.",
  "data": [
    {
      "id": "...",
      "name": "Stasiun Gambir",
      "type": "TRAIN_STATION",
      "address": "Jl. Medan Merdeka Timur, Gambir, Jakarta Pusat",
      "phone": null,
      "latitude": -6.1767,
      "longitude": 106.8306,
      "createdAt": "2026-11-12T03:00:00.000Z",
      "updatedAt": "2026-11-12T03:00:00.000Z",
      "distanceKm": 0.41
    }
  ]
}
```

### GET `/:id`
- **200**, `data` = objek fasilitas (bentuk sama seperti di atas, **tanpa** `distanceKm`). Koordinat berupa **number**.
- Tidak ada → **404** `"Facility not found."`.

`npm run seed` membaca fasilitas dari `prisma/seed/facilities.json` secara idempoten. File yang saat ini ada masih berisi 77 entri lama berkoordinat perkiraan; dataset OSM belum menggantikannya sampai manusia mengikuti prosedur fetch, check, verifikasi peta, reset khusus tabel `facility`, dan seed di `docs/DATA_SOURCES.md`. Data OSM diatribusikan kepada **© OpenStreetMap contributors** (ODbL).

### Operasi admin

`POST`, `PUT`, dan `DELETE` memerlukan `authenticate` + `isAdmin`; GET tetap untuk user terautentikasi. Body create wajib memuat `name` (maks 255), `type` (`POLICE`, `HOSPITAL`, `CLINIC`, `FIRE_STATION`, `BUS_STOP`, `TRAIN_STATION`), `latitude` (-90..90), dan `longitude` (-180..180). `address` nullable/opsional, `phone` nullable/opsional maks 30. PUT menerima field yang sama secara parsial dan minimal satu field. Koordinat boleh dikirim sebagai angka atau string numerik, dan pada respons selalu berupa number. Validasi gagal → **422**; fasilitas tidak ditemukan saat PUT/DELETE → **404**.

Contoh body create:
```json
{
  "name": "Klinik Contoh",
  "type": "CLINIC",
  "address": "Jl. Contoh",
  "phone": null,
  "latitude": -6.2,
  "longitude": 106.8
}
```

---

## Admin: SOS dan Statistik — `/api/admin`

Endpoint di bagian ini hanya dapat dipakai admin. Login tetap melalui `POST /api/auth/login`; FE menggunakan `data.user.role` untuk memilih tampilan admin, tetapi server selalu memeriksa Bearer access token dan role. Semua route memasang `authenticate` lalu `isAdmin`.

| Method | Path | Sukses | Keterangan |
| --- | --- | --- | --- |
| GET | `/api/admin/sos` | 200 | Daftar semua SOS, terbaru dulu; paginasi `page` dan `limit` |
| GET | `/api/admin/sos/:id` | 200 | Detail SOS, pemilik, dan kontak darurat pemilik |
| PATCH | `/api/admin/sos/:id/resolve` | 200 | Tandai SOS aktif sebagai `RESOLVED` atau `CANCELLED` |
| GET | `/api/admin/stats` | 200 | Ringkasan jumlah user, laporan, SOS, dan fasilitas |

Tanpa token atau token tidak valid → **401**. Token milik user biasa → **403**. Nilai filter/body tidak valid → **422**. SOS tidak ditemukan → **404**.

### GET `/api/admin/sos`

Query opsional:
- `status`: `ACTIVE`, `RESOLVED`, atau `CANCELLED`.
- `category`: `POLICE`, `MEDICAL`, atau `FIRE`.
- `page` dan `limit`: parameter paginasi standar (default 1 dan 10; limit maksimum 50).

Filter status dan kategori dapat dipakai bersamaan. Nilai status atau kategori di luar enum menghasilkan **422**. Respons memakai `meta` pagination. Setiap item berisi field SOS dengan koordinat numerik dan user terbatas pada `id`, `fullName`, `username`, serta `phoneNumber`; tidak ada password, hash, atau token.

### GET `/api/admin/sos/:id`

Selain field SOS dan user di atas, detail menyertakan `user.emergencyContacts` yang berisi `contactName`, `phoneNumber`, dan `priority`, diurutkan berdasarkan `priority` naik. SOS yang tidak ada menghasilkan **404**.

Contoh objek SOS pada daftar maupun detail:
```json
{
  "id": "<sos-id>",
  "category": "MEDICAL",
  "status": "ACTIVE",
  "latitude": -6.2,
  "longitude": 106.8,
  "message": null,
  "createdAt": "<timestamp>",
  "resolvedAt": null,
  "user": {
    "id": "<user-id>",
    "fullName": "Contoh Pengguna",
    "username": "contoh",
    "phoneNumber": "+628000000000"
  }
}
```

Pada detail, objek `user` juga memuat:
```json
"emergencyContacts": [
  { "contactName": "Kontak Contoh", "phoneNumber": "+628000000001", "priority": 1 }
]
```

### PATCH `/api/admin/sos/:id/resolve`

Body JSON opsional:
```json
{ "status": "RESOLVED" }
```

Jika `status` tidak dikirim, default-nya `RESOLVED`. Nilai yang diterima hanya `RESOLVED` atau `CANCELLED`; nilai lain menghasilkan **422**. Hanya SOS `ACTIVE` yang dapat diubah; SOS yang sudah selesai/dibatalkan menghasilkan **409**. Berhasil mengisi `resolvedAt` dan mengirim notifikasi `SYSTEM` best-effort kepada pemilik: “SOS Anda telah ditandai selesai oleh admin”. Kegagalan notifikasi tidak membatalkan perubahan status.

### GET `/api/admin/stats`

Mengembalikan satu objek statistik. User dihitung hanya dengan `role = USER`; verified juga hanya menghitung user biasa. `newLast7Days`, `reports.last24h`, `reports.last7Days`, dan `sos.last24h` dihitung dari `createdAt`. Setiap enum selalu muncul sebagai kunci dengan nilai `0` bila belum ada data.

Contoh bentuk respons (nilai contoh nol):
```json
{
  "status": "success",
  "success": true,
  "message": "Admin dashboard statistics retrieved successfully.",
  "data": {
    "users": { "total": 0, "verified": 0, "newLast7Days": 0 },
    "reports": {
      "total": 0, "last24h": 0, "last7Days": 0,
      "byStatus": { "SUBMITTED": 0, "IN_REVIEW": 0, "FORWARDED": 0, "RESOLVED": 0, "REJECTED": 0 },
      "byCategory": { "CRIME": 0, "ACCIDENT": 0, "FIRE": 0, "MEDICAL": 0, "DISASTER": 0, "SUSPICIOUS": 0, "OTHER": 0, "HARASSMENT": 0, "PUBLIC_FACILITY": 0, "STREETLIGHT_OUT": 0, "CCTV_BROKEN": 0 }
    },
    "sos": {
      "total": 0, "active": 0, "last24h": 0,
      "byStatus": { "ACTIVE": 0, "RESOLVED": 0, "CANCELLED": 0 },
      "byCategory": { "POLICE": 0, "MEDICAL": 0, "FIRE": 0 }
    },
    "facilities": {
      "total": 0,
      "byType": { "POLICE": 0, "HOSPITAL": 0, "CLINIC": 0, "FIRE_STATION": 0, "BUS_STOP": 0, "TRAIN_STATION": 0 }
    }
  }
}
```

## Admin: Laporan — `/api/admin/reports`

Semua route memakai `authenticate` lalu `isAdmin`. Tanpa token → **401**; user biasa → **403**. Moderasi admin selalu menampilkan identitas author, meskipun laporan memiliki `isAnonymous: true`; anonimitas hanya berlaku bagi pengguna lain. Objek `author` berisi `id`, `fullName`, `username`, dan `phoneNumber`.

| Method | Path | Status sukses | Keterangan |
| --- | --- | --- | --- |
| GET | `/api/admin/reports` | 200 | Semua laporan termasuk `REJECTED`; filter `status` dan `category`; paginasi, terbaru dulu |
| GET | `/api/admin/reports/:id` | 200 | Detail laporan lengkap dengan `media` |
| PATCH | `/api/admin/reports/:id/status` | 200 | Ubah status dan opsional `statusNote` |
| DELETE | `/api/admin/reports/:id` | 200 | Hapus laporan dan media |

Filter `status` menerima seluruh `ReportStatus` (`SUBMITTED`, `IN_REVIEW`, `FORWARDED`, `RESOLVED`, `REJECTED`); `category` menerima seluruh `IncidentCategory`. Nilai enum tidak valid → **422**. Pagination memakai `page`/`limit` dan `meta` standar. Detail/status/hapus untuk id yang tidak ada → **404**.

Body PATCH:
```json
{ "status": "IN_REVIEW", "statusNote": "Sedang diverifikasi." }
```

`status` wajib berupa `ReportStatus`. `statusNote` opsional, string maks 500 karakter atau `null`; bila tidak dikirim nilainya tidak diubah. Koordinat dalam respons berupa number. Jika status berubah, pemilik mendapat notifikasi `REPORT` best-effort yang memuat label Bahasa Indonesia untuk status baru dan catatan bila ada. Jika status tidak berubah, notifikasi tidak dikirim.

Contoh item respons admin:
```json
{
  "id": "<report-id>",
  "category": "MEDICAL",
  "title": "Laporan contoh",
  "description": null,
  "latitude": -6.2,
  "longitude": 106.8,
  "status": "IN_REVIEW",
  "statusNote": "Sedang diverifikasi.",
  "isAnonymous": true,
  "createdAt": "<timestamp>",
  "updatedAt": "<timestamp>",
  "author": {
    "id": "<user-id>",
    "fullName": "Contoh Pengguna",
    "username": "contoh",
    "phoneNumber": "+628000000000"
  },
  "media": []
}
```

DELETE memakai layanan hapus laporan dan media yang sudah ada: aset Cloudinary dihapus best-effort melalui layanan media, record media lalu laporan dihapus. Kegagalan penghapusan aset eksternal tidak menggagalkan penghapusan record.

## Admin: User — `/api/admin/users`

`GET /api/admin/users` hanya untuk admin (`authenticate` + `isAdmin`) dan bersifat read-only. Filter opsional `q` mencari `username`, `fullName`, atau `email` secara case-insensitive; `role` menerima `USER` atau `ADMIN`. Daftar dipaginasi dengan `page`/`limit` dan metadata standar. Item hanya berisi `id`, `fullName`, `username`, `email`, `phoneNumber`, `role`, `isVerified`, dan `createdAt`; tidak pernah menyertakan password, hash, atau token.

Contoh item:
```json
{
  "id": "<user-id>",
  "fullName": "Contoh Pengguna",
  "username": "contoh",
  "email": "contoh@example.test",
  "phoneNumber": "+628000000000",
  "role": "USER",
  "isVerified": true,
  "createdAt": "<timestamp>"
}
```

## Pengujian otomatis — T13

`cd backend && npm test` memakai runner bawaan Node.js. Cakupan yang ada meliputi auth, laporan, like/komentar, SOS, dan pemeriksaan OpenAPI. Prisma di-mock untuk tes service sehingga bagian tersebut tidak memerlukan koneksi database. Tes OpenAPI memuat `app.js` dan memerlukan dependency `swagger-ui-express` yang tercantum di `package.json`; di giliran sinkronisasi dokumentasi, suite belum dapat berjalan seluruhnya karena dependency itu tidak terpasang di `node_modules` (19 tes lulus, satu berkas gagal dimuat).

## Dokumentasi Interaktif — Swagger / OpenAPI (T16)

| Method | Path | Auth | Status | Keterangan |
| --- | --- | --- | --- | --- |
| GET | `/api-docs` | — | 301 → 200 | Redirect ke `/api-docs/`; halaman Swagger UI interaktif tersedia di path bertanda garis miring |
| GET | `/api-docs.json` | — | 200 | Spesifikasi OpenAPI 3.0 mentah (JSON) |

CSP helmet hanya dilonggarkan pada path `/api-docs*` (style inline dan gambar `data:` untuk Swagger UI); route `/api/*` dan `/reset-password` tidak berubah. Saat menambah atau mengubah endpoint, perbarui juga `src/docs/openapi.js`; `npm test` gagal bila ada route yang belum tercantum.
