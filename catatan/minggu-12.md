# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Yang saya kerjakan
Saya mengisi AsetController, AsetService, dan GlobalExceptionHandler. Controller hanya menerima request HTTP dan memilih kode respons (201, 200, 204). Service membuat aset lewat AsetFactory dari modul core, menyimpannya ke repository, dan mengembalikan AsetResponse. GlobalExceptionHandler menerjemahkan exception menjadi respons KesalahanApi dengan kode 404, 409, dan 400.

## Keputusan desain
AsetRequest memuat atribut semua jenis aset, jadi AsetService memilih atribut sesuai jenis lalu meneruskannya ke AsetFactory. Atribut yang kosong tidak diteruskan sebagai null, sehingga AsetFactory menolaknya dengan IllegalArgumentException dan hasilnya HTTP 400, bukan error 500. Pengecekan kode ganda saya taruh di service karena itu aturan aplikasi, bukan urusan HTTP. Keputusan ini dicatat di asumsi.md (A-14).

## Kendala
Menjalankan modul api sendirian sempat gagal karena Maven tidak menemukan POM induk asetpinjam-parent. Saya mengatasinya dengan menambahkan opsi -U pada perintah spring-boot:run. Saat menguji di Swagger saya dua kali salah mengisi: kode TIDAKADA sempat saya ketik di kotak body POST sehingga muncul 400 bawaan Spring, dan teks respons 404 sempat tersalin ke kolom kode pada DELETE. Saya memperbaikinya dengan mengisi kolom path hanya dengan kodenya. Saya juga menyadari variabel DB_URL hilang saat terminal baru dibuka, sehingga tes DAO minggu 11 di-skip tanpa saya sadari.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: AsetController, AsetService, dan GlobalExceptionHandler
- Prompt utama:
  1. Saya paste docs/minggu-12.md, panduan 06, dan semua file api yang bertanda TODO,
     lalu minta controller, service, dan handler
  2. Saya paste hasil tes dan error mvn -pl api, lalu bertanya kenapa gagal
  3. "terus disini ngapain aja" saat pertama kali membuka Swagger UI
- Yang saya ubah atau tolak dari saran AI: saya tidak hanya percaya pada tes otomatis. Saya menguji manual di Swagger untuk memastikan 201, 409, 400, 404, dan 204 benar-benar muncul, dan memeriksa bentuk JSON KesalahanApi-nya.
- Satu hal yang saya pahami lebih baik sekarang: controller hanya mengurus HTTP, logika ada di service, dan GlobalExceptionHandler yang mengubah exception menjadi kode HTTP