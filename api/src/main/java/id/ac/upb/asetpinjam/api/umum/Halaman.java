package id.ac.upb.asetpinjam.api.umum;

import java.util.List;

/**
 * Minggu 13 (generics): pembungkus satu halaman hasil untuk SEMBARANG tipe data.
 * Satu kelas ini dipakai ulang untuk aset sekarang, dan untuk peminjaman atau jenis lain nanti,
 * tanpa menulis ulang logika pembagian halaman dan tanpa cast.
 *
 * @param <T> tipe isi satu halaman
 */
public record Halaman<T>(List<T> isi, int nomor, int ukuran, long total) {

    /** Ambil halaman ke-{@code nomor} (mulai 0) berukuran {@code ukuran} dari daftar lengkap. */
    public static <T> Halaman<T> dari(List<T> semua, int nomor, int ukuran) {
        if (nomor < 0) {
            throw new IllegalArgumentException("Nomor halaman tidak boleh negatif");
        }
        if (ukuran <= 0) {
            throw new IllegalArgumentException("Ukuran halaman harus lebih dari 0");
        }
        long awal = (long) nomor * ukuran;
        List<T> potongan = semua.stream().skip(awal).limit(ukuran).toList();
        return new Halaman<>(potongan, nomor, ukuran, semua.size());
    }
}