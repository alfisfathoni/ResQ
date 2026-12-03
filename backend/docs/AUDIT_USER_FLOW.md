# Audit User Flow UI/UX vs Backend ResQ
- Tanggal: 2026-12-01 (Asia/Jakarta)
- Branch: feat/T17-final
- Commit HEAD: 82cd48b

## 0. Ringkasan Eksekutif

Audit ini meliputi **18 kebutuhan kandidat yang disebut eksplisit di brief audit**, bukan hitungan lengkap kebutuhan dari flow: **5 didukung penuh, 11 sebagian, 2 tidak didukung**. Berkas sumber alur_aplikasi_resq.md tidak ada di root, tidak tercatat di Git, dan tidak ditemukan dalam riwayat Git; daftar kebutuhan pada Bagian 1 karena itu tidak dapat dianggap sebagai ekstraksi flow lengkap.

- Backend sudah menyediakan login email/username, CRUD laporan dan feed, kontak darurat, pertemanan, sesi berbagi lokasi, fasilitas, hotspot, dan polling notifikasi.
- Lima celah demo terbesar: FE belum memanggil backend dan form register belum mengirim username/nomor telepon; backend menolak laporan tanpa title; nomor teman tidak tersedia untuk tombol telepon; SOS tidak bisa ditujukan ke penerima terpilih; unggah foto profil tidak tersedia.
- Batas produk yang juga perlu diputuskan: kategori laporan Lampu Mati/CCTV Rusak, hubungan kontak darurat, video panduan, dan login Google.
- Home, Map, Companion, Report, Profile, layar pertemanan, sesi berbagi, hotspot, dan notifikasi belum dapat dicocokkan terhadap flow sumber karena berkasnya tidak ditemukan. FE Android saat ini baru memiliki Login, Register, dan Home.

## 1. Daftar Kebutuhan (Bagian A)

**TIDAK DITEMUKAN:** alur_aplikasi_resq.md tidak ada pada root yang diperiksa (ls -la), tidak muncul pada daftar file Git (git ls-files), dan tidak ditemukan pada nama berkas di riwayat (git log --all --name-only). Karena itu, saya tidak mengarang kebutuhan per halaman maupun catatan “perlu konfirmasi” dari dokumen yang tidak tersedia.

Tabel di bawah berisi kandidat kebutuhan yang secara eksplisit disebut dalam brief audit ini (butir hipotesis C), agar tetap bisa dibandingkan dengan kode. Ini bukan pengganti flow lengkap. Kelas **BE** berarti memerlukan backend, **KLIEN** berarti dikerjakan aplikasi/SDK, dan **STATIS** berarti konten presentasi.

| ID | Halaman | Kebutuhan kandidat yang disebut di brief | Kelas |
|---|---|---|---|
| R01 | Autentikasi | Masuk menggunakan email atau username dan password | BE |
| R02 | Autentikasi | Masuk dengan Google | BE |
| R03 | Autentikasi | Daftar, verifikasi email, lalu memperoleh sesi untuk membuka Home/kontak darurat | BE |
| R04 | Companion | Simpan dan atur kontak darurat, termasuk hubungan dan prioritas | BE |
| R05 | Companion | Cari pengguna, kirim permintaan pertemanan, menerima/menolak, dan melihat teman | BE |
| R06 | Companion | Tampilkan nomor telepon teman dan lakukan panggilan | BE untuk data; KLIEN untuk intent panggilan |
| R07 | Companion | Kirim SOS ke teman atau kontak yang dipilih | BE untuk penerima; KLIEN untuk intent telepon/SMS eksternal |
| R08 | Companion / Safe Companion | Mulai dan hentikan berbagi lokasi dengan viewer, tujuan, dan durasi | BE |
| R09 | Map / Companion | Tampilkan posisi teman | BE untuk data sesi/lokasi; KLIEN untuk peta |
| R10 | Map | Tampilkan fasilitas dan filter tipe/nama | BE untuk data; KLIEN untuk render peta |
| R11 | Map | Tampilkan hotspot/area rawan | BE untuk data; KLIEN untuk render peta |
| R12 | Report | Buat laporan dengan kategori, judul, deskripsi, lokasi, alamat/subkategori bila diminta, dan opsi anonim | BE |
| R13 | Report / Map | Filter “Lampu Mati” dan “CCTV Rusak” | BE |
| R14 | Map / Report | Tampilkan lokasi, jarak, dan waktu laporan | BE untuk data; KLIEN untuk marker/teks relatif |
| R15 | Report | Lampirkan foto atau video pada laporan | BE |
| R16 | Profile | Lihat dan ubah profil pengguna | BE |
| R17 | Panduan / SOS | Buka “Video SOS Operational Guide” | BE untuk metadata/link; KLIEN untuk pemutar |
| R18 | Lintas halaman | Lihat notifikasi termasuk SOS, permintaan teman, sesi berbagi, dan status laporan | BE untuk data; KLIEN untuk layar/polling |

Contoh kebutuhan yang masuk kelas **KLIEN** atau **STATIS** dari istilah di brief (tidak dapat dipetakan ke flow yang hilang):

- GPS perangkat dan reverse geocoding alamat: KLIEN. PUT /api/location hanya menerima posisi pengguna saat sesi berbagi aktif; tidak menyediakan lokasi GPS atau alamat untuk dibaca.
- Render peta, navigasi turn-by-turn, intent telepon/SMS, animasi: KLIEN. Backend menyediakan koordinat fasilitas/laporan/sesi; tidak ditemukan endpoint rute atau renderer peta.
- Logo, label, ikon, ilustrasi tetap: STATIS; tidak membutuhkan data backend.
- Respons koordinat untuk marker sudah berupa number pada fasilitas, laporan, dan ownerLocation sesi. Facility mengirim phone yang dapat dipakai intent telepon. Friend preview tidak mengirim phoneNumber, jadi respons teman belum cukup untuk tombol telepon. Bukti: backend/src/services/facility.service.js:38-46; backend/src/services/report.service.js:70-75; backend/src/services/sharing-session.service.js:95-104; backend/src/services/user.service.js:16-22.

**Catatan konfirmasi yang memang tertulis dalam brief ini:** login Google belum didukung; kategori laporan adalah enum tetap; “Lampu Mati”/“CCTV Rusak” tidak memiliki enum khusus. Catatan lain yang mungkin ada di alur_aplikasi_resq.md tidak dapat diperiksa karena dokumen tidak ditemukan.

## 2. Audit Dukungan Backend (Bagian B, tabel)

ID R merujuk pada kandidat eksplisit di Bagian 1, bukan ID ekstraksi dari flow yang hilang.

| ID | Kebutuhan (ringkas) | Endpoint dan field yang relevan | Status | Bukti (path:baris) | Celah | Usulan perubahan minimal | Ukuran (S/M/L) | Perlu migrasi skema? |
|---|---|---|---|---|---|---|---|---|
| R01 | Login email/username + password | POST /api/auth/login; identifier, password; kompatibilitas body email atau username | ✅ Didukung penuh | backend/src/routes/auth.routes.js:18-24; backend/src/validations/auth.validation.js:79-106; backend/src/services/auth.service.js:201-228 | FE perlu mengirim identifier atau field alias yang didukung dan menyimpan token hasil login. | Tidak perlu perubahan backend; sambungkan FE dan gunakan accessToken pada endpoint terlindungi. | S | Tidak |
| R02 | Login Google | Endpoint OAuth tidak ditemukan; User saat ini menyimpan fullName, username, email, phoneNumber, password | ❌ Tidak didukung | backend/src/routes/auth.routes.js:17-30; backend/prisma/schema.prisma:120-133 | Tidak ada endpoint/validasi token Google atau identitas provider. Google saja juga tidak menyediakan phoneNumber; password, username, dan phoneNumber pada model sekarang wajib. | Jika fitur dipilih: verifikasi ID token Google di server, sepakati proses pengumpulan username/nomor telepon dan linking akun; modelkan external identity serta aturan kredensial. | L | Ya, jika identitas provider/password dimodelkan |
| R03 | Register, verifikasi, login, lalu kontak/Home | POST /api/auth/register, GET /api/auth/verify-email, POST /api/auth/login; POST /api/emergency-contacts memerlukan auth | 🟡 Sebagian | backend/src/controllers/auth.controller.js:25-45; backend/src/services/auth.service.js:78-130, 201-249; backend/src/routes/emergency-contact.routes.js:12-17 | Register mengembalikan user tetapi bukan token. Login untuk user belum terverifikasi menghasilkan 403. Kontak darurat tidak bisa dibuat sebelum FE memperoleh access token. | Urutan FE: register → verifikasi email atau gunakan AUTO_VERIFY_EMAIL=true → login → simpan accessToken → tambah kontak opsional → Home. Register harus mengirim fullName, username, email, phoneNumber, password. | S | Tidak |
| R04 | Kontak darurat dengan hubungan/prioritas dan reorder | POST/GET/PUT/DELETE /api/emergency-contacts; contactName, phoneNumber, priority | 🟡 Sebagian | backend/prisma/schema.prisma:179-191; backend/src/validations/emergency-contact.validation.js:35-72, 86-132; backend/src/services/emergency-contact.service.js:10-67, 120-151; backend/src/routes/emergency-contact.routes.js:14-17 | relationship tidak ada. priority wajib 1-5 dan unik per user dicek service; konflik menghasilkan 409. Maksimum 5 kontak. Tidak ada reorder massal. Saat 5 prioritas 1-5 terpakai, dua prioritas tidak dapat ditukar berurutan karena tidak ada nilai sementara yang bebas. | Tambahkan relationship bila memang diperlukan; tambah endpoint reorder atomik untuk mengirim urutan/prioritas baru. Reorder sendiri tidak memerlukan kolom baru. | M | Ya untuk relationship; tidak untuk reorder |
| R05 | Cari/tambah/terima/tolak/daftar teman | GET /api/users/search?q=; POST /api/friendships/request; GET /api/friendships; GET /api/friendships/requests; PATCH /:id/accept, PATCH /:id/reject, DELETE /:id | ✅ Didukung penuh | backend/src/routes/user.routes.js:15-19; backend/src/routes/friendship.routes.js:12-19; backend/src/services/friendship.service.js:51-108, 143-191, 228-292 | Daftar permintaan masuk tersedia; endpoint daftar permintaan keluar yang masih pending tidak ditemukan. Itu tidak menghalangi operasi yang disebut di kebutuhan ini. | Tidak ada perubahan backend untuk operasi yang disebut. Tambah outbox hanya bila UI perlu memantau permintaan terkirim. | S | Tidak |
| R06 | Nomor teman untuk layar dan panggilan | GET /api/users/search, /:id, /:id/friends; GET /api/friendships dan /requests; owner/viewer/session sender/author previews | 🟡 Sebagian | backend/src/services/user.service.js:16-22, 33-54, 99-113, 126-163; backend/src/services/friendship.service.js:18-33; backend/src/services/sharing-session.service.js:30-64; backend/src/services/notification.service.js:18-35; backend/src/services/report.service.js:34-39 | Semua preview publik di atas tidak memilih phoneNumber. Pengecualian: profil sendiri dan endpoint admin menyertakan phoneNumber; kontak darurat milik sendiri juga menyertakannya. | Putuskan izin privasi, lalu tambahkan field nomor secara khusus ke respons teman yang disetujui. Intent telepon tetap dikerjakan di Android. | S | Tidak |
| R07 | SOS ke teman/kontak tertentu | POST /api/sos; category, latitude, longitude, message | ❌ Tidak didukung | backend/src/validations/sos.validation.js:53-108; backend/src/services/sos.service.js:115-164, 178-202, 222-297 | Tidak ada recipientId/contactId. Server memilih semua teman ACCEPTED dan akun terdaftar yang nomornya cocok dengan kontak darurat. Kontak yang tidak terdaftar tidak mendapat notifikasi backend; FE menerima shareText/kontak untuk intent SMS/WhatsApp. | Tambahkan target opsional friendIds/contactIds dan filter penerima di server. Pengiriman SMS ke nomor non-pengguna tetap memakai intent klien atau integrasi provider terpisah. | M | Tidak untuk pemilihan ID |
| R08 | Mulai/hentikan berbagi lokasi dengan tujuan/durasi | POST /api/sharing-sessions; viewerIds, durationMinutes, destination{name,latitude,longitude}; PATCH /:id/stop | ✅ Didukung penuh | backend/src/routes/sharing-session.routes.js:15-21; backend/src/validations/sharing-session.validation.js:8-9, 82-139; backend/src/services/sharing-session.service.js:248-334, 451-516 | Viewer harus teman ACCEPTED; durasi 1-720 menit, default 120; tujuan koordinat dapat dikirim. | Tidak perlu perubahan backend untuk kebutuhan ini; FE perlu layar dan pengiriman posisi melalui PUT /api/location selama sesi aktif. | S | Tidak |
| R09 | Posisi teman di peta | GET /api/sharing-sessions/active; GET /:id/location | 🟡 Sebagian | backend/src/services/sharing-session.service.js:111-142, 338-367, 421-444; backend/src/routes/sharing-session.routes.js:17-20 | ownerLocation hanya tersedia pada sesi aktif untuk viewer sesi. Endpoint lokasi hanya mengizinkan viewer; tidak ada endpoint lokasi publik/daftar lokasi semua teman. | Jika UI hanya menampilkan teman yang sedang berbagi dengan pengguna, tidak perlu backend baru. Jika ingin selalu melihat lokasi teman, tetapkan opt-in/sesi dan aturan privasi dulu. | S | Tidak |
| R10 | Fasilitas dengan filter nama/tipe | GET /api/facilities?lat=&lng=&radiusKm=&type=&limit=; tipe, name, address, phone, latitude, longitude, distanceKm | 🟡 Sebagian | backend/src/routes/facility.routes.js:13-19; backend/src/validations/facility.validation.js:8-20, 58-117; backend/src/services/facility.service.js:38-46, 57-105; backend/prisma/schema.prisma:105-113 | Filter type tersedia; query nama q tidak diterima. FacilityType mencakup POLICE, HOSPITAL, CLINIC, FIRE_STATION, BUS_STOP, TRAIN_STATION. | Untuk tombol tiga tipe, kirim type=HOSPITAL, POLICE, atau FIRE_STATION. Tambah q hanya bila pencarian nama memang diperlukan. | S | Tidak |
| R11 | Hotspot/area rawan | GET /api/reports/hotspots?lat=&lng=&radiusKm=&days= | ✅ Didukung penuh | backend/src/app.js:105-106; backend/src/routes/hotspot.routes.js:8-9; backend/src/validations/hotspot.validation.js:5-17, 28-39; backend/src/services/hotspot.service.js:13-78 | Endpoint memerlukan login dan koordinat; default radius 5 km, default rentang 30 hari, hasil berupa agregat lokasi/kategori/jumlah. Tidak ada UI hotspot di FE yang ditemukan. | Tidak perlu perubahan backend; tambahkan layer/panel di FE bila dipilih untuk demo. | S | Tidak |
| R12 | Buat laporan dengan field UI | POST /api/reports; category, title, description, latitude, longitude, isAnonymous | 🟡 Sebagian | backend/src/routes/report.routes.js:14-19; backend/src/validations/report.validation.js:7-16, 77-139; backend/prisma/schema.prisma:194-220 | title wajib. Model/validator tidak memiliki address maupun subcategory. | Isi title dari UI atau buat fallback title berbasis kategori di backend. Reverse-geocode alamat di klien bila hanya untuk tampilan. Tambah subcategory tersimpan hanya bila desain memerlukannya. | M | Ya bila menambah subcategory/alamat tersimpan |
| R13 | Filter “Lampu Mati” / “CCTV Rusak” | GET /api/reports?category=; IncidentCategory tetap | 🟡 Sebagian | backend/src/validations/report.validation.js:7-16, 262-266; backend/prisma/schema.prisma:38-49 | Tidak ada nilai enum khusus untuk lampu/CCTV; hanya PUBLIC_FACILITY yang dapat menjadi payung umum. | Tambah subcategory yang tervalidasi di bawah PUBLIC_FACILITY, atau ubah desain menjadi filter kategori umum. | M | Ya untuk subcategory |
| R14 | Feed laporan: jarak, lokasi, waktu | GET /api/reports?lat=&lng=&radiusKm=&category=&status=&days=; latitude, longitude, createdAt, distanceKm | ✅ Didukung penuh | backend/src/validations/report.validation.js:30-31, 287-326; backend/src/services/report.service.js:18-29, 70-75, 92-108, 213-238 | distanceKm hanya dikirim bila lat dan lng ada; saat keduanya ada filter radius aktif dengan default 5 km, maks 50 km. Koordinat diserialisasi sebagai number; createdAt ada untuk label relatif. | Tidak perlu perubahan backend. FE kirim koordinat hanya saat memang ingin feed sekitar dan radius. | S | Tidak |
| R15 | Foto/video pada laporan | POST /api/reports lalu POST /api/reports/:reportId/media dengan multipart field file; IMAGE/VIDEO | 🟡 Sebagian | backend/src/routes/report.routes.js:16; backend/src/routes/report-media.routes.js:3-4, 22-24, 56-58; backend/src/middleware/upload.middleware.js:10-25; backend/src/validations/report-media.validation.js:14-43 | Dua langkah: buat laporan dahulu untuk memperoleh id, lalu unggah file. Satu file per request, maksimal 20 MB; gambar/video diterima. Beberapa file dapat dikirim lewat beberapa request. | FE simpan id hasil POST laporan lalu panggil endpoint media satu kali per file. Tidak perlu endpoint gabungan untuk alur ini. | S | Tidak |
| R16 | Lihat/ubah profil dan unggah foto | GET/PUT /api/auth/profile; PUT menerima fullName, phoneNumber, profilePicture string/null | 🟡 Sebagian | backend/src/routes/auth.routes.js:26-30; backend/src/validations/auth.validation.js:219-279; backend/src/services/auth.service.js:425-465; backend/src/services/report-media.service.js:50-67 | Update menyimpan URL/string foto, bukan upload berkas. Jalur Cloudinary yang ditemukan adalah upload media laporan. | Tambahkan multipart profile-picture endpoint yang mengunggah ke Cloudinary lalu menyimpan URL di kolom profilePicture yang sudah ada. | M | Tidak |
| R17 | Video SOS Operational Guide | GET /api/guides; Guide: title, category, content, thumbnail, createdAt, updatedAt | 🟡 Sebagian | backend/prisma/schema.prisma:153-162; backend/src/services/guide.service.js:15-21, 26-35; backend/src/validations/guide.validation.js:8, 30-61 | Tidak ada videoUrl atau upload video panduan. content berupa string dapat menampung tautan, tetapi FE harus menafsirkannya sebagai link. | Untuk demo sederhana, simpan tautan video di content dan render sebagai tautan. Untuk field terstruktur/pemutar, tambahkan videoUrl opsional. | M | Ya untuk videoUrl |
| R18 | Daftar notifikasi dan alert | GET /api/notifications, GET /unread-count, PATCH /read-all, PATCH /:id/read | 🟡 Sebagian | backend/src/routes/notification.routes.js:17-21; backend/src/services/notification.service.js:25-35, 73-126; backend/prisma/schema.prisma:52-61 | Polling tersedia, push/FCM tidak ditemukan. UI Android tidak memiliki layar notifikasi. | Untuk demo, FE polling list dan unread-count. Tambah push hanya bila diputuskan perlu; itu memerlukan provider dan penyimpanan token perangkat. | S untuk polling; M/L untuk push | Tidak untuk polling; kemungkinan ya untuk token push |

## 3. Verifikasi Hipotesis (Bagian C)

### 1. Login — **BENAR**

Route autentikasi hanya mendaftarkan login password biasa; validator/service menerima identifier email atau username dan tidak ada endpoint OAuth/Google. User memerlukan fullName, username, email, phoneNumber, password; field inti tersebut wajib di schema. Untuk Google login, server perlu memverifikasi ID token/audience dan mencegah pemalsuan; sistem juga perlu kebijakan mengumpulkan username serta nomor telepon, dan desain linking akun/credential. Opsi yang bersih adalah external identity provider-subject dan password nullable atau tabel identitas terpisah. Bukti: backend/src/routes/auth.routes.js:17-30; backend/src/validations/auth.validation.js:79-106; backend/src/services/auth.service.js:201-228; backend/prisma/schema.prisma:120-133.

### 2. Register dan verifikasi email — **BENAR**

Register mengembalikan data user, bukan accessToken/refreshToken. AUTO_VERIFY_EMAIL dibaca dari environment; saat nilainya string true, user dibuat verified dan email verifikasi tidak diperlukan. Jika tidak, login menolak user yang belum terverifikasi dengan 403; GET verify-email melengkapi verifikasi. Jadi urutan “register → kontak darurat → Home” tidak langsung berjalan: FE harus memverifikasi atau memakai flag demo, lalu memanggil login, mengambil accessToken, memasang Authorization Bearer untuk kontak darurat, kemudian membuka Home. Schema tidak menyatakan nilai flag pada deployment; nilai runtime tidak diperiksa. Bukti: backend/src/controllers/auth.controller.js:25-45; backend/src/services/auth.service.js:78-130, 201-249, 524-587; backend/src/routes/emergency-contact.routes.js:12-17.

### 3. Kontak darurat — **BENAR, dengan nuansa implementasi**

EmergencyContact hanya memiliki contactName, phoneNumber, priority; tidak ada relationship. Validasi mewajibkan priority integer 1-5 dan service membatasi 5 kontak, mengecek duplikasi prioritas/nomor, serta menghasilkan 409 pada konflik update. Pengecekan unik priority berada di service; schema hanya punya index userId, bukan unique(userId, priority). Tidak ada endpoint reorder massal. Dengan lima kontak yang memakai prioritas 1-5, swap dua prioritas tidak bisa dilakukan melalui dua PUT biasa karena PUT pertama bertabrakan; perlu operasi atomik atau cara perubahan yang menyediakan slot sementara. Bukti: backend/prisma/schema.prisma:179-191; backend/src/validations/emergency-contact.validation.js:15-28, 35-72, 86-132; backend/src/services/emergency-contact.service.js:10-67, 120-151; backend/src/routes/emergency-contact.routes.js:14-17.

### 4. Laporan — **BENAR**

POST laporan mewajibkan title, category, latitude, longitude; category enum adalah CRIME, ACCIDENT, FIRE, MEDICAL, DISASTER, SUSPICIOUS, OTHER, HARASSMENT, PUBLIC_FACILITY. IncidentReport dan validator tidak memiliki address atau subcategory. Tidak ada kategori Lampu Mati/CCTV Rusak; PUBLIC_FACILITY hanya kategori umum. Bukti: backend/src/validations/report.validation.js:7-16, 77-139; backend/prisma/schema.prisma:38-49, 194-220.

### 5. Foto profil — **BENAR**

PUT /api/auth/profile menerima profilePicture sebagai string/null. Route tersebut tidak memakai middleware upload. Unggah Cloudinary yang ditemukan dilakukan report-media.service melalui uploadBuffer dan dipasang di /api/reports/:reportId/media. Bukti: backend/src/routes/auth.routes.js:26-30; backend/src/validations/auth.validation.js:257-272; backend/src/routes/report-media.routes.js:3-4, 22-24, 56-58; backend/src/services/report-media.service.js:50-67.

### 6. Nomor telepon teman — **BENAR untuk respons pengguna biasa**

Nomor tidak muncul di pencarian/detail/teman pengguna, preview requester/addressee pada list friendship, owner/viewer sharing session, sender notifikasi, atau author laporan/komentar biasa. Rute pengguna: GET /api/users/search, /:id, /:id/friends; friendship list/request/accept response; sharing session; notification; report dan komentar. Pengecualian: profil user sendiri mengembalikan phoneNumber, data administratif mengembalikan phoneNumber, dan kontak darurat milik pengirim memuat nomor. Endpoint admin user/admin report/admin SOS dibatasi role admin. Bukti: backend/src/services/user.service.js:16-22, 99-113, 138-145; backend/src/services/friendship.service.js:18-33; backend/src/services/sharing-session.service.js:30-64; backend/src/services/notification.service.js:18-35; backend/src/services/report.service.js:34-39; backend/src/services/report-interaction.service.js:23-36; backend/src/services/emergency-contact.service.js:10-18; backend/src/services/auth.service.js:31-38; backend/src/services/admin-user.service.js:5-14; backend/src/services/admin-report.service.js:23-30; backend/src/services/admin-sos.service.js:18-37; backend/src/routes/admin-user.routes.js:9; backend/src/routes/admin-report.routes.js:9; backend/src/routes/admin-sos.routes.js:9.

### 7. Pencarian dan urutan teman — **BENAR**

GET /api/users/search mencari semua akun selain diri sendiri berdasarkan username/fullName, bukan hanya teman. GET /api/friendships hanya menerima pagination yang dibaca controller; service mengembalikan ACCEPTED dan mengurutkan updatedAt menurun. Pagination umum default page=1, limit=10, maksimum limit=50. Tidak ada query pencarian/urutan nama pada endpoint daftar teman. GET /api/users/:id/friends adalah endpoint berbeda dan mengurutkan username. Bukti: backend/src/services/user.service.js:33-54, 126-163; backend/src/services/friendship.service.js:143-161; backend/src/controllers/friendship.controller.js:43-55; backend/src/utils/pagination.js:6-8, 20-41.

### 8. Fasilitas — **BENAR**

GET /api/facilities menerima lat, lng, radiusKm, type, limit; tidak menerima parameter q untuk pencarian nama. FacilityType: POLICE, HOSPITAL, CLINIC, FIRE_STATION, BUS_STOP, TRAIN_STATION. Label “Rumah Sakit” → HOSPITAL; “Kantor Polisi” → POLICE; “Pemadam Kebakaran” → FIRE_STATION. Bukti: backend/src/validations/facility.validation.js:8-20, 58-117; backend/src/routes/facility.routes.js:13-19; backend/prisma/schema.prisma:105-113.

### 9. Posisi peta dan Companion — **BENAR**

Posisi live owner disimpan di user, tetapi hanya dikirim sebagai ownerLocation pada baris sesi aktif ketika pemanggil merupakan viewer. GET /:id/location menolak pemanggil yang bukan viewer dan menolak sesi tidak aktif. Tidak ada endpoint pembacaan lokasi untuk semua teman. Bukti: backend/src/services/sharing-session.service.js:37-64, 111-142, 338-367, 421-444; backend/src/routes/sharing-session.routes.js:17-20; backend/src/routes/location.routes.js:11-17.

### 10. SOS — **BENAR, dengan nuansa kontak non-pengguna**

POST /api/sos hanya menerima category, latitude, longitude, message. Service memberi notifikasi SOS_ALERT ke seluruh teman ACCEPTED serta user terdaftar yang nomor teleponnya cocok dengan kontak darurat. Tidak ada daftar penerima yang dapat dipilih pada payload. Kontak yang tidak punya akun tidak menerima push/in-app/SMS dari backend; response memberi emergencyContacts dan shareText agar klien bisa membuka intent SMS/WhatsApp. Bukti: backend/src/validations/sos.validation.js:53-108; backend/src/services/sos.service.js:115-202, 277-297; backend/src/controllers/sos.controller.js:31-38.

### 11. Feed laporan — **BENAR**

distanceKm hanya hadir pada feed ketika lat dan lng dikirim; keduanya mengaktifkan filter radius, default 5 km, maksimum 50 km. Setiap item feed memuat latitude, longitude, createdAt; service mengubah koordinat Decimal menjadi number. JSON Date createdAt tersedia untuk label relatif. Bukti: backend/src/validations/report.validation.js:30-31, 287-326; backend/src/services/report.service.js:18-29, 70-75, 92-108, 213-238.

### 12. Media laporan — **BENAR**

Route menggunakan upload.single("file"), jadi satu file tiap request; middleware menerima MIME image/* atau video/* dan membatasi ukuran 20 MB. Pembuatan laporan dan unggah media adalah endpoint berbeda; media memerlukan reportId yang sudah terbentuk. Pengguna dapat melampirkan lebih dari satu file dengan beberapa permintaan media. Bukti: backend/src/routes/report.routes.js:16; backend/src/routes/report-media.routes.js:22-24, 56-58; backend/src/middleware/upload.middleware.js:10-25; backend/src/validations/report-media.validation.js:14-43; backend/prisma/schema.prisma:222-233.

### 13. Panduan — **BENAR**

Guide memiliki id, title, category, content, thumbnail, createdAt, updatedAt; tidak ada videoUrl. “Video SOS Operational Guide” dapat berupa URL di content yang dirender FE sebagai tautan, atau lebih jelas dengan field videoUrl opsional dan FE player/intent. Opsi field videoUrl perlu migrasi skema. Bukti: backend/prisma/schema.prisma:153-162; backend/src/services/guide.service.js:15-21; backend/src/validations/guide.validation.js:30-61.

### 14. Notifikasi — **BENAR**

Endpoint list, unread-count, read-all, read per item mendukung polling. NotificationType lengkap: REPORT, FRIEND_REQUEST, FRIEND_ACCEPTED, SHARE_SESSION, SYSTEM, SOS_ALERT, SHARE_ARRIVED. Event yang membuat notifikasi: status laporan oleh admin → REPORT; permintaan/terima teman → FRIEND_REQUEST/FRIEND_ACCEPTED; mulai/tujuan sesi → SHARE_SESSION/SHARE_ARRIVED; SOS → SOS_ALERT; tindakan admin SOS → SYSTEM. Pencarian FCM/Firebase/push/WebSocket pada backend/src tidak menemukan implementasi push. Brief menyebut flow tidak punya layar notifikasi; hal itu tidak bisa dicek di flow karena sumber hilang, tetapi FE Android juga tidak memiliki NotificationScreen. Bukti: backend/prisma/schema.prisma:52-61; backend/src/routes/notification.routes.js:17-21; backend/src/services/admin-report.service.js:90-105; backend/src/services/friendship.service.js:112-130, 237-247; backend/src/services/sharing-session.service.js:322-330, 503-511; backend/src/services/sos.service.js:178-202; backend/src/services/admin-sos.service.js:101-116.

### 15. Pertemanan — **BENAR untuk operasi yang disebut**

Endpoint tersedia untuk cari user, kirim request, list teman, list permintaan masuk, terima, tolak, dan hapus teman. Tidak ada endpoint daftar permintaan terkirim; tambahkan hanya bila UI perlu memantau outbox. Brief menyatakan flow tidak memiliki layar ini, tetapi sumber flow tidak ditemukan. Di FE yang tersedia juga tidak ada Friend screen. Bukti: backend/src/routes/user.routes.js:15-19; backend/src/routes/friendship.routes.js:12-19; backend/src/services/friendship.service.js:51-108, 143-191, 228-292.

### 16. Safe Companion — **BENAR**

POST /api/sharing-sessions memulai sesi, viewerIds opsional, durationMinutes default 120 dengan rentang 1-720, dan destination dapat memuat nama/koordinat. PATCH /:id/stop menghentikan sesi owner. Brief menyatakan flow tidak memiliki layar mulai sesi; flow sumber tidak tersedia untuk pemeriksaan. FE yang ditemukan juga tidak memiliki layar sesi berbagi. Bukti: backend/src/routes/sharing-session.routes.js:15-21; backend/src/validations/sharing-session.validation.js:8-9, 82-139; backend/src/services/sharing-session.service.js:248-334, 451-516.

### 17. Hotspot — **BENAR**

GET /api/reports/hotspots tersedia dan memerlukan autentikasi serta lat/lng; radius default 5 km dan days default 30. Kode menghasilkan pusat sel, count, topCategory dan level agregat; tidak mengirim id laporan/pelapor. Brief menyebut tidak ada di flow, namun flow sumber tidak ditemukan. FE Android juga belum punya screen/layer hotspot. Bukti: backend/src/routes/hotspot.routes.js:8-9; backend/src/validations/hotspot.validation.js:3-17, 28-39; backend/src/services/hotspot.service.js:13-78.

**Pemeriksaan dokumentasi klaim:** bagian terkait API_REFERENCE.md tentang kontak (186-189), title laporan (211-219), sesi sharing (421-484), hotspot (319-330), SOS (537-597), dan fasilitas (612-635) konsisten dengan kode yang diperiksa. Tidak ditemukan ketidaksesuaian pada bagian-bagian itu. API_REFERENCE.md tetap bukan pengganti alur UI yang hilang.

## 4. Status FE (Bagian D)

Repo berisi FE Android Kotlin/Jetpack Compose. Screen yang ditemukan: LoginScreen, RegisterScreen, HomeScreen. Komponen yang ditemukan: CurrentAddressCard, InstantRespondersSection, ResQBottomNavBar, ResQLogoHeader, SosButton. activity_main.xml adalah layout XML yang ditemukan; layar utama dirender sebagai Compose. MainActivity hanya memiliki state LOGIN, REGISTER, HOME. Bukti: frontend/app/src/main/java/com/example/resq/MainActivity.kt:14-15, 34-71; frontend/app/src/main/java/com/example/resq/ui/screen/LoginScreen.kt:65-67; frontend/app/src/main/java/com/example/resq/ui/screen/RegisterScreen.kt:65-67; frontend/app/src/main/java/com/example/resq/ui/screen/HomeScreen.kt:36; frontend/app/src/main/java/com/example/resq/ui/components/ResQBottomNavBar.kt:45-48.

- Klien API Retrofit/OkHttp/Ktor, endpoint /api, atau anotasi request tidak ditemukan dalam frontend/app/src/main. Tidak ada API client yang bisa dicocokkan dengan backend.
- Callback login dan register di MainActivity masih TODO; register mengubah layar kembali ke Login, bukan membuat akun atau sesi.
- RegisterScreen hanya memberikan callback name, email, password. Backend mengharuskan fullName, username, email, phoneNumber, password. FE perlu field username dan nomor telepon serta mapping nama → fullName sebelum integrasi. Bukti: frontend/app/src/main/java/com/example/resq/MainActivity.kt:46-52; frontend/app/src/main/java/com/example/resq/ui/screen/RegisterScreen.kt:61-66; backend/src/validations/auth.validation.js:22-72.
- Callback LoginScreen bernama email/password; backend validator menerima body email sebagai alias identifier, sehingga bisa kompatibel untuk login email. Login menggunakan username membutuhkan identifier atau username. Saat ini belum ada request body/API client yang membuktikan mapping. Bukti: frontend/app/src/main/java/com/example/resq/ui/screen/LoginScreen.kt:61-67; backend/src/validations/auth.validation.js:79-106.
- Tombol sosial login/daftar, lupa password, dan SOS tanpa login masih TODO di FE. Backend tidak menyediakan OAuth/Google endpoint. Bukti: frontend/app/src/main/java/com/example/resq/ui/screen/LoginScreen.kt:586-625, 706; frontend/app/src/main/java/com/example/resq/ui/screen/RegisterScreen.kt:986; backend/src/routes/auth.routes.js:17-30.
- Tidak ditemukan screen Map, Companion, Report, Profile, Friend, Safe Companion, Hotspot, atau Notification. Bottom nav menyebut Home/Map/Report/Profile tetapi MainActivity belum menavigasikannya. Tidak ditemukan penggunaan isAnonymous atau viewerIds di kode FE. Bukti: frontend/app/src/main/java/com/example/resq/MainActivity.kt:14-15, 55-71; frontend/app/src/main/java/com/example/resq/ui/components/ResQBottomNavBar.kt:45-48. Pencarian endpoint/field dilakukan pada frontend/app/src/main.
- Perbandingan FE dengan endpoint isAnonymous dan viewerIds belum bisa dilakukan sebagai pasangan request karena belum ada klien API maupun layar Report/Sharing. Backend menerima isAnonymous pada laporan dan viewerIds pada sesi berbagi: backend/src/validations/report.validation.js:133-140; backend/src/validations/sharing-session.validation.js:100-108.

## 5. Perubahan Backend yang Diusulkan (Bagian E.2)

Urutan mengikuti dampak terhadap demo. Perubahan skema yang dipilih harus digabung dalam **satu migrasi** setelah keputusan fitur dibuat; belum ada perubahan kode yang dilakukan dalam audit ini.

| Prioritas | Usulan | Ukuran | Migrasi | Endpoint dan berkas terdampak |
|---|---|---|---|---|
| 1 | Samakan kontrak laporan: hasilkan fallback title atau wajibkan field title di FE; tambahkan subcategory untuk Lampu Mati/CCTV Rusak hanya bila produk memilihnya. Simpan alamat hanya bila backend memang perlu mengarsipkannya. | M | Ya jika subcategory/alamat disimpan; title fallback saja tidak | POST/GET /api/reports; backend/src/validations/report.validation.js, backend/src/services/report.service.js, backend/prisma/schema.prisma |
| 2 | Tambahkan pilihan penerima untuk SOS per teman/kontak. Kontak yang tidak terdaftar tetap memerlukan intent SMS/WhatsApp atau provider eksternal. | M | Tidak untuk target ID yang sudah ada | POST /api/sos; backend/src/validations/sos.validation.js, backend/src/services/sos.service.js |
| 3 | Keluarkan nomor telepon pada respons teman khusus untuk teman ACCEPTED jika kebijakan privasi mengizinkan. | S | Tidak | GET /api/friendships dan/atau endpoint kontak teman; backend/src/services/friendship.service.js, backend/src/services/user.service.js |
| 4 | Tambahkan relationship kontak dan reorder prioritas atomik. | M | Ya untuk relationship; reorder tidak | POST/PUT /api/emergency-contacts dan endpoint reorder baru; backend/prisma/schema.prisma, backend/src/validations/emergency-contact.validation.js, backend/src/services/emergency-contact.service.js, backend/src/routes/emergency-contact.routes.js |
| 5 | Tambahkan unggah foto profil yang memakai Cloudinary dan menyimpan URL ke profilePicture. | M | Tidak | POST /api/auth/profile-picture baru; backend/src/routes/auth.routes.js, backend/src/controllers/auth.controller.js, backend/src/services/auth.service.js atau service media baru |
| 6 | Tambahkan videoUrl opsional pada Guide jika link video perlu menjadi field terstruktur. | M | Ya | GET/POST/PUT /api/guides; backend/prisma/schema.prisma, backend/src/validations/guide.validation.js, backend/src/services/guide.service.js |
| 7 | Tambahkan login Google hanya jika keputusan produk mengharuskannya; verifikasi ID token, linking akun, username, phoneNumber, dan kredensial harus didefinisikan. | L | Ya untuk identitas provider/kebijakan password yang dipilih | POST /api/auth/google baru; backend/src/routes/auth.routes.js, backend/src/controllers/auth.controller.js, backend/src/services/auth.service.js, backend/src/validations/auth.validation.js, backend/prisma/schema.prisma |
| 8 | Tambahkan q untuk pencarian nama fasilitas bila dibutuhkan UI. | S | Tidak | GET /api/facilities; backend/src/validations/facility.validation.js, backend/src/services/facility.service.js |
| 9 | Pertahankan polling notifikasi untuk demo. Implementasi push hanya jika diputuskan perlu. | S untuk polling UI; M/L untuk push | Push kemungkinan memerlukan tabel/token perangkat | GET /api/notifications; backend/src/routes/notification.routes.js dan service/provider push bila dipilih |

## 6. Keputusan Manusia dan Celah UI/FE (Bagian E.3 dan E.4)

### Keputusan yang perlu diambil

- Pulihkan atau tunjukkan lokasi berkas alur_aplikasi_resq.md agar cakupan per halaman dan catatan konfirmasi dapat diaudit lengkap.
- Pilih apakah login Google benar-benar bagian demo. Jika ya, tentukan apakah nomor telepon dikumpulkan saat onboarding dan bagaimana akun Google ditautkan.
- Tentukan apakah kontak darurat perlu relationship dan apakah prioritas bisa diedit bebas atau hanya disusun ulang.
- Putuskan apakah Lampu Mati/CCTV Rusak merupakan subkategori PUBLIC_FACILITY; pilih pula apakah alamat disimpan atau cukup di-resolve di klien.
- Tentukan apakah SOS dikirim ke semua penerima otomatis atau memungkinkan penerima dipilih.
- Tentukan kebijakan privasi untuk menampilkan nomor teman.
- Putuskan apakah panduan video cukup berupa link di content atau perlu field/pemutar video.
- Putuskan apakah demo membutuhkan push notification atau cukup polling dan layar notifikasi.
- Pastikan kebutuhan layar Friend, Safe Companion, Hotspot, Notification, Map, Report, dan Profile diikutkan ke scope Android.

### Celah sisi UI/FE

- Android belum mengintegrasikan endpoint backend; callback login/register masih TODO.
- Form register tidak memenuhi kontrak backend: belum meminta username dan phoneNumber.
- Tidak ada screen Map/Report/Profile/Companion/Friend/Notification, meskipun bottom nav menampilkan Map, Report, Profile.
- Tidak ada alur pembuatan laporan untuk memasok title atau alur unggah media dua langkah.
- Tidak ada UI untuk viewerIds, destination, durationMinutes atau menerima ownerLocation dalam sesi.
- Tidak ada layar notifikasi untuk menampilkan event SOS_ALERT, FRIEND_REQUEST, SHARE_ARRIVED, atau status laporan.
- Tidak ada mapping isAnonymous; layar sosial login masih placeholder. Kode FE tidak memakai viewerIds.
- Karena flow sumber hilang, daftar di atas adalah perbandingan terhadap FE yang ada dan kebutuhan eksplisit pada brief, bukan validasi seluruh layar yang direncanakan.

## 7. Tidak Terverifikasi

- Isi dan kelengkapan alur_aplikasi_resq.md serta catatan konfirmasi di dalamnya: berkas tidak ada pada working tree, daftar berkas Git, atau riwayat Git yang diperiksa.
- Nilai runtime AUTO_VERIFY_EMAIL. File .env tidak dibaca; kode hanya membuktikan bahwa service membaca flag tersebut.
- Apakah skema database aktif sama dengan schema.prisma/migrasi yang tersedia, jumlah baris/data fasilitas, dan hasil query produksi. Tidak ada koneksi atau operasi database dilakukan.
- Apakah provider email, Cloudinary, token Google, atau layanan notifikasi eksternal benar-benar terkonfigurasi/berfungsi; tidak ada endpoint atau layanan eksternal yang dipanggil.
- Perilaku aktual endpoint di runtime dan respons dengan data nyata; audit ini bersifat inspeksi kode.
- Build atau perilaku aplikasi Android di perangkat; tidak dijalankan karena instruksi audit melarang perubahan/tes di luar file laporan.
- Isi panduan video yang seharusnya disajikan dan kebijakan privasi nomor telepon teman/penerima SOS; keputusan produk belum tersedia.
