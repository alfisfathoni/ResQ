# Sumber Data Fasilitas

## OpenStreetMap

Data fasilitas yang diambil dari OpenStreetMap wajib mencantumkan atribusi **© OpenStreetMap contributors**. Data OpenStreetMap dilisensikan di bawah Open Database License (ODbL). Dataset yang dikirim ke API berada di `prisma/seed/facilities.json` setelah proses fetch dijalankan manual.

## Cakupan geografis

Skrip mengambil data dalam bounding box Overpass Jabodetabek berikut (urutan: selatan, barat, utara, timur). Nilai ini menjadi default dan dapat diganti dengan `--bbox south,west,north,east` saat menjalankan fetch:

- Selatan: `-6.8`
- Barat: `106.3`
- Utara: `-5.9`
- Timur: `107.3`

Rentang ini mencakup Jakarta dan sekitarnya, termasuk Bogor/Depok, Tangerang, dan Bekasi. Skrip memakai titik node atau `center` yang dikembalikan Overpass untuk way/relation, membulatkan koordinat ke enam desimal, dan hanya menyimpan objek bernama.

## Pemetaan tag dan batas per jenis

| Jenis fasilitas | Tag OpenStreetMap yang dipakai | `FacilityType` | Batas maksimum terpilih |
| --- | --- | --- | ---: |
| Kantor polisi | `amenity=police` | `POLICE` | 80 |
| Rumah sakit | `amenity=hospital` atau `healthcare=hospital` | `HOSPITAL` | 80 |
| Klinik/puskesmas | `amenity=clinic`, `healthcare=clinic`, atau `healthcare=centre` | `CLINIC` | 100 |
| Pos pemadam kebakaran | `amenity=fire_station` | `FIRE_STATION` | 50 |
| Halte bus | `highway=bus_stop` atau `public_transport=platform` dengan `bus=yes` | `BUS_STOP` | 200 |
| Stasiun kereta/MRT/LRT | `railway=station`, `railway=halt`, `station=subway`, `station=light_rail`, atau `public_transport=station` dengan tag `railway` | `TRAIN_STATION` | 80 |

Pemilihan dibatasi per jenis dan deterministik. Jika hasil melebihi batas, skrip membagi titik ke sel grid 0,05° lalu memilih bergiliran antar sel, dengan nama sebagai urutan di dalam sel, agar sebaran wilayah lebih merata. Duplikat nama+jenis dan titik sejenis yang berjarak kurang dari 30 meter dibuang. Skrip membuat satu query per jenis; kegagalan suatu jenis dicatat, jenis lain tetap diminta, dan proses keluar non-nol tanpa menulis file bila ada query gagal. Hasil harus memiliki sedikitnya 80 fasilitas dan keenam jenis terwakili sebelum file seed ditulis.

Contoh bounding box khusus: `npm run fetch:facilities -- --bbox -6.8,106.3,-5.9,107.3`. Setiap jenis memiliki percobaan ulang terbatas dan jeda antar-query.

Pemeriksa melaporkan jumlah aktual terhadap target minimum **8 per jenis** dan **80 total**. Pemeriksa menggunakan bounding box default di atas.

## Prosedur penggantian data (dijalankan manusia)

Jalankan langkah berikut secara berurutan dari direktori `backend/`:

1. `npm run fetch:facilities` — meminta data ke Overpass dan menghasilkan `prisma/seed/facilities.json`. Skrip fetch tidak dijalankan otomatis saat proses implementasi; ia menimpa file itu hanya ketika manusia menjalankannya.
2. `npm run check:facilities` — memeriksa jumlah, tipe, nama, koordinat, batas geografis, duplikat, dan presisi.
3. Cocokkan beberapa titik acak di peta. Pastikan nama, jenis, dan posisi tampak benar sebelum mengganti data database.
4. `npm run reset:facilities -- --confirm` — menghapus **hanya** semua baris di tabel `facility`; skrip menolak tanpa flag tersebut dan menolak `NODE_ENV=production`.
5. `npm run seed` — mengisi ulang data fasilitas dari file seed. Seed tetap idempoten dan additive-only.

Seed fasilitas bersifat additive-only. Baris JSON dicocokkan dengan baris database menggunakan `name` + `type` + `latitude` + `longitude`; nilai koordinat `Decimal` dari Prisma dikonversi ke `Number` dan kedua sisi dibandingkan setelah pembulatan enam desimal. Dua fasilitas dengan nama dan jenis sama tetapi koordinat berbeda tetap dapat masuk. Baris yang cocok tidak ditimpa dan seed tidak menghapus data.

`Facility` pada `prisma/schema.prisma` hanya memiliki field skalar dan tidak mempunyai relasi Prisma. Pencarian skema tidak menemukan model lain dengan foreign key ke `Facility`; karena itu penghapusan tabel `facility` tidak menghapus baris di tabel lain lewat cascade. Skrip reset tetap secara eksplisit hanya memanggil `prisma.facility.deleteMany()`.

## Status saat ini

File `prisma/seed/facilities.json` saat ini masih memuat 77 entri lama yang disusun manual dengan koordinat perkiraan. Penambahan skrip F2 tidak mengubah file tersebut atau database. Data OSM baru berlaku setelah manusia menyelesaikan kelima langkah di atas.
