package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.JenisAset;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Badan permintaan untuk membuat aset. Atribut yang dipakai bergantung pada jenis:
 * RUANG: kapasitas; LAPTOP: spesifikasi, nomorInventaris; ALAT_LAB: laboratorium, tingkatRisiko.
 *
 * <p>Minggu 13: hanya field yang SELALU wajib diberi anotasi (jenis, kode, nama). Atribut yang bergantung
 * pada jenis sengaja tidak diberi anotasi, karena anotasi bersifat statis dan tidak tahu jenis mana yang
 * dipilih. Aturan atribut per jenis (wajib, angka positif, risiko valid) dijaga satu tempat saja, yaitu
 * AsetFactory dan konstruktor model, yang melempar IllegalArgumentException dan dipetakan menjadi 400.
 */
public record AsetRequest(
        @NotNull(message = "jenis wajib diisi") JenisAset jenis,
        @NotBlank(message = "kode wajib diisi") String kode,
        @NotBlank(message = "nama wajib diisi") String nama,
        Integer kapasitas,
        String spesifikasi,
        String nomorInventaris,
        String laboratorium,
        String tingkatRisiko) {
}