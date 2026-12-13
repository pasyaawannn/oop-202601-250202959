package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

/** Minggu 10: pola Factory. Satu pintu untuk membuat aset dari jenisnya. */
public final class AsetFactory {

    private AsetFactory() {
    }

    /**
     * Buat aset sesuai jenis. Urutan atribut:
     * RUANG    : [kapasitas]
     * LAPTOP   : [spesifikasi, nomorInventaris]
     * ALAT_LAB : [laboratorium, tingkatRisiko (nama enum TingkatRisiko)]
     * Jumlah atribut salah, angka tidak valid, atau jenis null: IllegalArgumentException.
     */
    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis aset tidak boleh null");
        }
        if (atribut == null) {
            throw new IllegalArgumentException("Atribut tidak boleh null");
        }
        for (String a : atribut) {
            if (a == null) {
                throw new IllegalArgumentException("Atribut tidak boleh berisi null");
            }
        }

        switch (jenis) {
            case RUANG:
                periksaJumlah(jenis, atribut, 1);
                return new Ruang(kode, nama, parseKapasitas(atribut[0]));
            case LAPTOP:
                periksaJumlah(jenis, atribut, 2);
                return new Laptop(kode, nama, atribut[0], atribut[1]);
            case ALAT_LAB:
                periksaJumlah(jenis, atribut, 2);
                return new AlatLab(kode, nama, atribut[0], parseRisiko(atribut[1]));
            default:
                throw new IllegalArgumentException("Jenis aset tidak dikenal: " + jenis);
        }
    }

    private static void periksaJumlah(JenisAset jenis, String[] atribut, int diharapkan) {
        if (atribut.length != diharapkan) {
            throw new IllegalArgumentException(
                    "Jenis " + jenis + " butuh " + diharapkan + " atribut, diberikan " + atribut.length);
        }
    }

    private static int parseKapasitas(String teks) {
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Kapasitas bukan angka: " + teks, e);
        }
    }

    private static TingkatRisiko parseRisiko(String teks) {
        try {
            return TingkatRisiko.valueOf(teks.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Tingkat risiko tidak dikenal: " + teks, e);
        }
    }
}