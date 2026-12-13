package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Minggu 12: logika aplikasi di antara controller dan repository.
 * Pembuatan objek aset memakai AsetFactory dari modul core (tidak dibuat sendiri per jenis di sini).
 */
@Service
public class AsetService {

    private final AsetRepository repository;

    public AsetService(AsetRepository repository) {
        this.repository = repository;
    }

    /**
     * Buat aset dari permintaan lalu simpan. Data yang tidak valid (jenis kosong, atribut kurang atau salah)
     * menghasilkan IllegalArgumentException dari AsetFactory.
     * Minggu 13: kode yang sudah ada melempar AsetSudahAdaException.
     */
    public AsetResponse buat(AsetRequest permintaan) {
        if (permintaan.jenis() == null) {
            throw new IllegalArgumentException("Jenis aset wajib diisi");
        }
        Aset aset = AsetFactory.buat(permintaan.jenis(), permintaan.kode(), permintaan.nama(), atribut(permintaan));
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
     * Petakan field permintaan ke atribut AsetFactory sesuai jenis. Nilai yang tidak diisi (null) diteruskan
     * apa adanya sebagai null, sehingga AsetFactory yang menolaknya dengan IllegalArgumentException
     * (bukan NullPointerException yang tak terkendali).
     */
    private static String[] atribut(AsetRequest p) {
        return switch (p.jenis()) {
            case RUANG -> new String[] {p.kapasitas() == null ? null : p.kapasitas().toString()};
            case LAPTOP -> new String[] {p.spesifikasi(), p.nomorInventaris()};
            case ALAT_LAB -> new String[] {p.laboratorium(), p.tingkatRisiko()};
        };
    }
}