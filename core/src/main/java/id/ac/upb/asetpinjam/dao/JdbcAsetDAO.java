package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11: implementasi JDBC. PreparedStatement, try-with-resources, dan SQLException
 * dibungkus DataAksesException. Objek dari baris database dibuat lewat AsetFactory.
 */
public class JdbcAsetDAO implements AsetDAO {

    private static final String SQL_SIMPAN =
            "INSERT INTO aset (kode, nama, jenis, status, kondisi, kapasitas, spesifikasi, "
            + "nomor_inventaris, laboratorium, tingkat_risiko) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_CARI =
            "SELECT kode, nama, jenis, status, kondisi, kapasitas, spesifikasi, nomor_inventaris, "
            + "laboratorium, tingkat_risiko FROM aset WHERE kode = ?";
    private static final String SQL_SEMUA =
            "SELECT kode, nama, jenis, status, kondisi, kapasitas, spesifikasi, nomor_inventaris, "
            + "laboratorium, tingkat_risiko FROM aset ORDER BY kode";
    private static final String SQL_PERBARUI =
            "UPDATE aset SET nama = ?, jenis = ?, status = ?, kondisi = ?, kapasitas = ?, "
            + "spesifikasi = ?, nomor_inventaris = ?, laboratorium = ?, tingkat_risiko = ? WHERE kode = ?";
    private static final String SQL_HAPUS = "DELETE FROM aset WHERE kode = ?";

    private final Supplier<Connection> sumberKoneksi;

    public JdbcAsetDAO(Supplier<Connection> sumberKoneksi) {
        this.sumberKoneksi = sumberKoneksi;
    }

    @Override
    public void simpan(Aset aset) {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(SQL_SIMPAN)) {
            ps.setString(1, aset.getKode());
            ps.setString(2, aset.getNama());
            ps.setString(3, aset.getJenis().name());
            ps.setString(4, aset.getStatus().name());
            ps.setString(5, aset.getKondisi().name());
            isiAtributJenis(ps, aset, 6);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan aset " + aset.getKode(), e);
        }
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(SQL_CARI)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(petakan(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari aset " + kode, e);
        }
    }

    @Override
    public List<Aset> semua() {
        List<Aset> hasil = new ArrayList<>();
        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(SQL_SEMUA);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(petakan(rs));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca semua aset", e);
        }
        return hasil;
    }

    @Override
    public void perbarui(Aset aset) {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(SQL_PERBARUI)) {
            ps.setString(1, aset.getNama());
            ps.setString(2, aset.getJenis().name());
            ps.setString(3, aset.getStatus().name());
            ps.setString(4, aset.getKondisi().name());
            isiAtributJenis(ps, aset, 5);
            ps.setString(10, aset.getKode());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui aset " + aset.getKode(), e);
        }
    }

    @Override
    public boolean hapus(String kode) {
        try (Connection c = sumberKoneksi.get(); PreparedStatement ps = c.prepareStatement(SQL_HAPUS)) {
            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus aset " + kode, e);
        }
    }

    /** Mengisi 5 kolom khusus jenis mulai indeks i; kolom jenis lain diisi NULL. */
    private static void isiAtributJenis(PreparedStatement ps, Aset aset, int i) throws SQLException {
        if (aset instanceof Ruang r) {
            ps.setInt(i, r.getKapasitas());
        } else {
            ps.setNull(i, Types.INTEGER);
        }
        if (aset instanceof Laptop l) {
            ps.setString(i + 1, l.getSpesifikasi());
            ps.setString(i + 2, l.getNomorInventaris());
        } else {
            ps.setNull(i + 1, Types.VARCHAR);
            ps.setNull(i + 2, Types.VARCHAR);
        }
        if (aset instanceof AlatLab a) {
            ps.setString(i + 3, a.getLaboratorium());
            ps.setString(i + 4, a.getTingkatRisiko().name());
        } else {
            ps.setNull(i + 3, Types.VARCHAR);
            ps.setNull(i + 4, Types.VARCHAR);
        }
    }

    private static Aset petakan(ResultSet rs) throws SQLException {
        JenisAset jenis = JenisAset.valueOf(rs.getString("jenis"));
        String[] atribut = switch (jenis) {
            case RUANG -> new String[] {String.valueOf(rs.getInt("kapasitas"))};
            case LAPTOP -> new String[] {rs.getString("spesifikasi"), rs.getString("nomor_inventaris")};
            case ALAT_LAB -> new String[] {rs.getString("laboratorium"), rs.getString("tingkat_risiko")};
        };
        Aset aset = AsetFactory.buat(jenis, rs.getString("kode"), rs.getString("nama"), atribut);
        aset.setStatus(StatusAset.valueOf(rs.getString("status")));
        aset.setKondisi(Kondisi.valueOf(rs.getString("kondisi")));
        return aset;
    }
}