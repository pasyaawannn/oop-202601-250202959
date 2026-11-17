# Catatan Minggu 07: Koleksi

## Yang saya kerjakan
Minggu ini saya mengimplementasikan empat method di JadwalPeminjaman yaitu bentrok, semuaUrutMulai, perAset, dan hapus. Saya juga menulis tes sendiri di BatasBentrokTest untuk membuktikan keputusan batas waktu bentrok yang sudah dicatat di asumsi.md.

## Keputusan desain
Saya memutuskan bahwa peminjaman 09:00-11:00 dan 11:00-13:00 pada aset yang sama tidak bentrok karena waktu selesai pertama sama dengan waktu mulai kedua sehingga
tidak ada tumpang tindih. Untuk struktur data internal saya tetap memakai List saja karena operasi yang dibutuhkan tidak memerlukan pencarian cepat berdasarkan kunci.

## Kendala
Kendala utama adalah memahami logika bentrok menggunakan isBefore dan isAfter. Dua rentang waktu tidak bentrok jika mulai baru >= selesai lama atau selesai baru <= mulai lama, kebalikannya berarti bentrok.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: logika bentrok, semuaUrutMulai, perAset, hapus, BatasBentrokTest
- Prompt utama:
  1. Bagaimana logika cek bentrok dua rentang waktu di Java?
  2. Bagaimana mengelompokkan List berdasarkan kunci menggunakan HashMap?
  3. Bagaimana cara menulis tes bentrok menggunakan TestSupport?
- Yang saya ubah atau tolak dari saran AI: nama variabel dan ID tes
- Satu hal yang saya pahami lebih baik sekarang: cara menggunakan Comparator untuk mengurutkan List dan computeIfAbsent untuk mengelompokkan data ke Map