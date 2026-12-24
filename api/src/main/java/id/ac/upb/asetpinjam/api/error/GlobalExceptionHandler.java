package id.ac.upb.asetpinjam.api.error;

import id.ac.upb.asetpinjam.api.aset.AsetSudahAdaException;
import id.ac.upb.asetpinjam.api.aset.AsetTidakDitemukanException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Minggu 12-13: satu tempat memetakan exception ke respons HTTP berbentuk KesalahanApi
 * ({"status":..., "pesan":"...", "kesalahan":{"field":"pesan"}}).
 *
 * <p>404: AsetTidakDitemukanException. 409: AsetSudahAdaException. 400: validasi @Valid gagal
 * (kesalahan berisi pesan per field), aturan domain dilanggar (IllegalArgumentException), dan isi JSON
 * yang tidak dapat dibaca (misalnya nilai jenis yang tidak dikenal).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AsetTidakDitemukanException.class)
    public ResponseEntity<KesalahanApi> tidakDitemukan(AsetTidakDitemukanException e) {
        return respons(HttpStatus.NOT_FOUND, 404, e.getMessage(), Map.of());
    }

    @ExceptionHandler(AsetSudahAdaException.class)
    public ResponseEntity<KesalahanApi> sudahAda(AsetSudahAdaException e) {
        return respons(HttpStatus.CONFLICT, 409, e.getMessage(), Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<KesalahanApi> validasiGagal(MethodArgumentNotValidException e) {
        Map<String, String> perField = new LinkedHashMap<>();
        for (FieldError f : e.getBindingResult().getFieldErrors()) {
            perField.putIfAbsent(f.getField(), f.getDefaultMessage());
        }
        return respons(HttpStatus.BAD_REQUEST, 400, "Validasi gagal", perField);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<KesalahanApi> aturanDomainDilanggar(IllegalArgumentException e) {
        return respons(HttpStatus.BAD_REQUEST, 400, e.getMessage(), Map.of());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<KesalahanApi> isiTidakDapatDibaca(HttpMessageNotReadableException e) {
        return respons(HttpStatus.BAD_REQUEST, 400, "Isi permintaan tidak dapat dibaca atau berisi nilai yang tidak dikenal", Map.of());
    }

    private static ResponseEntity<KesalahanApi> respons(HttpStatus status, int kode, String pesan,
                                                         Map<String, String> kesalahan) {
        return ResponseEntity.status(status).body(new KesalahanApi(kode, pesan, kesalahan));
    }
}