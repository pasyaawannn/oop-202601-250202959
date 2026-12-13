# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan
Saya mengisi AsetFactory.buat sebagai satu pintu pembuatan Ruang, Laptop, dan AlatLab,
lalu membuat LayananDenda menerima AturanDenda lewat konstruktor (pola Strategy).
Saya menulis 13 tes di AturanMahasiswaTest untuk membuktikan keputusan di asumsi.md.
Saya juga merapikan minggu 9: bentrok() melewati peminjaman DITOLAK dan DIBATALKAN,
ajukan() menolak null, dan ubahStatus(null) melempar StatusTidakSahException.

## Keputusan desain
Parsing angka dan enum dibungkus menjadi IllegalArgumentException supaya semua kesalahan input factory memakai jenis exception yang sama. Validasi kapasitas lebih dari 0 tidak diulang di factory karena sudah dijaga konstruktor Ruang. Di asumsi.md saya mencatat bahwa DIAJUKAN tidak boleh langsung DIBATALKAN karena mengikuti tabel perpindahan status dosen.

## Kendala
Dua method tes baru sempat terhapus di dalam method sebelumnya karena kurung kurawal penutup kurang satu, sehingga compiler memberi error "';' expected". Saya mengatasinya dengan membaca nomor baris di pesan error, menemukan kurung yang hilang, lalu menambahkannya. Saya juga baru sadar bahwa isi asumsi.md saya tidak cocok dengan kode: di sana tertulis DITOLAK tetap menempati jadwal, padahal keputusan saya sebaliknya.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: AsetFactory, LayananDenda, perbaikan JadwalPeminjaman, AturanMahasiswaTest, dan perapihan asumsi.md
- Prompt utama:
  1. Saya paste docs/minggu-10.md dan panduan 04 dari dosen, lalu minta penjelasan apa aja minggu 10
- Yang saya ubah atau tolak dari saran AI: saya menolak penomoran ulang asumsi.md yang menggeser banyak entri lama. Saya memilih tetap memakai nomor lama dan hanya memperbaiki entri yang memang salah. Saya juga memperbaiki sendiri letak kurung kurawal din AturanMahasiswaTest setelah tes gagal dikompilasi.
- Satu hal yang saya pahami lebih baik sekarang: tes buatan sendiri bisa menemukan bug nyata. Tes ditolakTidakMenempatiJadwal membuktikan bentrok() versi lama masih salah.