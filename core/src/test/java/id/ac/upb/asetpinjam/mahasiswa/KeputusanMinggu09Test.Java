package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Test;

/** Tes keputusan minggu 9 (lihat A-12 dan A-13 di docs/asumsi.md). */
class KeputusanMinggu9Test {

    @Test
    void ajukanBentrokTidakMengubahJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        jadwal.ajukan(pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11));
        Peminjaman bentrok = pinjam("2", TestSupport.peminjam("P2"), TestSupport.ruang("R-1"), 10, 12);

        assertThatThrownBy(() -> jadwal.ajukan(bentrok)).isInstanceOf(PeminjamanBentrokException.class);

        assertThat(jadwal.semuaUrutMulai()).hasSize(1);
    }

    @Test
    void diajukanTidakDihitungKuotaLaptop() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam budi = TestSupport.peminjam("P-BUDI");
        for (int i = 1; i <= kuota; i++) {
            // status bawaan DIAJUKAN, belum DISETUJUI atau DIPINJAM
            jadwal.tambah(pinjam("k" + i, budi, TestSupport.laptop("L-" + i), 8, 9));
        }
        Peminjaman lagi = pinjam("lagi", budi, TestSupport.laptop("L-LAGI"), 8, 9);

        assertThatCode(() -> jadwal.ajukan(lagi)).doesNotThrowAnyException();
    }

    @Test
    void peminjamanDitolakTidakMenghalangiPengajuanBaru() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjaman lama = pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11);
        lama.ubahStatus(StatusPeminjaman.DITOLAK);
        jadwal.tambah(lama);
        Peminjaman baru = pinjam("2", TestSupport.peminjam("P2"), TestSupport.ruang("R-1"), 9, 11);

        assertThatCode(() -> jadwal.ajukan(baru)).doesNotThrowAnyException();
    }
}
