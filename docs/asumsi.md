# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. Contoh:

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: tidak bentrok
- Alasan: waktu selesai peminjaman pertama sama dengan waktu mulai peminjaman kedua, tidak tumpang tindih
- Dampak ke kode: JadwalPeminjaman.bentrok()
- Tes yang membuktikan: BatasBentrokTest.selesaiSamaDenganMulaiTidakBentrok

## A-02: perhitungan denda per hari
- Pertanyaan: bagaimana denda dihitung bila terlambat 1 menit atau 25 jam?
- Keputusan: dibulatkan ke atas, 1 menit = 1 hari, 25 jam = 2 hari
- Alasan: sistem hanya mengenal hari bulat
- Dampak ke kode: hitungDenda()
- Tes yang membuktikan: (belum diimplementasi)

## A-03: normalisasi kode aset
- Pertanyaan: apakah kode aset perlu di-trim atau diubah ke huruf besar?
- Keputusan: tidak dinormalisasi
- Alasan: soal tidak mewajibkan
- Dampak ke kode: Aset.java konstruktor
- Tes yang membuktikan: Minggu02AsetTest

## A-04: rumus denda progresif
- Pertanyaan: bagaimana rumus denda progresif yang makin berat saat makin lama?
- Keputusan: progresif = flat + (flat x hari / 10)
- Alasan: makin lama makin mahal, tidak pernah lebih murah dari flat, dan hari 0 = 0
- Dampak ke kode: DendaProgresif.java
- Tes yang membuktikan: Minggu05AbstraksiTest

## A-05: DIAJUKAN dihitung dalam kuota
- Pertanyaan: apakah peminjaman berstatus DIAJUKAN dihitung dalam kuota laptop?
- Keputusan: tidak, hanya DISETUJUI dan DIPINJAM yang dihitung
- Alasan: DIAJUKAN belum tentu disetujui sehingga tidak adil mengurangi kuota
- Dampak ke kode: JadwalPeminjaman.ajukan()
- Tes yang membuktikan: Minggu09ExceptionTest

## A-06: DITOLAK/DIBATALKAN menempati jadwal
- Pertanyaan: apakah DITOLAK atau DIBATALKAN masih menempati jadwal?
- Keputusan: tidak, peminjaman berstatus DITOLAK atau DIBATALKAN dilewati saat memeriksa bentrok
- Alasan: peminjaman yang sudah ditolak atau dibatalkan tidak aktif sehingga tidak perlu menempati jadwal
- Dampak ke kode: JadwalPeminjaman.bentrok() melewati status DITOLAK dan DIBATALKAN
- Tes yang membuktikan: AturanMahasiswaTest.ditolakTidakMenempatiJadwal, AturanMahasiswaTest.dibatalkanTidakMenempatiJadwal

## A-07: meminjam aset yang sama dua kali pada hari yang sama
- Pertanyaan: bolehkah satu peminjam meminjam aset yang sama dua kali pada hari yang sama?
- Keputusan: boleh, selama rentang waktunya tidak bentrok
- Alasan: tidak ada aturan pasti yang melarang, dan bentrok sudah dijaga oleh bentrok()
- Dampak ke kode: tidak ada aturan tambahan, hanya JadwalPeminjaman.bentrok()
- Tes yang membuktikan: AturanMahasiswaTest.asetSamaDuaKaliSehariBolehJikaTidakBentrok

## A-08: kondisi aset memburuk saat kembali tanpa saksi
- Pertanyaan: siapa menanggung biaya bila kondisi aset saat kembali lebih buruk dan tidak ada saksi?
- Keputusan: peminjam yang menanggung
- Alasan: aset berada dalam tanggung jawab peminjam selama status DIPINJAM
- Dampak ke kode: belum diimplementasikan, hanya keputusan kebijakan
- Tes yang membuktikan: belum ada

## A-09: aset rusak setelah pengajuan disetujui
- Pertanyaan: apa yang terjadi pada pengajuan DISETUJUI bila aset dinyatakan rusak sebelum serah terima?
- Keputusan: petugas membatalkan pengajuan (DISETUJUI ke DIBATALKAN) dan status aset diubah menjadi RUSAK
- Alasan: aset rusak tidak boleh dipinjam, dan DISETUJUI ke DIBATALKAN adalah perpindahan yang sah
- Dampak ke kode: Peminjaman.ubahStatus dan Aset.bisaDipinjam. Pembatalan dilakukan manual, tidak otomatis
- Tes yang membuktikan: belum ada

## A-10: pembatalan mendadak
- Pertanyaan: apakah pembatalan kurang dari 1 jam sebelum mulai dikenai sanksi? Bolehkah DIAJUKAN langsung DIBATALKAN?
- Keputusan: tidak ada sanksi waktu, dan DIAJUKAN tidak boleh langsung DIBATALKAN (hanya DISETUJUI yang boleh)
- Alasan: mengikuti tabel perpindahan di aturan-bisnis.md, dan kode tidak membandingkan waktu pembatalan dengan waktu mulai
- Dampak ke kode: Peminjaman.ubahStatus melempar StatusTidakSahException untuk DIAJUKAN ke DIBATALKAN
- Tes yang membuktikan: AturanMahasiswaTest.diajukanTidakBisaLangsungDibatalkan

## A-11: pemetaan hierarki aset ke satu tabel
- Pertanyaan: bagaimana Ruang, Laptop, dan AlatLab dipetakan ke tabel database?
- Keputusan: satu tabel aset dengan kolom jenis sebagai pembeda. Kolom khusus jenis lain diisi NULL, dan skema bawaan dosen tidak diubah
- Alasan: semua() dan cariByKode() cukup membaca satu tabel tanpa join, dan skema dari dosen sudah menyediakan kolom untuk tiap jenis
- Dampak ke kode: JdbcAsetDAO (isiAtributJenis memakai setNull, petakan membuat objek lewat AsetFactory)
- Tes yang membuktikan: DaoMahasiswaTest.ruangDanLaptopTersimpanDenganAtributMasingMasing, Minggu11DaoTest

## A-12: peminjam disimpan bersama peminjaman
- Pertanyaan: bagaimana jika peminjam belum ada di tabel peminjam saat peminjaman disimpan?
- Keputusan: JdbcPeminjamanDAO.simpan menyimpan baris peminjam lebih dulu bila belum ada (ON CONFLICT DO NOTHING), baru menyimpan peminjaman
- Alasan: tabel peminjaman punya foreign key ke peminjam, dan tidak ada DAO khusus peminjam
- Dampak ke kode: JdbcPeminjamanDAO.simpan
- Tes yang membuktikan: DaoMahasiswaTest.peminjamBaruIkutTersimpanBersamaPeminjaman, Minggu11DaoTest

## A-13: PostgreSQL dipasang langsung, bukan lewat Docker
- Pertanyaan: bagaimana database dijalankan untuk minggu 11?
- Keputusan: PostgreSQL 16 dipasang langsung di Windows, dengan user dan database asetpinjam, lalu sql/schema.sql dan sql/seed.sql dimuat lewat psql
- Alasan: laptop berspesifikasi terbatas (Celeron, RAM 8 GB), dan panduan dosen membolehkan jalur ini untuk minggu 11
- Dampak ke kode: tidak ada, Koneksi.baru() hanya membaca DB_URL, DB_USER, dan DB_PASSWORD
- Tes yang membuktikan: Minggu11DaoTest, DaoMahasiswaTest

## A-14: pemetaan AsetRequest ke atribut AsetFactory
- Pertanyaan: bagaimana AsetRequest dipetakan ke atribut AsetFactory, terutama bila ada atribut yang null?
- Keputusan: AsetService memilih atribut sesuai jenis. Bila ada atribut yang dibutuhkan jenis itu bernilai null, service meneruskan array kosong sehingga AsetFactory menolaknya dengan IllegalArgumentException
- Alasan: menghindari NullPointerException, dan pesan error tetap seragam dari AsetFactory. GlobalExceptionHandler mengubahnya menjadi HTTP 400
- Dampak ke kode: AsetService.atributUntuk dan GlobalExceptionHandler.argumenSalah
- Tes yang membuktikan: Minggu12AsetApiTest, dan uji manual di Swagger (POST tanpa kapasitas menghasilkan 400 dengan pesan "Jenis RUANG butuh 1 atribut, diberikan 0")

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.
