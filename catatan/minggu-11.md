# Catatan Minggu 11: Persistensi dengan DAO dan JDBC

## Yang saya kerjakan
Saya mengisi dua kelas DAO: `JdbcAsetDAO` (simpan, cari berdasarkan kode, semua, perbarui, hapus) dan
`JdbcPeminjamanDAO` (simpan, cari berdasarkan id, perbarui status). Data disimpan di PostgreSQL 16 yang saya jalankan
dengan Docker Compose, dan skemanya dimuat otomatis dari `sql/schema.sql` dan `sql/seed.sql`. Semua tes
`Minggu11DaoTest` (10 tes) lolos pada database yang sebenarnya.

## Keputusan desain
- Semua SQL memakai `PreparedStatement` dengan placeholder `?`, tidak ada penggabungan string dengan input. Ini yang
  membuat tes dengan kode `X'; DROP TABLE aset;--` aman, karena input diperlakukan sebagai data, bukan perintah.
- Koneksi, statement, dan hasil dibuka dengan `try-with-resources` agar selalu tertutup, dan setiap `SQLException`
  dibungkus `DataAksesException`. Dengan begitu pemanggil tidak bergantung pada detail JDBC.
- Hierarki `Aset` dipetakan ke satu tabel `aset`: kolom khusus jenis (kapasitas, spesifikasi, nomor inventaris,
  laboratorium, tingkat risiko) bernilai NULL bila tidak dipakai jenis itu, dan kolom `jenis` menentukan kolom mana yang
  dibaca. Saya memilih ini karena skema dari dosen sudah berbentuk satu tabel dan lebih sederhana daripada satu tabel
  per jenis.
- Objek dibuat dari baris database lewat `AsetFactory.buat(...)`, lalu status dan kondisinya dipulihkan dengan setter.
  Pembuatan objek tetap di satu tempat dan validasinya ikut berlaku.
- `perbarui` hanya mengubah nama, status, dan kondisi, karena atribut khusus jenis bersifat `final` (A-06). Bila aset
  tidak ditemukan, `perbarui` melempar `DataAksesException` supaya kegagalannya terlihat, tidak diam-diam.
- `JdbcPeminjamanDAO.cariById` membaca barisnya dulu dan menutup koneksi sebelum memuat aset lewat `AsetDAO`, supaya tidak
  ada dua koneksi terbuka bersamaan. Status dipulihkan dengan `setStatusDariPenyimpanan`, bukan `ubahStatus`, karena itu
  mengembalikan data tersimpan, bukan perpindahan status baru.

## Kendala
- Pertama kali menjalankan Docker, saya menemukan pesan `service "db" is not running`. Ternyata saya belum menjalankan
  `docker compose up -d`. Setelah dijalankan, log menunjukkan tabel dibuat dan data awal masuk, dan `docker compose ps`
  menampilkan `db` berstatus Up.
- Tes terus menampilkan `Skipped: 10`. Penyebabnya, tes memakai `@EnabledIfEnvironmentVariable(named = "DB_URL")`, dan
  variabel yang saya atur dengan `$env:` hanya berlaku di terminal tempat saya mengetiknya. Saya mengatasinya dengan
  mengatur `DB_URL`, `DB_USER`, dan `DB_PASSWORD` di terminal PowerShell yang sama dengan tempat saya menjalankan `mvn`,
  dan hasilnya `Skipped: 0`.
- Tombol run di VS Code tidak menampilkan hasil ("The test run did not record any output") karena Test Runner tidak
  mewarisi variabel dari terminal. Saya menambahkan `java.test.config` dengan `envFile` yang menunjuk `.env`, tetapi
  awalnya file saya bernama `setting.json`, padahal VS Code hanya membaca `settings.json`. Setelah nama diperbaiki,
  konfigurasinya terbaca.
- Saya sempat bingung tentang langkah `.env`: file itu harus saya buat sendiri dari `.env.example`, ditaruh di root proyek,
  dan tidak ikut ke Git karena sudah ada di `.gitignore`.


## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: kerangka `JdbcAsetDAO` dan `JdbcPeminjamanDAO`, serta pemecahan masalah Docker dan variabel
  lingkungan
- Prompt utama:
  1. Cara mengerjakan week 11
  2. Kalo saya buat file .env dan kemudian melakukan git add . apakah password database saya bisa di liat?
  3. Ini kenapa, Tidak bisa saya jalankan 10 skipped
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Tidak ada yang saya tolak, hanya saja memperbaiki beberapa
- Satu hal yang saya pahami lebih baik sekarang: 
1. PreparedStatement aman dari SQL injection karena kerangka query dan nilainya dikirim terpisah, sehingga input selalu dianggap data, bukan perintah SQL.
2. Variabel lingkungan hanya diwariskan dari induk ke proses anak sebagai salinan.
3. Saya jadi tahu fungsi docker itu untuk apa