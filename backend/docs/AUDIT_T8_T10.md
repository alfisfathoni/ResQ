# Audit T8, T9, T10

- **Tanggal audit:** 2026-11-27
- **Branch:** `backend/main` (= `origin/backend/main`)
- **Commit HEAD:** `933b64a` (Merge PR #27 feat/T10-facilities)
- **Rentang commit diaudit:** `048e4ca..933b64a` (setelah merge T7 `048e4ca` sampai HEAD)
- **Metode:** read-only. Verifikasi dinamis: `node --check` seluruh file JS yang berubah, server lokal + smoke test 401 tanpa token, uji rumus Haversine read-only pada koordinat literal, skrip analisis `facilities.json` (baca saja). Tidak ada tulis DB, tidak ada seed, tidak ada data dibuat.

Catatan pemetaan giliran (dari `git log`):

| Giliran | Commit kerja | Merge |
|---|---|---|
| T7 (SOS, R-1.3) | `e88f105` | `048e4ca` (batas awal) |
| T8 (feed laporan, R-1.4) | `e9845a6` | `e906198` |
| T9 (lokasi live, R-1.2) | `bdc77dd` | `0c56713` |
| T10 (fasilitas, R-2.1) | `b2b4b95` | `933b64a` (HEAD) |

Penentuan T7 jelas dari pesan commit; tidak ada ambiguitas.

---

## 0. Ringkasan Eksekutif

**Verdict per giliran:**

- **T8 (Feed Laporan): 🟡 Sebagian (~80%).** Routing, filter, validasi, privasi anonim, dan jarak di-DB sudah benar dan rapi. **Satu kegagalan spesifikasi penting:** laporan `REJECTED` **tidak** dikecualikan dari feed publik maupun dari `GET /:id`, dan `?status=REJECTED` diterima pada feed. Spesifikasi mewajibkan REJECTED hanya terlihat pemilik.
- **T9 (Lokasi Live + Safe Companion): 🟡 Sebagian (~90%).** Endpoint, kedaluwarsa lazy, kunci per-owner, dan model privasi sesi solid dan hati-hati. **Deviasi spesifikasi:** rate limiter `PUT /api/location` (30/menit per user, `LOCATION_RATE_LIMIT_MAX`) **tidak dibuat** — kode & dokumen sepakat tidak ada limiter, jadi konsisten secara internal tetapi melanggar butir spesifikasi audit ini.
- **T10 (Fasilitas Terdekat): ✅ Sesuai (~90%).** Endpoint, SQL bounding box + Haversine (rumus terbukti benar), validasi, dan seed idempoten benar. Deviasi kecil: `distanceKm` tidak dibulatkan ke 2 desimal (spesifikasi minta 2 desimal). Skrip `scripts/fetch-facilities-osm.js` dan script `fetch:facilities` **tidak ada** — tetapi PROGRESS.md menyatakan data disusun manual (bukan OSM), jadi ini sengaja dan terdokumentasi.

**Persentase kesesuaian** dihitung sebagai (butir spesifikasi lolos) / (total butir spesifikasi yang diperiksa) per giliran; butir tak terverifikasi dinilai setengah. Angka adalah perkiraan terkalibrasi, bukan hitungan mesin.

**5 temuan terpenting:**

1. **[Tinggi] Laporan REJECTED bocor ke feed & detail publik.** Tidak ada pengecualian REJECTED di `getFeed`/`getReportById`; `?status=REJECTED` diterima. Spesifikasi dilanggar. Dampak nyata tertunda karena belum ada moderasi admin (roadmap 2.3) yang bisa men-set REJECTED, tetapi menjadi kebocoran privasi aktif begitu moderasi ada. (bukti: `src/services/report.service.js:244-290`, `src/validations/report.validation.js:21`)
2. **[Sedang] Rate limiter `PUT /api/location` tidak ada.** Spesifikasi minta 30/menit per user via `LOCATION_RATE_LIMIT_MAX`. Tidak ada di `rate-limit.middleware.js`, `location.routes.js`, `.env.example`, `env.js`. Dibatasi sebagian oleh syarat "harus ada sesi aktif". (bukti: `src/routes/location.routes.js:16`)
3. **[Sedang] `distanceKm` fasilitas tidak dibulatkan 2 desimal.** Spesifikasi minta 2 desimal; kode mengembalikan `Number(distanceKm)` presisi penuh. (bukti: `src/services/facility.service.js:44-48`)
4. **[Rendah/pra-ada] Profil sendiri mengekspos `lastLatitude`/`lastLongitude`.** `PUBLIC_USER_SELECT` menyertakan koordinat; `GET /api/auth/profile` dan respons login mengembalikan lokasi pemilik sendiri meski tanpa sesi aktif. Bukan kebocoran antar-pengguna. **Pra-ada (T1), di luar rentang audit**, tetapi mengurangi model privasi T9. (bukti: `src/services/auth.service.js:29,38-39`)
5. **[Rendah/terdokumentasi] Postman belum diperbarui untuk T8/T9/T10.** Tidak ada folder Location/Facilities, tidak ada request `/mine`, `/:id/location`. PROGRESS.md menyatakan ini dijadwalkan roadmap 1.5 — gap terdokumentasi, bukan senyap.

---

## 1. Lingkup Perubahan (Langkah 0 & Bagian A)

### Bagian A — pemeriksaan lintas-giliran

| Butir | Status | Bukti |
|---|---|---|
| Skema `schema.prisma` / `migrations/` berubah? | ✅ **Tidak** | `git diff --stat 048e4ca..933b64a -- prisma/schema.prisma prisma/migrations` kosong. Final dari T1. |
| `package.json` / `package-lock.json` berubah? | ✅ **Tidak** | diff kosong pada kedua file. Tidak ada library baru. |
| Scope creep ke `auth`/`sos`/`notification.service`/`response.js`/`rate-limit`/middleware? | ✅ Tidak | `git diff --stat` menunjukkan `auth.service.js`, `user.service.js`, `notification.service.js`, `friendship.service.js`, `middleware/`, `utils/response.js` **tidak berubah**. `app.js` hanya menambah 2 mount route (location, facility). `report.service.js` diubah T10 hanya untuk memindah helper geo ke `utils/geo.js`. |
| SQL mentah | ✅ Aman | Lihat tabel di bawah. |
| Rahasia di diff / `.gitignore` / `.env.example` | ✅ Aman | `.env.example` hanya nama variabel. `.gitignore` tidak berubah di rentang. Tidak ada nilai rahasia di diff. |
| Env var vs `.env.example`/`env.js` | 🟡 | Semua `process.env.*` di `src/` terdokumentasi **kecuali** `LOCATION_RATE_LIMIT_MAX` yang spesifikasi harapkan — tetapi variabel itu memang tidak dipakai kode (limiter tidak ada), jadi konsisten. Tidak ada env var terpakai yang tak terdokumentasi. |
| Regresi endpoint lama | ✅ Tidak terdeteksi | Service lama tidak berubah; `GET /api/reports` berubah makna (dulu "milik sendiri", kini "feed publik") — ini **perubahan sengaja T8**, terdokumentasi di API_REFERENCE & CONVENTIONS; perilaku lama dipindah ke `/mine`. |

### SQL mentah — seluruh pemakaian

| Lokasi | Jenis | Aman? |
|---|---|---|
| `src/config/db.js:12` | `$queryRaw` (`SELECT 1` health check) | ✅ tanpa input |
| `src/services/sos.service.js:236` | `$executeRaw` advisory lock `hashtext(${...})` | ✅ ter-bind (di luar rentang; T7) |
| `src/services/sharing-session.service.js:159` | `$executeRaw` advisory lock `hashtext(${...})` | ✅ ter-bind |
| `src/services/report.service.js:180,186` | `$queryRaw` feed jarak | ✅ semua nilai `Prisma.sql`/tagged template; bounding box, kategori/status/since via `CAST(${x} AS enum)`, radius/limit/offset ter-bind |
| `src/services/facility.service.js:73` | `$queryRaw` pencarian terdekat | ✅ `type` disisipkan sebagai `Prisma.join(types.map(t => Prisma.sql\`CAST(${t} AS "facility_type")\`))` — tiap elemen ter-bind, bukan penyambungan string |

Tidak ditemukan `$queryRawUnsafe` di mana pun. Nilai enum (`category`, `status`, `type`) disisipkan lewat `CAST(${param} AS enum)` dengan parameter ter-bind, bukan concatenation.

---

## 2. Audit T8 — Feed Publik Laporan (R-1.4)

### Endpoint & routing

| Butir | Status | Bukti |
|---|---|---|
| `GET /api/reports` = feed publik, terbaru dulu, paginated + meta | ✅ | `report.controller.js:44-70` (`sendPaginated` + `buildPaginationMeta`); `report.service.js:getFeed` `orderBy [{createdAt desc},{id asc}]` |
| `GET /api/reports/mine` = milik sendiri, paginated | ✅ | `report.controller.js:listMine`; `service.getMyReports` `where {userId}` |
| `GET /:id` terbuka semua user auth | ✅ (tetapi lihat REJECTED di bawah) | `service.getReportById` tanpa filter owner |
| Route literal `/mine` sebelum `/:id` | ✅ | `report.routes.js:17-18` (`/mine` baris sebelum `/:id`) |
| PUT/DELETE hanya pemilik; selain itu 404 | ✅ | `service.updateReport`/`deleteReport`: `if (!existing || existing.userId !== userId) 404` |
| Endpoint media tetap hanya pemilik | ✅ | `report-media.*` tidak berubah di rentang (tidak ada di `git diff --stat`) |

### Filter & validasi

| Butir | Status | Bukti |
|---|---|---|
| Filter `category`, `status`, `days` (1-365), jarak `lat`+`lng`+`radiusKm` (def 5, maks 50) | ✅ | `report.validation.js:validateFeedQuery` |
| `lat`/`lng` berpasangan, jika tidak → 422 | ✅ | `validation.js` `errors.location = "lat and lng must be provided together."` |
| Param tidak valid → 422 dengan errors per field | ✅ | controller `list` kirim 422; validator isi `errors.{field}` |
| `status` feed hanya SUBMITTED/IN_REVIEW/FORWARDED/RESOLVED | ❌ | `REPORT_STATUSES` **menyertakan `REJECTED`** (`report.validation.js:21`), jadi `?status=REJECTED` lolos validasi |
| Laporan REJECTED tidak muncul di feed | ❌ | `getFeed` tidak punya filter dasar yang mengecualikan REJECTED (`report.service.js:244-290`); tanpa filter status, semua status (termasuk REJECTED) muncul |
| REJECTED di `GET /:id` hanya pemilik (selain itu 404) | ❌ | `getReportById` mengembalikan laporan apa pun ke user auth mana pun tanpa cek owner/status |
| REJECTED tetap muncul di `/mine` | ✅ (implisit) | `/mine` filter hanya `userId`, tanpa filter status |
| `POST` terima `isAnonymous` boolean default false | ✅ | `validateCreateReport` `parseBoolean`; service `isAnonymous ?? false` |
| `POST` terima SEMUA IncidentCategory termasuk HARASSMENT, PUBLIC_FACILITY | ✅ | `INCIDENT_CATEGORIES` berisi 9 nilai termasuk keduanya (`report.validation.js:10-20`) — daftar **tidak** usang |
| `status` klien diabaikan (selalu SUBMITTED) | ✅ (lebih ketat) | `POST` dengan `status` → **422** (bukan sekadar diabaikan); service set `status: "SUBMITTED"` eksplisit |
| `PUT` tidak bisa ubah `status`/`statusNote` | ✅ | validator tolak `status` (422); service strip `{status, statusNote, userId}` defensif |

> **Catatan konteks REJECTED:** status hanya berubah menjadi REJECTED lewat moderasi admin (roadmap 2.3) yang **belum dibangun**. Jadi saat ini belum ada laporan yang bisa berstatus REJECTED, sehingga dampak praktis sekarang = nol. Namun spesifikasi tetap dilanggar dan ini menjadi kebocoran aktif begitu moderasi dirilis. Perbaikan sebaiknya dilakukan sekarang.

### Bentuk respons & privasi

| Butir | Status | Bukti |
|---|---|---|
| Item feed: koordinat number, status, isAnonymous, author, thumbnail (media pertama by createdAt / null), likeCount, commentCount, likedByMe, isMine, distanceKm (bila jarak aktif) | 🟡 | `toPublicReport` + `serializeReport` + `PUBLIC_REPORT_SELECT` (media `orderBy createdAt asc, take 1`). **`isMine` TIDAK DIKEMBALIKAN** — field ini tidak ada di output `toPublicReport` (`report.service.js:85-105`). `likeCount/commentCount/likedByMe` placeholder (0/0/false). `distanceKm` hanya saat filter jarak. |
| `author` null bila anonim kecuali pemilik/ADMIN | 🟡 | `hideAuthor = isAnonymous && !isOwner` menyembunyikan `author` **dan** `userId` untuk non-pemilik. **ADMIN tidak diperlakukan khusus**: admin yang membaca laporan anonim orang lain tetap melihat `author: null`. Spesifikasi menyebut "pemilik atau ADMIN". Dinilai 🟡 (lebih privat, tapi menyimpang dari spesifikasi). |
| Tidak ada email/telepon/role/lokasi user di respons | ✅ | `AUTHOR_FIELDS = {id, username, fullName, profilePicture}` saja (`report.service.js:32-37`) |

### Implementasi jarak

- ✅ Filter jarak **di database** via `$queryRaw` (`findNearbyReportIds`): bounding box di `WHERE` memakai index `[latitude, longitude]`, Haversine di subquery `SELECT`, disaring `distance_km <= radius`, `ORDER BY`, `LIMIT/OFFSET`. (`report.service.js:150-205`)
- ✅ Alur dua-tahap: SQL ambil `id` + `distanceKm` terurut & terpaginasi → `findMany({where:{id:{in:...}}})` muat detail → di-`Map` dan **dirakit ulang mengikuti urutan SQL** (`rows.filter(...).map(...)`), baris yang terhapus di antara dua query dilewati. `total` dari `COUNT(*)` subquery yang sama → konsisten dengan hasil. (`report.service.js:263-280`)
- ✅ Rumus Haversine benar: `EARTH_RADIUS_KM = 6371`, `RADIANS()`, `LEAST(1, ...)` menjaga `ASIN`. **Diuji read-only**: Monas→Bundaran HI = 2.07 km (≈2.0), Monas→Gambir = 0.40 km (≈0.45), titik sama = 0.00 km. (`utils/geo.js:haversineKmSql`)
- ✅ Bounding box: `dLat = radiusKm/111.32`, `dLng = radiusKm/(111.32*cos(lat))`, drop bujur dekat kutub (`cosLat < 1e-6`) atau saat melewati ±180. Logika lintang-bujur benar. (`utils/geo.js:boundingBox`)
- ✅ Tidak ada N+1: satu query SQL + satu `findMany` + satu `COUNT`. `include` dibatasi (`take:1` media). Jumlah via `COUNT(*)`, bukan memuat semua baris.

### Konvensi & dokumen

| Butir | Status | Bukti |
|---|---|---|
| CONVENTIONS.md memuat aturan kepemilikan baru | ✅ | `CONVENTIONS.md:50-54,66` ("Pengecualian laporan insiden R-1.4", GET publik, PUT/DELETE pemilik) |
| API_REFERENCE.md sesuai | 🟡 | Sebagian besar benar; **tidak** menyebut pengecualian REJECTED dari feed (karena kode memang tidak melakukannya). Konsisten dgn kode, menyimpang dari spesifikasi. |
| PROGRESS.md memuat R-1.4 | ✅ | `PROGRESS.md:53,91` |
| Postman folder Reports sesuai | 🟡 | Folder Reports ada, tetapi **tanpa request `GET /mine`**; "List Reports" kini feed publik. Gap terdokumentasi (roadmap 1.5). |

---

## 3. Audit T9 — Lokasi Live & Safe Companion (R-1.2)

### Endpoint

| Butir | Status | Bukti |
|---|---|---|
| `PUT /api/location` perbarui lastLat/lastLng/locationUpdatedAt; 409 tanpa sesi owner aktif; validasi rentang | ✅ | `location.service.js:updateLocation` (409 bila `activeCount===0`); `location.validation.js` rentang -90..90/-180..180 |
| `POST /sharing-sessions`: viewerIds subset teman ACCEPTED tanpa duplikat; bukan teman → 422 `errors.viewerIds`; default semua teman; 400 bila tanpa teman | ✅ | `startSession` (`invalid.length>0` → 422 viewerIds; `friendIds.length===0` → 400); validator dedup `[...new Set(...)]` |
| `durationMinutes` 1-720 default 120 → `expiresAt` semua baris | ✅ | validator 1..720; service `expiresAt = start + durationMinutes*60000` untuk tiap baris |
| `destination` lat+lng berpasangan, name opsional | ✅ | `validateCoordinates` prefix `destination.`; name opsional |
| Satu sesi aktif per owner | ✅ | `startSession` `activeCount>0` → 409, di bawah advisory lock |
| Notifikasi SHARE_SESSION hanya ke viewer terpilih | ✅ | `createNotifications(selectedIds.map(...))` |
| `GET /active`: baris viewer memuat ownerLocation; baris owner tidak memuat lokasi orang lain; paginasi T2 | ✅ | `SESSION_FIELDS_WITH_OWNER_LOCATION`; `serializeSession` set `ownerLocation` hanya bila `row.viewerId === forUserId`; paginasi via `skip/take` |
| `GET /:id/location`: hanya viewer; selain itu (owner/orang lain/id tak ada) 404; stop/kedaluwarsa 409 | ✅ | `getSessionLocation`: `!session || viewerId!==userId` → 404; `!isActive` → 409 |
| `PATCH /:id/stop`: owner; nonaktifkan grup; `arrived:true` → SHARE_ARRIVED best-effort; lokasi owner di-null | ✅ | `stopSession`: non-owner → 404; `updateMany` grup `startedAt`; `clearOwnerLocations`; `arrived` → notifikasi |

### Kedaluwarsa lazy

Helper: `expireStaleSessions(scope)` (`sharing-session.service.js`). **Dipanggil di:**

| Titik panggil | Ada? | Bukti |
|---|---|---|
| start sesi | ✅ | `startSession` → `expireStaleSessions({ownerId})` |
| `GET /active` | ✅ | `getActiveSessions` → `expireStaleSessions(participant)` |
| detail `GET /:id` | ✅ | lewat `findSessionFresh` (dipakai `getSessionById`) |
| `GET /:id/location` | ✅ | lewat `findSessionFresh` (dipakai `getSessionLocation`) |
| `PUT /location` | ✅ | `updateLocation` → `expireStaleSessions({ownerId})` |
| stop | ✅ | lewat `findSessionFresh` (dipakai `stopSession`) |

Tidak ada titik yang terlewat. Kedaluwarsa menonaktifkan **per-owner** (bukan per-baris) sehingga seluruh grup sesi konsisten; `clearOwnerLocations` hanya mengosongkan lokasi owner yang **tidak** punya sesi aktif tersisa (`ownedSharingSessions: { none: { isActive: true } }`), tidak menyentuh sesi orang lain. ✅

**Race condition:** start/stop/location write satu owner diserialkan oleh advisory lock per-owner (`withOwnerLock` → `pg_advisory_xact_lock(hashtext('sharing:'+ownerId))`). Stop vs kedaluwarsa: stop memakai `updateMany` kondisional (`count===0` → 409), aman. Dua `PUT /location` bersamaan: diserialkan lock, aman. ✅

### Privasi lokasi (sapuan)

| Lokasi kode | Kembalikan field lokasi? | Aman? |
|---|---|---|
| `location.service.js:updateLocation` (respons `PUT /location`) | Ya (lokasi milik pemanggil sendiri) | ✅ milik sendiri |
| `sharing-session.service.js serializeSession` (`/active`, `/:id`) | Hanya `ownerLocation` pada baris di mana pemanggil = viewer; field mentah owner di-strip dari `owner` | ✅ |
| `getSessionLocation` (`/:id/location`) | `ownerLocation`, hanya untuk viewer sesi aktif | ✅ |
| `auth.service.js PUBLIC_USER_SELECT` (login, `GET /auth/profile`, update profile) | **Ya: `lastLatitude`, `lastLongitude`** (bukan `locationUpdatedAt`) | 🟡 **hanya milik sendiri** — bukan kebocoran antar-pengguna, tapi melanggar "lokasi hanya dibaca viewer sesi aktif". Pra-ada T1, di luar rentang. |
| `user.service.js PUBLIC_USER_FIELDS` (`/users/:id`, search, `/users/:id/friends`) | Tidak (`{id, fullName, username, profilePicture, createdAt}`) | ✅ |
| `friendship.service.js USER_PREVIEW` | Tidak | ✅ |
| `notification.service.js SENDER_PREVIEW` | Tidak (perlu dibaca; tidak memuat field lokasi) | ✅ |

- ✅ Lokasi hanya dibaca viewer sesi aktif lewat `/:id/location` & `ownerLocation` (kecuali ekspos profil-sendiri di atas).
- ✅ `PUT /location` tidak menyimpan lokasi tanpa sesi aktif (409 bila tidak ada).
- **Lokasi lama tertinggal setelah sesi berakhir?** Mungkin, dalam skenario: sesi kedaluwarsa tetapi **tidak ada** yang memicu helper (tidak ada `GET`, `PUT`, atau stop setelah `expiresAt`). Baris tetap `isActive=true` di DB dan `lastLatitude/lastLongitude` tetap terisi sampai pemicu berikutnya. **Dampak:** viewer tidak bisa membacanya (setiap pembacaan memicu helper lebih dulu → 409/di-null-kan), jadi tidak ada kebocoran lewat API. Namun koordinat basi tetap tersimpan di baris `User` sampai ada aktivitas. Risiko **Rendah** (data-at-rest, tak terbaca via API). Tanpa cron ini adalah trade-off desain yang disadari (terdokumentasi di komentar service).

### Rate limit & dokumen

| Butir | Status | Bukti |
|---|---|---|
| Limiter `PUT /location` kunci `req.user.id`, def 30/menit, `LOCATION_RATE_LIMIT_MAX` | ❌ **TIDAK DITEMUKAN** | Tidak ada limiter di `location.routes.js:16` (hanya `authenticate` + `update`); tidak ada `locationLimiter` di `rate-limit.middleware.js`; `LOCATION_RATE_LIMIT_MAX` tak ada di `.env.example`/`env.js`. **API_REFERENCE.md:429 menyatakan eksplisit "tidak memakai rate limit khusus"** → kode & dokumen konsisten, tetapi melanggar butir spesifikasi audit ini. |
| 429 memakai `sendError` | ⚪ T/A | limiter tidak ada |
| API_REFERENCE (Sesi & Lokasi), PROGRESS R-1.2, PROJECT_OVERVIEW, Postman | 🟡 | API_REFERENCE & PROGRESS akurat terhadap kode. **Postman: tidak ada folder Location, tidak ada request `/:id/location`** (gap terdokumentasi, roadmap 1.5). |

---

## 4. Audit T10 — Fasilitas Terdekat (R-2.1)

### Endpoint

| Butir | Status | Bukti |
|---|---|---|
| `GET /facilities`: lat+lng wajib; radiusKm def5/maks50; type koma/divalidasi FacilityType; limit def30/maks100; invalid → 422 | ✅ | `facility.validation.js:validateNearbyQuery` (lat/lng wajib; `type` split koma + `[...new Set]`; limit 1..100) |
| Hasil terurut terdekat, `distanceKm` (2 desimal), koordinat number | 🟡 | `ORDER BY distanceKm ASC, id ASC` ✅; koordinat number ✅; **`distanceKm` TIDAK dibulatkan 2 desimal** — `serializeFacility` memakai `Number(distanceKm)` presisi penuh (`facility.service.js:44-48`) |
| `GET /facilities/:id`; tidak ada → 404; semua butuh auth | ✅ | `getFacilityById` 404; `facility.routes.js` `router.use(authenticate)` |
| CRUD admin bukan bagian giliran ini | ✅ | Hanya 2 route GET; komentar menyebut CRUD admin roadmap 2.3 |
| SQL bounding box + Haversine, param ter-bind (khususnya type), ORDER BY jarak, LIMIT | ✅ | `facility.service.js:73-100`; `type` via `Prisma.join(... CAST(${t} AS "facility_type"))` |
| Uji rumus jarak read-only pada koordinat literal Jakarta | ✅ | Monas→Bundaran HI 2.07 km (≈2.0); Monas→Gambir 0.40 km (≈0.45); titik sama 0.00 km (lampiran) |

### Seed & data

| Butir | Status | Bukti |
|---|---|---|
| `seed.js` fasilitas idempoten & hanya menambah (match name+type), tanpa hapus, validasi entri | ✅ | `seedFacilities`: cari existing by `{name,type}`, `createMany` hanya yang hilang; `loadFacilities` validasi tipe/koordinat/bounds/duplikat; tidak ada delete di seluruh file |
| Bagian lama (admin, panduan, demo) tidak rusak/berubah perilaku | ✅ | `seedAdmin`/`seedGuides`/`seedDemoUsers` tidak diubah logikanya (hanya penambahan blok facilities); diff T10 pada `seed.js` bersifat aditif |
| `scripts/fetch-facilities-osm.js` | ❌ **TIDAK DITEMUKAN** | Direktori `scripts/` tidak ada. **Terdokumentasi**: PROGRESS.md:125 — data "disusun manual, bukan hasil survei atau ekspor OSM". Jadi skrip OSM memang tidak dibuat (bukan kelalaian). |
| `facilities.json` status | ✅ terisi (77 entri) | lihat analisis di bawah |
| Atribusi OSM di dokumen/README; script `fetch:facilities` di package.json | ❌/N-A | Tidak ada atribusi OSM & tidak ada script `fetch:facilities`. **Sesuai**, karena data bukan dari OSM (roadmap hanya wajibkan atribusi *bila* memakai OSM). |
| API_REFERENCE (Fasilitas), PROGRESS R-2.1, PROJECT_OVERVIEW, Postman | 🟡 | API_REFERENCE & PROGRESS akurat. **API_REFERENCE:545 menyebut "diurut distanceKm"** tapi tidak menjanjikan 2 desimal secara eksplisit. **Postman: tidak ada folder Facilities** (gap terdokumentasi). |

### Analisis kualitas `facilities.json` (read-only)

- **Total:** 77 entri. Per tipe: HOSPITAL 17, CLINIC 10, POLICE 12, FIRE_STATION 10, TRAIN_STATION 16, BUS_STOP 12.
- Entri tanpa nama/nama kosong: **0**.
- Tipe tidak valid: **0** (semua ∈ FacilityType).
- Koordinat di luar rentang valid: **0**. Di luar bounding box Jabodetabek seed (`lat -6.8..-5.9`, `lng 106.3..107.3`): **0**.
- Duplikat name+type: **0**. Titik berdekatan < 30 m: **0**.
- Presisi koordinat: 4 desimal pada 52 entri, 3 desimal pada 25 entri. 5 entri dengan ≤2 desimal pada salah satu sumbu (mis. `Stasiun Manggarai -6.21`). Tidak ada koordinat sangat bulat seperti `-6.2000`.
- `phone`: **semua null** (sengaja, agar tak ada nomor salah — terdokumentasi PROGRESS.md:125). `address`: semua terisi (beberapa hanya sampai kecamatan/kota).
- **Apakah dikarang?** Nama institusi tampak **nyata dan spesifik** (RSUPN Cipto Mangunkusumo, Polda Metro Jaya, Stasiun Gambir, dll.), tersebar wajar di Jabodetabek, presisi 3-4 desimal konsisten dengan koordinat perkiraan manual. **Tidak menunjukkan pola fabrikasi.** PROGRESS.md sendiri menandai koordinat sebagai **perkiraan** yang perlu verifikasi manusia sebelum produksi. **Kebenaran lokasi tiap titik tidak diverifikasi di audit ini** (butuh verifikasi manusia).

---

## 5. Sinkronisasi Dokumentasi & Postman

### Tabel route dari kode (modul T8-T10 + konteks)

| Method | Path | Middleware | Controller |
|---|---|---|---|
| GET | `/api/reports` | authenticate | report.list (feed publik) |
| POST | `/api/reports` | authenticate | report.create |
| GET | `/api/reports/mine` | authenticate | report.listMine |
| GET | `/api/reports/:id` | authenticate | report.detail |
| PUT | `/api/reports/:id` | authenticate | report.update |
| DELETE | `/api/reports/:id` | authenticate | report.remove |
| PUT | `/api/location` | authenticate | location.update |
| POST | `/api/sharing-sessions` | authenticate | sharingSession.create |
| GET | `/api/sharing-sessions/active` | authenticate | sharingSession.listActive |
| GET | `/api/sharing-sessions/:id` | authenticate | sharingSession.detail |
| GET | `/api/sharing-sessions/:id/location` | authenticate | sharingSession.location |
| PATCH | `/api/sharing-sessions/:id/stop` | authenticate | sharingSession.stop |
| GET | `/api/facilities` | authenticate | facility.listNearby |
| GET | `/api/facilities/:id` | authenticate | facility.detail |

Catatan: `app.js` juga memount `/api/reports/:reportId/media` (report-media, tak berubah di rentang).

### Perbandingan vs dokumen/Postman

- **API_REFERENCE.md:** seluruh route di atas terdokumentasi. Ketidaksesuaian kecil: tidak mendokumentasikan pengecualian REJECTED (karena kode tak melakukannya), dan tidak menjanjikan `distanceKm` 2 desimal.
- **Postman:** route di kode **tidak ada di Postman**: `GET /api/reports/mine`, `PUT /api/location`, seluruh `/api/facilities*`, dan `GET /api/sharing-sessions/:id/location`. Folder yang ada: Reports (tanpa /mine), Sharing Sessions (tanpa /location). Folder Location & Facilities tidak ada. PROGRESS.md:126 menyatakan Postman dijadwalkan roadmap 1.5 → **gap terdokumentasi**.
- Tidak ada route di dokumen/Postman yang **tidak ada** di kode.

### README / PROJECT_OVERVIEW / PROGRESS

- `README.md` diubah T10 (atribusi/daftar), perubahan minor; tidak ada klaim yang bertentangan dengan kode yang ditemukan.
- `PROGRESS.md`: R-1.4, R-1.2, R-2.1 tercatat (baris 53-54, 70-71, 91) dengan klaim yang **secara umum sesuai kode**. Klaim feed (baris 91) menyebut filter status tanpa menyinggung pengecualian REJECTED — konsisten dengan (ketiadaan) perilaku kode.
- `PROJECT_OVERVIEW.md`: daftar modul menyertakan Facility (baca) & Lokasi Live; akurat.

---

## 6. Temuan Keamanan & Kualitas

- **[Tinggi] Kebocoran laporan REJECTED di feed/detail publik.** `getFeed` & `getReportById` tidak mengecualikan REJECTED; `?status=REJECTED` diterima. Begitu moderasi admin (2.3) men-set REJECTED, laporan tertolak akan tampil ke semua user auth. (bukti: `src/services/report.service.js:244-290,296-310`, `src/validations/report.validation.js:21`)
- **[Sedang] Tidak ada rate limit pada `PUT /api/location`.** User dengan sesi aktif dapat mengirim pembaruan lokasi tanpa batas (spam write ke DB). Spesifikasi minta 30/menit per user. Mitigasi parsial: wajib sesi aktif. (bukti: `src/routes/location.routes.js:16`)
- **[Sedang] `distanceKm` fasilitas presisi penuh (bukan 2 desimal).** Deviasi kontrak API; bukan risiko keamanan. (bukti: `src/services/facility.service.js:44-48`)
- **[Rendah] `author` anonim tidak dibuka untuk ADMIN.** `toPublicReport` hanya mengecualikan pemilik, bukan ADMIN. Lebih privat dari spesifikasi, tetapi bisa menghambat moderasi. (bukti: `src/services/report.service.js:88-96`)
- **[Rendah] `isMine` tidak dikembalikan di item feed/detail.** Spesifikasi mencantumkan `isMine`; FE harus menghitung sendiri dari `userId`. (bukti: `src/services/report.service.js:90-105` — tidak ada properti `isMine`)
- **[Rendah/pra-ada] Ekspos `lastLatitude/lastLongitude` di profil sendiri.** Lihat Bagian 3. Di luar rentang audit (T1), tetapi relevan privasi. (bukti: `src/services/auth.service.js:29,38-39`)
- **[Rendah] Koordinat basi tersimpan di `User` bila sesi kedaluwarsa tanpa pemicu helper.** Tidak terbaca via API (pembacaan memicu null-kan), tetapi data-at-rest. (bukti: `src/services/sharing-session.service.js:expireStaleSessions` hanya lazy)
- **Positif:** semua endpoint T8-T10 di belakang `authenticate` (diverifikasi dinamis: semua 401 tanpa token, `GET /` 200). SQL mentah seluruhnya ter-bind. Tidak ada mass-assignment (`updateReport` strip field terlarang). Tidak ada `take`/`limit` hilang (feed & `/mine` paginated; facilities `LIMIT`). Tidak ada logging koordinat/token (request-logger meredaksi `?token=`).

---

## 7. Daftar Tes Manual yang Masih Harus Dilakukan Manusia

1. **Perilaku REJECTED end-to-end** — tidak bisa diuji sekarang karena belum ada jalur yang men-set REJECTED (moderasi 2.3). Perlu uji manual setelah 2.3 untuk mengonfirmasi (tidak) muncul di feed/detail/`/mine`.
2. **Alur sesi berbagi dengan dua akun nyata** — viewer melihat `ownerLocation`, owner tidak melihat lokasi viewer, 404/409 pada berbagai peran. Butuh ≥2 akun + relasi ACCEPTED (dilarang membuat data di audit ini).
3. **Notifikasi SHARE_SESSION / SHARE_ARRIVED** — perlu akun & sesi nyata.
4. **Kedaluwarsa nyata melewati `expiresAt`** — perlu sesi aktif + waktu berlalu.
5. **Kebenaran koordinat tiap fasilitas** `facilities.json` — hanya bisa diverifikasi manusia terhadap peta; data ditandai "perkiraan" oleh PROGRESS.md.
6. **Query `$queryRaw` feed terhadap data nyata** (urutan, pagination, `total`) — rumus & bentuk SQL terverifikasi, tetapi hasil atas dataset nyata belum (belum ada test otomatis; dilarang membuat laporan).
7. **Perilaku 429 limiter lokasi** — tidak berlaku (limiter tidak ada).

---

## 8. Rekomendasi Perbaikan (urut prioritas)

1. **Kecualikan REJECTED dari feed & detail publik** — Tinggi — S — T8. Di `getFeed` tambahkan kondisi dasar `status != REJECTED` (atau `status IN (4 nilai publik)`) pada kedua jalur (SQL & Prisma); di `getReportById`, bila `status === REJECTED` dan viewer bukan pemilik → 404; hapus `REJECTED` dari daftar status yang diterima feed (atau tolak di validator). Selaraskan API_REFERENCE & PROGRESS.
2. **Tambahkan rate limiter `PUT /api/location`** — Sedang — S — T9. Buat `locationLimiter` (key `req.user.id`, 30/menit, `LOCATION_RATE_LIMIT_MAX`) di `rate-limit.middleware.js`, pasang di route setelah `authenticate`, dokumentasikan di `.env.example`. **Atau**, bila keputusan tim adalah "tanpa limiter", perbarui spesifikasi/brief agar sesuai (kode & API_REFERENCE sudah menyatakan tidak ada).
3. **Bulatkan `distanceKm` fasilitas ke 2 desimal** — Sedang — S — T10. `Math.round(d*100)/100` di `serializeFacility`.
4. **Kembalikan `isMine` pada item laporan** — Rendah — S — T8. Set `isMine: report.userId === viewerId` di `toPublicReport` (hitung sebelum `userId` di-null-kan).
5. **Buka `author` anonim untuk ADMIN** (bila diinginkan untuk moderasi) — Rendah — S — T8. Teruskan role viewer ke `toPublicReport` dan izinkan ADMIN melihat `author`.
6. **Perbarui Postman** (folder Location & Facilities, request `/mine`, `/:id/location`) — Rendah — M — (roadmap 1.5). Sudah dijadwalkan.
7. **Pertimbangkan mengeluarkan `lastLatitude/lastLongitude` dari `PUBLIC_USER_SELECT`** — Rendah — S — (giliran auth/T1). Di luar rentang; evaluasi dampak FE lebih dulu.

---

## 9. Pertanyaan Terbuka

1. Apakah keputusan tim memang "tanpa rate limit pada `PUT /location`" (seperti kode & API_REFERENCE) atau spesifikasi audit (30/menit) yang berlaku? Jika yang terakhir, limiter harus dibangun.
2. Haruskah ADMIN dapat melihat `author` laporan anonim (untuk moderasi 2.3)? Spesifikasi menyebut ADMIN; kode belum.
3. Apakah `distanceKm` 2 desimal adalah kontrak keras untuk FE, atau presisi penuh dapat diterima?
4. Tanpa cron, apakah "koordinat basi di `User` setelah sesi kedaluwarsa yang tak terpicu" dapat diterima, atau perlu job pembersih berkala?
5. Postman roadmap 1.5: kapan dijadwalkan agar koleksi menyusul T8-T10?

---

## Lampiran

### A. Tabel route dari kode
Lihat Bagian 5.

### B. Hasil uji SQL jarak (read-only, `utils/geo.js:haversineKmSql`, titik acuan Monas -6.1754,106.8272)

| Uji | Jarak dihitung | Perkiraan dunia nyata |
|---|---|---|
| Monas → Bundaran HI (-6.1935,106.8230) | **2.0655 km** | ~2.0 km ✅ |
| Monas → Stasiun Gambir (-6.1767,106.8306) | **0.4027 km** | ~0.45 km ✅ |
| Monas → Monas (titik sama) | **0.0000 km** | 0 km ✅ |

Rumus (radius 6371 km, RADIANS, LEAST(1,…)) terbukti benar.

### C. Ringkasan analisis facilities.json
77 entri, 6 tipe, 0 nama kosong, 0 tipe invalid, 0 di luar rentang/box, 0 duplikat, 0 titik <30 m, presisi 3-4 desimal, phone semua null (sengaja). Tidak ada pola fabrikasi; koordinat ditandai "perkiraan" oleh PROGRESS.md dan perlu verifikasi manusia. Detail di Bagian 4.

### D. Verifikasi dinamis
- `node --check`: 19 file JS yang berubah → semua OK.
- Smoke test tanpa token (server lokal): `GET /` → 200; `GET/POST /api/reports`, `/api/reports/mine`, `/api/reports/:id`, `PUT /api/location`, `POST /api/sharing-sessions`, `GET /api/sharing-sessions/active`, `GET /api/sharing-sessions/:id/location`, `GET /api/facilities`, `GET /api/facilities/:id` → semua **401**. Server dihentikan setelah uji.
