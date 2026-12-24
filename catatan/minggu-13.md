# Catatan Minggu 13: REST API Lanjutan dan Modern OOP

## Yang saya kerjakan
Saya menambah validasi pada `AsetRequest` (`@NotNull` dan `@NotBlank`) dan `@Valid` di controller, melengkapi `GlobalExceptionHandler`
agar setiap kesalahan memakai bentuk `KesalahanApi` yang seragam (400, 404, 409), dan mencegah kode ganda di `AsetService`. Saya juga mengisi
`LaporanController.asetPerJenis` dengan stream, dan membuat kelas generik `Halaman<T>` beserta endpoint yang memakainya.
Tes `Minggu13LanjutanApiTest` (7 tes) lolos.

## Keputusan desain
- Hanya `jenis`, `kode`, dan `nama` yang diberi anotasi validasi, karena anotasi bersifat statis dan tidak tahu atribut mana yang wajib untuk
  jenis tertentu. Aturan atribut per jenis tetap di `AsetFactory` dan model, dan pelanggarannya menjadi 400 lewat handler (A-17).
- Kode ganda ditolak dengan 409 dan data lama tidak tertimpa. Data yang tidak valid diperiksa lebih dulu daripada duplikat (A-18).
- Semua kesalahan dipetakan di `GlobalExceptionHandler`, termasuk JSON yang tidak terbaca, sehingga pemanggil membaca satu bentuk respons (A-19).
- Laporan per jenis memakai `groupingBy` dan `counting` dengan `TreeMap` agar urutannya stabil (A-20).

## Generics
Saya membuat `Halaman<T>`, record generik yang membungkus satu halaman hasil (`isi`, `nomor`, `ukuran`, `total`) dengan method `dari(daftar, nomor, ukuran)`.
Alasannya: logika memotong daftar menjadi halaman sama untuk tipe data apa pun. Dengan generics saya cukup menulisnya sekali dan memakainya untuk
`AsetResponse` sekarang dan untuk tipe lain nanti, tanpa cast dan tanpa menyalin kode untuk tiap tipe. Kompilator juga memastikan isi halaman
bertipe benar. (Ubah kalimat ini dengan kata-katamu sendiri.)

## Kendala
Saya masih bingung dan sempet bingung saat mencoba swegger ui, ternyata formatnya jason dan harus di tulis manual agar bisa mencarinya di post, saya meminta bantuan AI gimana cara ngetest nya dan saya paham setelah AI memberikan kode dan saya mengetestnya satu persatu.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: kerangka `AsetRequest`, `AsetService`, `GlobalExceptionHandler`, `LaporanController`, `Halaman` serta code.
- Prompt utama: 
1. Sekarang pada minggu 13 apa yang saya kerjakan?
2. Apakah saya perlu membuat folder umum dan file Halaman.java?
3. Cara menjalankan lokal hostnya agar bisa menggunakan swegger ui?

- Yang saya ubah atau tolak dari saran AI, dan alasannya: Tidak ada yang saya tolak, semua benar saya sudah memvalidasi itu
- Satu hal yang saya pahami lebih baik sekarang: Ternyata Minggu ini cara test API nya begitu, ini ilmu baru yang saya tahu dan akan saya pelajari.