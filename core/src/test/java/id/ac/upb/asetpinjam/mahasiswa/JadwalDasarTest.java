package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThat;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjaman;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tes milik saya untuk perilaku dasar jadwal (minggu 7). */
class JadwalDasarTest {

    private JadwalPeminjaman jadwal;

    @BeforeEach
    void siapkan() {
        jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
    }

    @Test
    void jadwalKosongTidakBentrok() {
        Peminjaman baru = pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    @Test
    void asetBerbedaWaktuSamaTidakBentrok() {
        jadwal.tambah(pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11));
        Peminjaman baru = pinjam("2", TestSupport.peminjam("P2"), TestSupport.ruang("R-2"), 9, 11);
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    @Test
    void hapusMembebaskanJadwal() {
        jadwal.tambah(pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11));
        Peminjaman baru = pinjam("2", TestSupport.peminjam("P2"), TestSupport.ruang("R-1"), 9, 11);
        assertThat(jadwal.bentrok(baru)).isTrue();
        jadwal.hapus("1");
        assertThat(jadwal.bentrok(baru)).isFalse();
    }

    @Test
    void hapusIdTidakAdaMengembalikanFalse() {
        jadwal.tambah(pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11));
        assertThat(jadwal.hapus("tidak-ada")).isFalse();
        assertThat(jadwal.semuaUrutMulai()).hasSize(1);
    }

    @Test
    void perAsetMemisahkanAsetBerbeda() {
        jadwal.tambah(pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11));
        jadwal.tambah(pinjam("2", TestSupport.peminjam("P2"), TestSupport.ruang("R-1"), 13, 14));
        jadwal.tambah(pinjam("3", TestSupport.peminjam("P3"), TestSupport.ruang("R-2"), 9, 11));
        assertThat(jadwal.perAset()).containsOnlyKeys("R-1", "R-2");
        assertThat(jadwal.perAset().get("R-1")).hasSize(2);
        assertThat(jadwal.perAset().get("R-2")).hasSize(1);
    }

    @Test
    void semuaUrutMulaiTerurutDanTidakMengubahUrutanAsli() {
        jadwal.tambah(pinjam("sore", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 13, 14));
        jadwal.tambah(pinjam("pagi", TestSupport.peminjam("P2"), TestSupport.ruang("R-1"), 8, 9));
        assertThat(jadwal.semuaUrutMulai().get(0).getId()).isEqualTo("pagi");
        assertThat(jadwal.perAset().get("R-1").get(0).getId()).isEqualTo("sore");
    }
}