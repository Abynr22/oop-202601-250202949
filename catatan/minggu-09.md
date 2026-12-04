# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan
Saya mengubah tiga exception domain (`PeminjamanBentrokException`, `KuotaHabisException`, `StatusTidakSahException`)
supaya konstruktornya menerima data dan pesannya jelas, tanpa "TODO". Saya juga mengisi `Peminjaman.ubahStatus`, yang hanya
menerima perpindahan status yang sah menurut `docs/aturan-bisnis.md`, dan `JadwalPeminjaman.ajukan`, yang memeriksa
bentrok lalu kuota laptop sebelum menambahkan peminjaman ke jadwal. Saya juga menulis tes sendiri di folder
`mahasiswa/` untuk keputusan saya.

## Keputusan desain
- Pesan exception membawa data yang dibutuhkan pemanggil: bentrok menyebut kode aset, kuota habis menyebut id peminjam
  dan angka kuota, status tidak sah menyebut status asal dan tujuan. Alasannya agar pesan error bisa dipakai langsung
  untuk mencari masalah tanpa membuka kode.
- `ubahStatus` melempar exception SEBELUM menetapkan status baru, jadi bila gagal status lama tetap utuh (A-14).
  Dengan begitu objek tidak pernah berada di keadaan setengah berubah.
- `ajukan` memeriksa bentrok dulu, lalu kuota, dan baru menambah ke jadwal di akhir. Bila ada exception, jadwal tidak
  berubah (A-13).
- Kuota hanya dihitung dari peminjaman laptop berstatus DISETUJUI atau DIPINJAM milik peminjam yang sama. DIAJUKAN
  tidak dihitung, sesuai aturan pasti (A-13).
- Peminjaman DITOLAK, DIBATALKAN, dan DIKEMBALIKAN tidak lagi menempati jadwal, sedangkan DIAJUKAN tetap dihitung
  (A-12). Ini melengkapi keputusan minggu 7 yang saat itu belum menyaring status.

## Kendala
- Saya sempat mengira DIAJUKAN tidak perlu dihitung dalam bentrok. Ternyata tes minggu 7 dan 9 memakai status bawaan
  (DIAJUKAN) dan mengharapkan bentrok, jadi saya hanya menyaring tiga status akhir.
- Saya awalnya tidak tahu mengapa tes tidak bisa dijalankan dari editor (pesan "launch configuration does not exist").
  Saya mengatasinya dengan menjalankan tes lewat terminal (`bash scripts/uji.sh 9`) dan membersihkan workspace Java.
- Saya sempat bingung juga saat mengisi di bagian peminjaman.java

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: kerangka `ubahStatus`, `ajukan`, tiga konstruktor exception, dan draf tes keputusan
- Prompt utama: 
1. Pada minggu 09 ini saya harus apa, jika bisa tolong kasih saya sedikit gambaran mengenai apa yang saya kerjakan.
2. Bisa kasih saya pemahaman agar saya bisa mengisi di bagian kendala
3. Apakah yang saya kerjakan pada minggu 09 ini sudah benar?
- Yang saya ubah atau tolak dari saran AI, dan alasannya: 
- Satu hal yang saya pahami lebih baik sekarang: Yang saya pahami ketika di Exception itu langkah yang paling benar kita harus memeriksa status dlu, kemudian diubahnya belakangan, kalo pemeriksaanya gagal , kode bisa berhenti sebelum menyentuh data. Exception yang baik itu atomik. Operasi yang gagal tidak boleh meninggalkan jejak setengah jadi. mungkin ini inti tujuan minggu 9, "memastikan keadaan objek tetap konsisten saat terjadi kegagalan".