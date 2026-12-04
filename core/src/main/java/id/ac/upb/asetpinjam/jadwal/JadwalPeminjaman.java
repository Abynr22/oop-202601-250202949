package id.ac.upb.asetpinjam.jadwal;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Jadwal peminjaman di memori.
 *
 * <p>Minggu 7: bentrok, semuaUrutMulai, perAset, hapus. Minggu 9: ajukan (melempar exception).
 * tambah() DISEDIAKAN dan sengaja TIDAK memeriksa apa pun.
 */
public class JadwalPeminjaman {

    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    /** Menambah apa adanya tanpa pemeriksaan. */
    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    /**
     * TODO minggu 7: true jika {@code baru} bentrok dengan peminjaman yang sudah ada untuk ASET YANG SAMA.
     * Definisi "bentrok" di batas waktu (selesai sama dengan mulai) adalah KEPUTUSAN ANDA (docs/asumsi.md).
     */
   public boolean bentrok(Peminjaman baru) {
    for (Peminjaman p : daftar) {
        if (selesaiAtauGagal(p)) {
            continue; // DITOLAK, DIBATALKAN, DIKEMBALIKAN tidak menempati jadwal (A-08)
        }
        boolean asetSama = p.getAset().getKode().equals(baru.getAset().getKode());
        boolean tumpangTindih = baru.getMulai().isBefore(p.getSelesai())
                && p.getMulai().isBefore(baru.getSelesai());
        if (asetSama && tumpangTindih) {
            return true;
        }
    }
    return false;
}

    /** TODO minggu 7: semua peminjaman, diurutkan menurut waktu mulai (gunakan Comparator). */
    
    public List<Peminjaman> semuaUrutMulai() {
    List<Peminjaman> salinan = new ArrayList<>(daftar);
    salinan.sort(Comparator.comparing(Peminjaman::getMulai));
    return salinan;}


    public Map<String, List<Peminjaman>> perAset() {
    Map<String, List<Peminjaman>> peta = new HashMap<>();
    for (Peminjaman p : daftar) {
        peta.computeIfAbsent(p.getAset().getKode(), k -> new ArrayList<>()).add(p);
    }
    return peta;
}
   

public boolean hapus(String id) {
    return daftar.removeIf(p -> p.getId().equals(id));
}
    /** Peminjaman yang sudah berakhir atau gagal tidak lagi menempati jadwal. */
    private static boolean selesaiAtauGagal(Peminjaman p) {
        StatusPeminjaman s = p.getStatus();
        return s == StatusPeminjaman.DITOLAK
                || s == StatusPeminjaman.DIBATALKAN
                || s == StatusPeminjaman.DIKEMBALIKAN;
    }

    /**
     * Minggu 9: periksa lalu tambahkan.
     * Bentrok: PeminjamanBentrokException. Peminjam sudah memegang {@link #kuotaLaptop()} laptop yang
     * aktif (status DISETUJUI atau DIPINJAM) dan mengajukan laptop lagi: KuotaHabisException.
     * Semua pemeriksaan dilakukan sebelum menambah, jadi jika gagal jadwal tidak berubah.
     */
    public void ajukan(Peminjaman baru) {
        if (bentrok(baru)) {
            throw new PeminjamanBentrokException(baru.getAset().getKode());
        }
        if (baru.getAset().getJenis() == JenisAset.LAPTOP) {
            long aktif = daftar.stream()
                    .filter(p -> p.getPeminjam().id().equals(baru.getPeminjam().id()))
                    .filter(p -> p.getAset().getJenis() == JenisAset.LAPTOP)
                    .filter(p -> p.getStatus() == StatusPeminjaman.DISETUJUI
                            || p.getStatus() == StatusPeminjaman.DIPINJAM)
                    .count();
            if (aktif >= kuotaLaptop) {
                throw new KuotaHabisException(baru.getPeminjam().id(), kuotaLaptop);
            }
        }
        daftar.add(baru);
    }
}