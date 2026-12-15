package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11. Aset dimuat lewat AsetDAO, peminjam lewat JOIN pada tabel peminjam.
 * Status dipulihkan dengan setStatusDariPenyimpanan, bukan ubahStatus.
 */
public class JdbcPeminjamanDAO implements PeminjamanDAO {

    private static final String SQL_PEMINJAM =
            "INSERT INTO peminjam (id, nama) VALUES (?, ?) ON CONFLICT (id) DO NOTHING";
    private static final String SQL_SIMPAN =
            "INSERT INTO peminjaman (id, peminjam_id, aset_kode, mulai, selesai, status) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_CARI =
            "SELECT p.aset_kode, p.mulai, p.selesai, p.status, m.id AS peminjam_id, m.nama AS peminjam_nama "
            + "FROM peminjaman p JOIN peminjam m ON m.id = p.peminjam_id WHERE p.id = ?";
    private static final String SQL_STATUS = "UPDATE peminjaman SET status = ? WHERE id = ?";

    private final Supplier<Connection> sumberKoneksi;
    private final AsetDAO asetDao;

    public JdbcPeminjamanDAO(Supplier<Connection> sumberKoneksi, AsetDAO asetDao) {
        this.sumberKoneksi = sumberKoneksi;
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        try (Connection c = sumberKoneksi.get();
                PreparedStatement psPeminjam = c.prepareStatement(SQL_PEMINJAM);
                PreparedStatement ps = c.prepareStatement(SQL_SIMPAN)) {
            psPeminjam.setString(1, peminjaman.getPeminjam().id());
            psPeminjam.setString(2, peminjaman.getPeminjam().nama());
            psPeminjam.executeUpdate();

            ps.setString(1, peminjaman.getId());
            ps.setString(2, peminjaman.getPeminjam().id());
            ps.setString(3, peminjaman.getAset().getKode());
            ps.setTimestamp(4, Timestamp.valueOf(peminjaman.getMulai()));
            ps.setTimestamp(5, Timestamp.valueOf(peminjaman.getSelesai()));
            ps.setString(6, peminjaman.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan peminjaman " + peminjaman.getId(), e);
        }
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(SQL_CARI)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                String asetKode = rs.getString("aset_kode");
                Aset aset = asetDao.cariByKode(asetKode).orElseThrow(
                        () -> new DataAksesException("Aset " + asetKode + " tidak ditemukan", null));
                Peminjam peminjam = new Peminjam(rs.getString("peminjam_id"), rs.getString("peminjam_nama"));
                Peminjaman hasil = new Peminjaman(id, peminjam, aset,
                        rs.getTimestamp("mulai").toLocalDateTime(),
                        rs.getTimestamp("selesai").toLocalDateTime());
                hasil.setStatusDariPenyimpanan(StatusPeminjaman.valueOf(rs.getString("status")));
                return Optional.of(hasil);
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjaman " + id, e);
        }
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        if (status == null) {
            throw new IllegalArgumentException("Status tidak boleh null");
        }
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(SQL_STATUS)) {
            ps.setString(1, status.name());
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui status peminjaman " + id, e);
        }
    }
}