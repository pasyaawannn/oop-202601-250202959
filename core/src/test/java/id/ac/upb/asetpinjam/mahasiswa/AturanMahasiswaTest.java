package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.laptop;
import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Tes buatan sendiri: membuktikan keputusan di docs/asumsi.md dan pola minggu 10. */
@Tag("week10")
class AturanMahasiswaTest {

    @Test
    void ditolakTidakMenempatiJadwal() {
        var jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        var aset = ruang("R-10");
        var lama = pinjam("T-1", peminjam("PM-1"), aset, 9, 11);
        jadwal.tambah(lama);
        lama.ubahStatus(StatusPeminjaman.DITOLAK);

        var baru = pinjam("T-2", peminjam("PM-2"), aset, 9, 11);

        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    @Test
    void dibatalkanTidakMenempatiJadwal() {
        var jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        var aset = ruang("R-11");
        var lama = pinjam("T-3", peminjam("PM-1"), aset, 9, 11);
        jadwal.tambah(lama);
        lama.ubahStatus(StatusPeminjaman.DISETUJUI);
        lama.ubahStatus(StatusPeminjaman.DIBATALKAN);

        var baru = pinjam("T-4", peminjam("PM-2"), aset, 9, 11);

        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    @Test
    void diajukanTidakDihitungDalamKuotaLaptop() {
        int kuota = Varian.aktif().kuotaLaptop;
        var jadwal = new JadwalPeminjaman(kuota);
        var pm = peminjam("PM-3");
        for (int i = 0; i < kuota; i++) {
            jadwal.tambah(pinjam("D-" + i, pm, laptop("LP-" + i), 9, 10));
        }
        var baru = pinjam("D-baru", pm, laptop("LP-baru"), 9, 10);

        assertThatCode(() -> jadwal.ajukan(baru)).doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(kuota + 1);
    }

    @Test
    void kuotaHabisPesanMemuatIdPeminjamDanAngkaKuota() {
        int kuota = Varian.aktif().kuotaLaptop;
        var jadwal = new JadwalPeminjaman(kuota);
        var pm = peminjam("PM-4");
        for (int i = 0; i < kuota; i++) {
            var p = pinjam("K-" + i, pm, laptop("LK-" + i), 9, 10);
            jadwal.tambah(p);
            p.ubahStatus(StatusPeminjaman.DISETUJUI);
        }
        var lagi = pinjam("K-lagi", pm, laptop("LK-lagi"), 9, 10);

        assertThatThrownBy(() -> jadwal.ajukan(lagi))
                .isInstanceOf(KuotaHabisException.class)
                .hasMessageContaining("PM-4")
                .hasMessageContaining(String.valueOf(kuota));
    }

    @Test
    void statusAkhirTidakBisaPindahLagi() {
        var p = pinjam("S-1", peminjam("PM-5"), ruang("R-12"), 9, 11);
        p.ubahStatus(StatusPeminjaman.DITOLAK);

        assertThatThrownBy(() -> p.ubahStatus(StatusPeminjaman.DISETUJUI))
                .isInstanceOf(StatusTidakSahException.class)
                .hasMessageContaining("DITOLAK")
                .hasMessageContaining("DISETUJUI");
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DITOLAK);
    }

    @Test
    void ubahStatusNullDitolakDanStatusTidakBerubah() {
        var p = pinjam("S-2", peminjam("PM-6"), ruang("R-13"), 9, 11);

        assertThatThrownBy(() -> p.ubahStatus(null))
                .isInstanceOf(StatusTidakSahException.class);
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
    }

    @Test
    void dendaProgresifHariKe30LebihMahalDariFlat() {
        var aset = ruang("R-14");

        long flat = new DendaFlat().hitung(aset, 30);
        long progresif = new DendaProgresif().hitung(aset, 30);

        assertThat(progresif).isGreaterThan(flat);
    }

    @Test
    void layananDendaMemakaiStrategiYangDisuntikkan() {
        var aset = ruang("R-15");
        var flat = new LayananDenda(new DendaFlat());
        var progresif = new LayananDenda(new DendaProgresif());

        assertThat(flat.hitung(aset, 30)).isEqualTo(aset.hitungDenda(30));
        assertThat(progresif.hitung(aset, 30)).isNotEqualTo(flat.hitung(aset, 30));
        assertThatThrownBy(() -> new LayananDenda(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void dendaLaptopMengikutiTarifVarian() {
        long diharapkan = 3L * 2 * Varian.aktif().dendaPerHari;

        assertThat(laptop("L-V").hitungDenda(3)).isEqualTo(diharapkan);
    }

    @Test
    void factoryMenolakJenisNullDanJumlahAtributSalah() {
        assertThatThrownBy(() -> AsetFactory.buat(null, "X-1", "Aset", "1"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-16", "Ruang"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-16", "Laptop", "i5"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakAngkaDanRisikoTidakValid() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-17", "Ruang", "abc"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-18", "Ruang", "0"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "A-1", "Osiloskop", "Lab Fisika", "SANGAT"))
                .isInstanceOf(IllegalArgumentException.class);
    }
        @Test
    void asetSamaDuaKaliSehariBolehJikaTidakBentrok() {
        var jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        var aset = ruang("R-20");
        var pm = peminjam("PM-7");
        jadwal.tambah(pinjam("H-1", pm, aset, 8, 10));

        var kedua = pinjam("H-2", pm, aset, 13, 15);

        assertThatCode(() -> jadwal.ajukan(kedua)).doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(2);
    }

    @Test
    void diajukanTidakBisaLangsungDibatalkan() {
        var p = pinjam("B-1", peminjam("PM-8"), ruang("R-21"), 9, 11);

        assertThatThrownBy(() -> p.ubahStatus(StatusPeminjaman.DIBATALKAN))
                .isInstanceOf(StatusTidakSahException.class)
                .hasMessageContaining("DIAJUKAN")
                .hasMessageContaining("DIBATALKAN");
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
    }
}