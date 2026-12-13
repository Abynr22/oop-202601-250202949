# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Yang saya kerjakan
Saya mengisi `AsetController` (empat endpoint: buat, daftar, cari, hapus), `AsetService` (membuat aset lewat `AsetFactory`,
menyimpan, mencari, dan menghapus), dan `GlobalExceptionHandler` supaya aset yang tidak ditemukan menjadi HTTP 404.
Kemudian saya menjalankan `spring-boot:run` di terminal dan saya coba keempat endpoint lewat Swagger UI. Tes `Minggu12AsetApiTest`
(6 tes) lolos.

## Keputusan desain
- Controller hanya menerima HTTP dan memanggil service, no logika bisnis. Service memakai `AsetFactory` dan repository,
  sehingga mengganti penyimpanan di minggu 14 tidak mengubah controller.
- Field permintaan dipetakan ke atribut `AsetFactory` menurut jenis, dan nilai null diteruskan supaya ditolak oleh factory
  dengan `IllegalArgumentException`, bukan NullPointerException (A-15).
- Exception dipetakan di satu tempat, `GlobalExceptionHandler`: tidak ditemukan menjadi 404, data tidak valid menjadi 400 (A-16).

## Kendala
- `mvn -pl api spring-boot:run` gagal karena modul `api` mencari JAR `core` di Maven Central. Saya mengatasinya dengan memasang
  `core` ke repositori lokal (`mvn -pl core install -DskipTests`), lalu memasang POM induk (`mvn -N install`), karena `core`
  membutuhkan induknya juga.
- Saya sempat mengisi angka `200` di kolom `kode` pada Swagger dan mendapat 404. Ternyata 200 adalah kode status HTTP,
  bukan kode aset. Saya mengulang dengan membuat aset dulu lewat POST, lalu mencarinya dengan kode yang benar.


## Penggunaan AI
- Alat yang dipakai: Claude AI , GPT
- Bagian yang dibantu AI: kerangka `AsetController`, `AsetService`, dan `GlobalExceptionHandler`, serta pemecahan masalah Maven
- Prompt utama: 
1. ini disuruh apa pada minggu 12
2. apakah jika ingin test maven nya harus nyalain docker?
3. jadi gunanya Swegger UI itu untuk apa?
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Tidak ada saran ai yang saya tolak
- Satu hal yang saya pahami lebih baik sekarang: Saya jadi paham bahwa controller, service, dan repository itu dipisah supaya masing-masing hanya punya satu tugas. Waktu saya POST aset R-1, controller hanya meneruskan, service yang membuat objeknya lewat AsetFactory, dan repository yang menyimpan. Saya juga paham bedanya 201 dan 200: 201 berarti sesuatu baru dibuat, sedangkan 200 berarti berhasil mengambil data.