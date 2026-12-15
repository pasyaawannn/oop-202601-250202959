package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.laptop;
import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcPeminjamanDAO;
import id.ac.upb.asetpinjam.dao.Koneksi;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/** Tes buatan sendiri untuk A-11 dan A-12. Butuh database, dilewati bila DB_URL tidak diatur. */
@Tag("week11")
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class DaoMahasiswaTest {

    @Test
    void ruangDanLaptopTersimpanDenganAtributMasingMasing() {
        var dao = new JdbcAsetDAO(Koneksi::baru);
        dao.hapus("MHS-R1");
        dao.hapus("MHS-L1");
        var laptop = laptop("MHS-L1");
        laptop.setStatus(StatusAset.DIPINJAM);
        try {
            dao.simpan(ruang("MHS-R1"));
            dao.simpan(laptop);

            var ruangBaca = (Ruang) dao.cariByKode("MHS-R1").orElseThrow();
            var laptopBaca = (Laptop) dao.cariByKode("MHS-L1").orElseThrow();

            assertThat(ruangBaca.getKapasitas()).isEqualTo(20);
            assertThat(laptopBaca.getNomorInventaris()).isEqualTo("INV-MHS-L1");
            assertThat(laptopBaca.getStatus()).isEqualTo(StatusAset.DIPINJAM);
        } finally {
            dao.hapus("MHS-R1");
            dao.hapus("MHS-L1");
        }
    }

    @Test
    void peminjamBaruIkutTersimpanBersamaPeminjaman() {
        var asetDao = new JdbcAsetDAO(Koneksi::baru);
        var dao = new JdbcPeminjamanDAO(Koneksi::baru, asetDao);
        var aset = ruang("MHS-R2");
        var p = pinjam("MHS-P2", peminjam("MHS-PM2"), aset, 9, 11);
        try {
            asetDao.simpan(aset);
            dao.simpan(p);

            var baca = dao.cariById("MHS-P2").orElseThrow();

            assertThat(baca.getPeminjam().id()).isEqualTo("MHS-PM2");
            assertThat(baca.getAset().getKode()).isEqualTo("MHS-R2");
            assertThat(baca.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
        } finally {
            hapusBaris("DELETE FROM peminjaman WHERE id = ?", "MHS-P2");
            asetDao.hapus("MHS-R2");
            hapusBaris("DELETE FROM peminjam WHERE id = ?", "MHS-PM2");
        }
    }

    private static void hapusBaris(String sql, String id) {
        try (Connection c = Koneksi.baru(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }
}