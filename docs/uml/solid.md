# Prinsip SOLID di Aset-Pinjam

Tiga prinsip yang terlihat pada kode yang saya buat

## 1. O: Open/Closed Principle (OCP)

**Kelas:** `AturanDenda` (interface), `DendaFlat`, `DendaProgresif`, serta `Aset.hitungDenda` yang dioverride `Ruang`, `Laptop`, dan `AlatLab`.

Cara menghitung denda bisa ditambah tanpa mengubah kode yang sudah ada. Kalau besok ada aturan "denda berlipat tiap minggu",
cukup membuat kelas baru yang mengimplementasikan `AturanDenda`. `DendaFlat`, `DendaProgresif`, dan pemakainya tidak disentuh.
Begitu pula jenis aset baru (misalnya `Proyektor`): cukup `extends Aset` dan mengisi `hitungDenda`. Tidak ada `if (jenis == LAPTOP)`
di `Aset`. Kode terbuka untuk perluasan, tertutup untuk perubahan, sehingga risiko merusak fitur lama kecil.

## 2. D: Dependency Inversion Principle (DIP)

**Kelas:** `LayananDenda` bergantung pada `AturanDenda`; `JdbcAsetDAO` dan `JdbcPeminjamanDAO` menerima `Supplier<Connection>`
dan `AsetDAO` lewat konstruktor; kode lain bergantung pada interface `AsetDAO` dan `PeminjamanDAO`.

Modul tingkat tinggi tidak membuat sendiri dependensinya. `LayananDenda` menerima `AturanDenda` lewat konstruktor, bukan
`new DendaFlat()` di dalamnya. `JdbcPeminjamanDAO` menerima `AsetDAO`, bukan memanggil `JdbcAsetDAO` secara langsung. Akibatnya, saat tes
kita bisa menyuntikkan aturan atau DAO palsu tanpa database, sehingga testability naik. Detail penyimpanan (JDBC) juga bisa diganti
tanpa mengubah kode yang memakainya.

## 3. S: Single Responsibility Principle (SRP)

**Kelas:** `Aset`, `KatalogAset`, `JadwalPeminjaman`, `Koneksi`, dan hierarki `exception`.

Tiap kelas punya satu alasan untuk berubah. `Aset` hanya menjaga data dan validasi aset. Pencarian ada di `KatalogAset`,
pemeriksaan jadwal dan kuota ada di `JadwalPeminjaman`, dan pembukaan koneksi database ada di `Koneksi`. Kesalahan domain
dipisah per jenis (`PeminjamanBentrokException`, `KuotaHabisException`, `StatusTidakSahException`), sehingga pemanggil
menangkap persis yang dimaksud. Mengubah cara mencari aset tidak akan menyentuh aturan bentrok.

## Catatan kejujuran terhadap kode

`LayananDenda`, `JadwalPeminjaman.ajukan`, dan kelas DAO JDBC baru diisi pada minggu 9 sampai 11. Penjelasan di atas
mengikuti signature dan kontrak yang sudah ada di kode (konstruktor menerima interface, DAO berupa interface). Pastikan
implementasinya nanti tidak melanggar apa yang tertulis di sini.