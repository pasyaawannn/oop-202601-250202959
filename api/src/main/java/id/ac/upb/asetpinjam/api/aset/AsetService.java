package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Minggu 12: logika aplikasi di antara controller dan repository.
 * Objek aset dibuat lewat AsetFactory dari modul core.
 */
@Service
public class AsetService {

    private final AsetRepository repository;

    public AsetService(AsetRepository repository) {
        this.repository = repository;
    }

    /** Buat aset dari permintaan lalu simpan. Kode yang sudah ada melempar AsetSudahAdaException. */
    public AsetResponse buat(AsetRequest permintaan) {
        if (permintaan == null) {
            throw new IllegalArgumentException("Permintaan tidak boleh kosong");
        }
        if (permintaan.jenis() == null) {
            throw new IllegalArgumentException("Jenis aset wajib diisi");
        }
        if (permintaan.kode() != null && repository.cariByKode(permintaan.kode()).isPresent()) {
            throw new AsetSudahAdaException(permintaan.kode());
        }
        Aset aset = AsetFactory.buat(
                permintaan.jenis(), permintaan.kode(), permintaan.nama(), atributUntuk(permintaan));
        repository.simpan(aset);
        return AsetResponse.dari(aset);
    }

    /** Tidak ketemu melempar AsetTidakDitemukanException. */
    public AsetResponse cari(String kode) {
        return repository.cariByKode(kode)
                .map(AsetResponse::dari)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
    }

    public List<AsetResponse> semua() {
        return repository.semua().stream().map(AsetResponse::dari).toList();
    }

    /** Tidak ketemu melempar AsetTidakDitemukanException. */
    public void hapus(String kode) {
        if (!repository.hapus(kode)) {
            throw new AsetTidakDitemukanException(kode);
        }
    }

    /**
     * Memetakan atribut permintaan ke urutan yang diminta AsetFactory sesuai jenis.
     * Atribut yang kosong (null) menjadi array lebih pendek, sehingga AsetFactory yang
     * menolaknya dengan IllegalArgumentException, bukan NullPointerException.
     */
    private static String[] atributUntuk(AsetRequest p) {
        JenisAset jenis = p.jenis();
        return switch (jenis) {
            case RUANG -> p.kapasitas() == null
                    ? new String[0]
                    : new String[] {String.valueOf(p.kapasitas())};
            case LAPTOP -> p.spesifikasi() == null || p.nomorInventaris() == null
                    ? new String[0]
                    : new String[] {p.spesifikasi(), p.nomorInventaris()};
            case ALAT_LAB -> p.laboratorium() == null || p.tingkatRisiko() == null
                    ? new String[0]
                    : new String[] {p.laboratorium(), p.tingkatRisiko()};
        };
    }
}