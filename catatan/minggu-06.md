# Catatan Minggu 06: UML dan SOLID

## Yang saya kerjakan
Saya membuat Class Diagram (`docs/uml/class-diagram.mmd` dan `.png`) dari kode yang ada, Sequence Diagram pengajuan
peminjaman (`docs/uml/sequence-diagram.mmd` dan `.png`) dengan fragmen `alt` untuk skenario bentrok dan sukses,
serta `docs/uml/solid.md` yang menjelaskan tiga prinsip SOLID (OCP, DIP, SRP) beserta kelasnya.

## Keputusan desain
- Alat yang dipakai: Mermaid. Sumbernya disimpan sebagai `.mmd`, lalu diekspor ke `.png` agar tampil di mana saja.
- SOLID yang saya tunjukkan: OCP (`AturanDenda`, `DendaFlat`, `DendaProgresif`), DIP (`LayananDenda`, DAO), dan
  SRP (`Aset`, `KatalogAset`, `JadwalPeminjaman`).
- `JadwalPeminjaman` ke `Peminjaman` dan `KatalogAset` ke `Aset` saya gambar sebagai agregasi, bukan composition,
  karena objek anggota dibuat di luar dan tetap ada walau pemegangnya dibuang.
- Satu sequence diagram memuat kedua skenario lewat `alt` (bentrok dan sukses), ditambah cabang kuota laptop.

## Kendala
nama file `squence*` salah ketik sehingga tes tidak menemukannya lalu diganti menjadi
`sequence*`; nama paket bertitik membuat diagram terlalu kecil sehingga diganti nama paket pendek.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: draf `class-diagram.mmd`, `sequence-diagram.mmd`, dan `solid.md`, hingga validasi catatan
- Prompt utama:
1. Tolong jelaskan apa yang akan saya kerjakan pada minggu ini?
2. bagaimana cara membuat diagram ini?
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Tidak ada
- Satu hal yang saya pahami lebih baik sekarang: 
1. aggregation merupakan hubungan "has-a" di mana satu objek berisi/menggunakan objek lain, tetapi keduanya bisa hidup secara terpisah. contohnya Hubungan antara Departemen dan Dosen. Jika departemen dibubarkan, dosen tersebut tidak ikut lenyap; ia masih eksis dan bisa pindah ke departemen lain.
2. composition hubungan "has-a" yang sangat erat, di mana objek anak merupakan bagian yang tak terpisahkan dari objek induknya. contohnya hubungan antara Rumah dan Kamar. Jika rumah dihancurkan, kamarnya ikut hilang.

## Kuis tanpa AI
1. Apa beda aggregation dan composition? 
Jawaban: Beda pada asosiasinya (hubungannya) , pada aggregation suatu objek bisa berisi / menggunakan objek lain dan keduanya bisa berpisah. sedangkan composition ketika suatu objek dimana jika induknya hilang, anaknya juga ikut hilang.

2. Mengapa OCP memudahkan pengembangan?
Jawaban: Karena dengan OCP memungkinkan kita menambahkan fitur baru tanpa mengubah kode lamanya yang sudah stabil dan teruji, Mencegah risiko adanya bug baru, menghemat waktu pengujian, memudahkan kolaborasi, dan tentunya kode jadi lebih rapi dan modular.

3. Mengapa DIP meningkatkan testability?
Karena DIP memungkinkan kita lepas dari ketergantungan (database dan API) dengan objek tiruan(mock atau stub), memudahkan kita saat membuat simulasi, ini tidak merusak data asli, serta eksekusinya jauh lebih cepat.