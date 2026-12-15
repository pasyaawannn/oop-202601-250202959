# Catatan Minggu 11: Persistensi Data: DAO dan JDBC

## Yang saya kerjakan
Saya mengisi JdbcAsetDAO dan JdbcPeminjamanDAO agar data aset dan peminjaman tersimpan di PostgreSQL lewat JDBC. Semua query memakai PreparedStatement dengan try-with-resources, dan SQLException dibungkus DataAksesException. Objek aset dari baris database dibuat lewat AsetFactory, lalu status dan kondisinya dipulihkan dengan setStatus dan setKondisi.

## Keputusan desain
Hierarki Ruang, Laptop, dan AlatLab saya simpan di satu tabel aset dengan kolom jenis, kolom khusus jenis lain diisi NULL (skema bawaan tidak diubah). Untuk peminjaman, peminjam disimpan lebih dulu bila belum ada supaya foreign key tidak gagal, dan peminjam dimuat lewat JOIN. Status peminjaman dipulihkan dengan setStatusDariPenyimpanan, bukan ubahStatus, karena data dari database sudah pernah divalidasi.

## Kendala
Docker belum terpasang di laptop saya, dan spesifikasinya terbatas (Celeron, RAM 8 GB). Panduan dosen membolehkan PostgreSQL dipasang langsung, jadi saya memasang PostgreSQL 16 di Windows, membuat user dan database asetpinjam, lalu memuat sql/schema.sql dan sql/seed.sql lewat psql. Saya juga sempat salah mengira tombol Next di Stack Builder harus diklik, padahal program itu tidak diperlukan.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: JdbcAsetDAO, JdbcPeminjamanDAO, dan langkah memasang PostgreSQL
- Prompt utama:
  1. Saya paste docs/minggu-11.md, panduan 05, kode DAO, Koneksi, dan skema SQL, lalu minta implementasi kedua DAO
  2. "Docker tidak dikenali di PowerShell", lalu minta jalur alternatif untuk laptop saya
  3. Bertanya "untuk locale?" dan "apa ini" saat memasang PostgreSQL, lalu minta langkah satu per satu
- Yang saya ubah atau tolak dari saran AI: (isi sendiri)
- Satu hal yang saya pahami lebih baik sekarang: PreparedStatement mengirim input sebagai parameter, sehingga input berbahaya seperti X'; DROP TABLE aset;-- hanya tersimpan sebagai teks biasa