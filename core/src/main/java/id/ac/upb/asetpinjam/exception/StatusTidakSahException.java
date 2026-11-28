package id.ac.upb.asetpinjam.exception;

/** Minggu 9: perpindahan status peminjaman tidak sah. Pesan harus menyebut status asal dan tujuan. */
public class StatusTidakSahException extends AsetPinjamException {

    public StatusTidakSahException(String asal, String tujuan) {
        super("Perpindahan status tidak sah dari " + asal + " ke " + tujuan);
    }
}
