package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetSudahAdaException;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Minggu 12-13: satu tempat memetakan exception ke respons HTTP berbentuk KesalahanApi.
 * AsetTidakDitemukanException -> 404; AsetSudahAdaException -> 409;
 * MethodArgumentNotValidException -> 400 dengan pesan per field; IllegalArgumentException -> 400.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AsetTidakDitemukanException.class)
    public ResponseEntity<KesalahanApi> tidakDitemukan(AsetTidakDitemukanException e) {
        return respons(HttpStatus.NOT_FOUND, e.getMessage(), Map.of());
    }

    @ExceptionHandler(AsetSudahAdaException.class)
    public ResponseEntity<KesalahanApi> sudahAda(AsetSudahAdaException e) {
        return respons(HttpStatus.CONFLICT, e.getMessage(), Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<KesalahanApi> tidakValid(MethodArgumentNotValidException e) {
        Map<String, String> kesalahan = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> kesalahan.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return respons(HttpStatus.BAD_REQUEST, "Permintaan tidak valid", kesalahan);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<KesalahanApi> argumenSalah(IllegalArgumentException e) {
        return respons(HttpStatus.BAD_REQUEST, e.getMessage(), Map.of());
    }

    private static ResponseEntity<KesalahanApi> respons(
            HttpStatus status, String pesan, Map<String, String> kesalahan) {
        return ResponseEntity.status(status).body(new KesalahanApi(status.value(), pesan, kesalahan));
    }
}