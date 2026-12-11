# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan
Saya mengisi `AsetFactory.buat` agar bisa membuat `Ruang`, `Laptop`, dan `AlatLab` dari jenisnya, dan mengisi
`LayananDenda` agar menerima aturan denda lewat konstruktor lalu mendelegasikan perhitungan ke aturan itu. Saya juga
menulis tes sendiri di folder `mahasiswa/` (`BatasBentrokTest`, `JadwalDasarTest`, dan `KeputusanMinggu9Test`) untuk
keputusan batas waktu bentrok, perilaku dasar jadwal, dan keputusan minggu 9. Terakhir saya menulis laporan singkat
tentang manfaat testing.

## Keputusan desain
- Pola Factory: semua pembuatan aset dilewatkan ke satu method, `AsetFactory.buat(jenis, kode, nama, atribut...)`.
  Pemanggil cukup menyebut jenisnya dan tidak perlu tahu konstruktor tiap subclass. Validasi kode dan nama tetap di
  konstruktor `Aset` dan subclass supaya aturannya tidak ditulis dua kali.
- Kegagalan parsing (angka kapasitas yang bukan angka, nama tingkat risiko yang tidak dikenal) dibungkus menjadi
  `IllegalArgumentException` dengan pesan yang menyebut nilai yang salah, sehingga pemanggil tidak bergantung pada
  `NumberFormatException`. Nama tingkat risiko dibaca persis (setelah `trim`), jadi huruf kecil ditolak.
- Pola Strategy: `LayananDenda` tidak membuat `DendaFlat` atau `DendaProgresif` sendiri. Aturannya disuntikkan lewat
  konstruktor dan null ditolak. Dengan begitu aturan bisa diganti tanpa mengubah `LayananDenda`, dan saat tes saya
  bisa memberi aturan palsu berupa lambda (misalnya selalu 42).
- Tes saya sengaja mencakup keputusan di `docs/asumsi.md`: batas waktu bentrok (A-01), status yang menempati jadwal
  (A-12), dan kuota laptop (A-13).
- Tes yang menurut saya paling penting: tes batas waktu bentrok (`selesaiSamaDenganMulai` dan
  `beririsSatuMenitTetapBentrok`), karena kesalahan satu tanda `<` atau `<=` mengubah hasil bentrok tanpa terlihat;
  dan tes bahwa `ajukan` yang gagal tidak mengubah jadwal, karena di situ keadaan data paling mudah rusak.

## Kendala
- Tes `minimalDelapanTesBuatanSendiri` sempat merah. Ternyata tes itu menghitung baris `@Test` di folder
  `mahasiswa/`, sedangkan file `JadwalDasarTest` belum ada di folder itu, sehingga jumlahnya hanya 4 padahal syaratnya
  minimal 9 (8 tes buatan sendiri ditambah satu contoh bawaan). Saya mengatasinya dengan membuat file itu di folder
  yang benar dan memeriksa jumlahnya dengan `grep`.
- Awalnya tombol jalankan tes di editor gagal dengan pesan "launch configuration does not exist". Saya menjalankan
  tes lewat terminal (`bash scripts/uji.sh 10`), dan itu yang dipakai CI.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: kerangka `AsetFactory.buat`, `LayananDenda`, dan draf tes `JadwalDasarTest` dan
  `KeputusanMinggu9Test`
- Prompt utama: 
1. Apa yang saya kerjakan pada minggu 10 ini?
2. Design pattern itu apa dan hubungan dengan minggu lalu apa?
3. Kenapa test terakhir eror?
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Tidak ada
- Satu hal yang saya pahami lebih baik sekarang:
 Saya jadi paham kenapa LayananDenda menerima aturan lewat konstruktor: kalau dibuat di dalam kelas, kelasnya terkunci pada satu aturan dan saya tidak bisa mengujinya dengan aturan palsu. Saya juga paham gunanya AsetFactory: urutan atribut dan pengubahan teks ke angka cukup ditulis satu kali, jadi kode lain tinggal menyebut jenis asetnya.