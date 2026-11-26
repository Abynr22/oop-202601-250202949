# Catatan Minggu 07: Koleksi

## Yang saya kerjakan
Saya mengisi empat method di `JadwalPeminjaman`: `bentrok` (memeriksa tumpang tindih pada aset yang sama),
`semuaUrutMulai` (mengurutkan menurut waktu mulai dengan `Comparator`), `perAset` (mengelompokkan peminjaman
menurut kode aset), dan `hapus` (menghapus berdasarkan id).  Saya juga menulis tes batas waktu sendiri di
`mahasiswa/BatasBentrokTest.java` sesuai keputusan saya.

## Keputusan desain
- Batas waktu: rentang dianggap setengah terbuka, jadi 09:00-11:00 dan 11:00-13:00 pada aset yang sama tidak
  bentrok. Rumusnya `mulaiBaru < selesaiLama && mulaiLama < selesaiBaru`. Alasannya ada di A-04 `docs/asumsi.md`.
- Struktur data internal tetap satu `List<Peminjaman>`. Jumlah data di memori kecil, urutan penambahan berguna,
  dan semua operasi minggu 7 cukup dengan satu kali penelusuran. `Map` hanya dibuat sementara di dalam `perAset`.
  Kalau data membesar, bentrok bisa dipercepat dengan `Map<String, List<Peminjaman>>` per aset.
- `semuaUrutMulai` mengurutkan **salinan** daftar, bukan daftar aslinya, supaya urutan penambahan tetap utuh
  dan pemanggil tidak bisa mengubah isi jadwal lewat hasil method.
- `perAset` memakai `HashMap` dengan kunci kode aset. Urutan kunci tidak dijamin, dan itu cukup karena tes dan
  pemakainya hanya mencari berdasarkan kunci.
- `bentrok` belum menyaring berdasarkan status peminjaman. Penyaringan status (DITOLAK, DIBATALKAN, DIKEMBALIKAN
  tidak menempati jadwal) saya tunda ke minggu 9 bersama `ajukan`.

## Kendala
Memilih struktur data. Saya sempat bingung apakah perlu menambah Map atau Set sebagai field. Setelah menghitung operasinya (cukup satu kali penelusuran) dan mempertimbangkan jumlah data yang kecil, saya memutuskan cukup satu List dan hanya membuat Map sementara di dalam perAset(). Alasannya saya catat di A-04.

## Penggunaan AI
- Alat yang dipakai: Claude, co pilot
- Bagian yang dibantu AI: kerangka `bentrok`, `semuaUrutMulai`, `perAset`, `hapus`, dan code.
- Prompt utama: 
1. Pada minggu 07 apa yang harus saya kerjakan?
2. apa itu koleksi?
3. Bagaimana cara mengisi mahasiswa/mahasiswa/BatasBentrokTest.java ?

- Yang saya ubah atau tolak dari saran AI, dan alasannya: Tidak ada, semua saran ai saya terima.
- Satu hal yang saya pahami lebih baik sekarang: Menurut saya List, Map, dan Set itu seperti tiga cara menyimpan barang yang berbeda tergantung kebutuhannya.
List saya anggap seperti antrean atau daftar belanja. Urutannya terjaga, dan satu isi boleh muncul dua kali. Di proyek ini saya memakainya untuk daftar di JadwalPeminjaman, karena urutan penambahan peminjaman berguna dan semua operasi minggu ini cukup dengan menelusuri daftar itu satu kali.
Map saya anggap seperti buku telepon: dicari lewat kunci, bukan lewat nomor urut. Di perAset() saya memakainya untuk mengelompokkan peminjaman berdasarkan kode aset. Kalau tanpa Map, saya harus menelusuri seluruh daftar setiap kali ingin tahu peminjaman suatu aset.
Set saya anggap seperti daftar tamu yang tidak boleh dobel. Isinya unik dan urutannya tidak penting. Di proyek ini saya belum membutuhkannya, karena tidak ada kebutuhan membuang duplikat, tapi bisa dipakai misalnya untuk menyimpan kode aset yang sedang dipinjam tanpa perlu khawatir ada kode yang tercatat dua kali.