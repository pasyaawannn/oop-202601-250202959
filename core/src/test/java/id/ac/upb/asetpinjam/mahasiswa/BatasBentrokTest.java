package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * FOLDER INI MILIK ANDA. Tulis tes Anda sendiri di sini (minggu 7 dan seterusnya).
 *
 * <p>Tes dosen sengaja tidak menentukan: apakah peminjaman 09:00-11:00 dan 11:00-13:00 pada aset yang sama
 * bentrok? Putuskan, catat alasannya di docs/asumsi.md, lalu tuliskan tesnya di sini.
 * Hapus @Disabled setelah Anda mengisinya.
 *
 * <p>Syarat minggu 10: folder ini memuat minimal 8 tes (tidak termasuk contoh bawaan ini).
 */
@Tag("week7")
class BatasBentrokTest {

    @Test
    void selesaiSamaDenganMulaiTidakBentrok() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        var aset = TestSupport.ruang("R-01");
        jadwal.tambah(pinjam("P-01", TestSupport.peminjam("PM1"), aset, 9, 11));

        var berikutnya = pinjam("P-02", TestSupport.peminjam("PM2"), aset, 11, 13);

        assertThat(jadwal.bentrok(berikutnya)).isFalse();
    }

    @Test
    void tumpangTindihBentrok() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        var aset = TestSupport.ruang("R-02");
        jadwal.tambah(pinjam("P-03", TestSupport.peminjam("PM1"), aset, 9, 12));

        var berikutnya = pinjam("P-04", TestSupport.peminjam("PM2"), aset, 10, 13);

        assertThat(jadwal.bentrok(berikutnya)).isTrue();
    }
}
