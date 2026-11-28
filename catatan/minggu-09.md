# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan
Minggu ini saya mengimplementasikan exception handling di tiga file. Pertama mengubah konstruktor PeminjamanBentrokException, KuotaHabisException, dan StatusTidakSahException agar pesannya jelas. Kedua mengisi method ubahStatus di Peminjaman untuk memvalidasi perpindahan status sesuai aturan bisnis. Ketiga mengisi method ajukan di JadwalPeminjaman untuk memeriksa bentrok dan kuota laptop sebelum menambah peminjaman.

## Keputusan desain
Saya memutuskan bahwa peminjaman berstatus DIAJUKAN tidak dihitung dalam kuota laptop karena belum tentu disetujui. Hanya DISETUJUI dan DIPINJAM yang dihitung. Peminjaman berstatus DITOLAK dan DIBATALKAN tidak menempati jadwal karena tidak aktif.

## Kendala
Kendala utama adalah memahami bahwa Peminjam adalah record sehingga methodnya bukan getId() melainkan id(). Selain itu perlu memastikan status tidak berubah jika perpindahan tidak sah sesuai prinsip fail-fast.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: ubahStatus, ajukan, konstruktor exception
- Prompt utama:
  1. Bagaimana implementasi ubahStatus dengan switch expression di Java?
  2. Bagaimana cek kuota laptop di JadwalPeminjaman?
  3. Bagaimana konstruktor exception yang pesannya jelas?
- Yang saya ubah atau tolak dari saran AI: saya ubah getId() menjadi id() setelah mengetahui Peminjam adalah record bukan class biasa
- Satu hal yang saya pahami lebih baik sekarang: perbedaan record dan class di Java, record menggunakan accessor method tanpa prefix get