# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Aturan ambigu lain dijawab setelah fiturnya dikerjakan di minggu berikutnya (bersama tes di folder mahasiswa/).

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: Tidak bentrok. Rentang waktu dianggap setengah terbuka: waktu mulai termasuk, waktu selesai tidak termasuk.
- Alasan: Aset dikembalikan tepat pukul 11:00, jadi peminjam berikutnya wajar langsung memakainya pada 11:00. Aturan pasti nomor 4 hanya menyebut rentang yang "jelas tumpang tindih", dan dua rentang yang hanya bersentuhan di satu titik waktu tidak tumpang tindih.
- Dampak ke kode: Pemeriksaan bentrok di `JadwalPeminjaman.bentrok` memakai pembanding `<` (bukan `<=`): `mulaiBaru < selesaiLama && mulaiLama < selesaiBaru`. Aset yang berbeda tidak pernah dibandingkan.
- Tes yang membuktikan: `BatasBentrokTest.selesaiSamaDenganMulai`, `BatasBentrokTest.mulaiSamaDenganSelesaiLama`, `BatasBentrokTest.beririsSatuMenitTetapBentrok`

## Asumsi lain

## A-02: kode tetap, tanpa setter (minggu 2)
- Pertanyaan: Bolehkah kode aset diubah setelah objek dibuat?
- Keputusan: Tidak.
- Alasan: Kode adalah identitas aset. Kalau identitas berubah, referensi dari peminjaman dan katalog bisa menunjuk ke aset yang salah.
- Dampak ke kode: Aset.kode (`private final`), tidak ada `setKode`.
- Tes yang membuktikan: Minggu02AsetTest.semuaFieldPrivatDanKodeTidakBisaDiubah

## A-03: rumus denda progresif (minggu 5)
- Pertanyaan: Bagaimana denda bertambah bila makin lama terlambat?
- Keputusan: Sampai hari ke-7 sama dengan flat. Setelah itu denda = flat + 10% x flat x (hari - 7). 0 hari = 0.
- Alasan: Ada toleransi seminggu, lalu denda naik bertahap dan mudah diprediksi. Rumus memenuhi syarat tes: tidak pernah di bawah flat, tidak turun saat hari bertambah, dan pada hari ke-30 lebih mahal dari flat (flat > 0 karena tarif varian 6.000).
- Dampak ke kode: DendaProgresif.hitung (BATAS_HARI = 7, PERSEN_TAMBAHAN = 10).
- Tes yang membuktikan: Minggu05AbstraksiTest.dendaProgresifMemenuhiSyaratMinimal

## A-04: struktur data internal jadwal (minggu 7)
- Pertanyaan: Apakah jadwal cukup memakai satu `List`, atau perlu ditambah `Map` atau `Set`?
- Keputusan: Cukup satu `List<Peminjaman>` (`daftar`). `Map` hanya dibuat sementara di dalam `perAset()`.
- Alasan: Jumlah peminjaman di memori kecil, urutan penambahan berguna, dan semua operasi minggu 7 (bentrok, urut, kelompok, hapus) cukup dengan satu kali penelusuran. `Set` tidak dipakai karena tidak ada kebutuhan membuang duplikat. Bila data membesar, bentrok bisa dipercepat dengan `Map<String, List<Peminjaman>>` per aset.
- Dampak ke kode: Field `JadwalPeminjaman.daftar` tetap `List`.
- Tes yang membuktikan: Minggu07JadwalTest.tumpangTindihSebagianBentrok, terpisahJauhTidakBentrok, jadwalKosongTidakBentrok

## A-05: kode dan nama tidak dinormalisasi (minggu 2)
- Pertanyaan: Apakah kode dan nama dirapikan (trim, huruf besar) saat disimpan?
- Keputusan: Tidak. Nilainya disimpan persis seperti yang dimasukkan. Yang ditolak hanya null atau kosong/spasi saja (IllegalArgumentException), dan nilai awalnya status TERSEDIA serta kondisi BAIK.
- Alasan: Aturan pasti tidak meminta normalisasi, dan mengubah data diam-diam bisa mengejutkan pemanggil. Konsekuensinya "L-01" dan "l-01" dianggap kode berbeda; duplikat ditangani di katalog atau penyimpanan, bukan di `Aset`.
- Dampak ke kode: Konstruktor Aset, setNama, setStatus, setKondisi (semua melempar IllegalArgumentException untuk input tidak valid).
- Tes yang membuktikan: Minggu02AsetTest.menyimpanKodeDanNamaDenganNilaiAwal, kodeKosongDitolak, namaKosongDitolak, setNamaMemvalidasi, setStatusDanKondisiMemvalidasi

## A-06: field dan validasi subclass (minggu 3)
- Pertanyaan: Atribut mana di induk dan mana di subclass, dan di mana validasi atribut khusus ditulis?
- Keputusan: `kode`, `nama`, `status`, dan `kondisi` ada di `Aset`. `kapasitas` di `Ruang`; `spesifikasi` dan `nomorInventaris` di `Laptop`; `laboratorium` dan `tingkatRisiko` di `AlatLab`. Konstruktor subclass memanggil `super(kode, nama)` lebih dulu, lalu memvalidasi field miliknya (kapasitas > 0; teks tidak boleh kosong; tingkat risiko tidak boleh null). Semua field subclass `final` tanpa setter.
- Alasan: Field yang hanya relevan untuk satu jenis tidak boleh naik ke induk. Validasi induk otomatis berlaku di subclass tanpa ditulis ulang. Aturan bisnis tidak menyebut atribut ini bisa berubah.
- Dampak ke kode: Konstruktor Ruang, Laptop, AlatLab.
- Tes yang membuktikan: Minggu03HierarkiTest.ruangAdalahAsetDenganKapasitas, kapasitasHarusPositif, laptopMenolakDataKosong, alatLabMenolakDataKosong, validasiWarisanTetapBerlaku

## A-07: multiplier denda di tiap subclass dan perilaku hari tidak valid (minggu 4)
- Pertanyaan: Di mana multiplier jenis diterapkan, dan bagaimana hari 0 atau negatif ditangani?
- Keputusan: Tiap subclass meng-override `hitungDenda` dan mengalikan hasil `dendaDasar` dengan multipliernya sendiri: Ruang 1x, Laptop 2x, AlatLab 4x. Hari 0 menghasilkan 0 dan hari negatif melempar IllegalArgumentException. Hasilnya bertipe `long`.
- Alasan: Memanfaatkan polimorfisme, jadi menambah jenis aset baru tidak mengubah `Aset` dan tidak perlu `if (jenis == ...)`. `long` mencegah overflow saat hari besar dikali tarif dan multiplier. Hari negatif tidak bermakna sebagai keterlambatan.
- Dampak ke kode: Ruang/Laptop/AlatLab.hitungDenda; tarif dasar dari `Varian.aktif().dendaPerHari` (6.000 untuk NIM berakhiran 9).
- Tes yang membuktikan: Minggu04PolimorfismeTest.dendaRuang, dendaLaptopDuaKaliLipat, dendaAlatLabEmpatKaliLipat, nolHariBerartiNolDenda, hariNegatifDitolak

## A-08: pencarian katalog (minggu 4)
- Pertanyaan: Bagaimana `cari(kata)` mencocokkan nama, dan apa yang dikembalikan bila tidak ada hasil?
- Keputusan: Pencocokan memakai "memuat kata" (substring) tanpa membedakan huruf besar atau kecil. Tidak ada hasil berarti daftar kosong, bukan null. `cari(kata, jenis)` sama, ditambah syarat jenis aset. Kata null belum ditangani (menghasilkan NullPointerException), dan kata kosong "" cocok dengan semua aset.
- Alasan: Sesuai aturan pasti minggu 4. Daftar kosong lebih aman daripada null karena pemanggil tidak perlu memeriksa null. Penanganan kata null tidak diminta, jadi dicatat sebagai batasan yang diketahui.
- Dampak ke kode: KatalogAset.cari(String), KatalogAset.cari(String, JenisAset).
- Tes yang membuktikan: Minggu04PolimorfismeTest.overloadingCariDenganKataSaja, overloadingCariDenganKataDanJenis, cariTanpaHasilMengembalikanDaftarKosong

## A-09: denda dasar dipindah ke helper dan pilihan abstract class atau interface (minggu 5)
- Pertanyaan: Setelah `hitungDenda` menjadi abstrak, di mana hari x tarif dihitung, dan mana yang abstract class serta interface?
- Keputusan: `Aset` menjadi abstract class dengan `hitungDenda` abstrak. Hari x tarif dipindah ke `protected long dendaDasar(int)` di `Aset`, dan dipanggil subclass. `DapatDipinjam` dan `AturanDenda` tetap interface.
- Alasan: Method abstrak tidak bisa dipanggil lewat `super`, jadi helper menjaga validasi hari negatif dan pembacaan tarif cukup ditulis sekali. `Aset` berbagi data dan kode (hubungan "adalah"), sedangkan `DapatDipinjam` dan `AturanDenda` hanya kontrak yang `DendaFlat` dan `DendaProgresif` bisa saling tukar.
- Dampak ke kode: Aset (abstract, dendaDasar), Ruang/Laptop/AlatLab, DendaFlat, DendaProgresif.
- Tes yang membuktikan: Minggu05AbstraksiTest.asetMenjadiClassAbstrak, asetMengimplementasikanDapatDipinjam, dendaFlatSamaDenganHitungDendaAset

## A-10: kondisi RUSAK_RINGAN masih boleh dipinjam (minggu 5)
- Pertanyaan: Bagaimana status dan kondisi menentukan `bisaDipinjam()`?
- Keputusan: True hanya jika status TERSEDIA dan kondisi bukan RUSAK_BERAT. RUSAK_RINGAN tetap boleh dipinjam.
- Alasan: Ini aturan pasti nomor 2. Kerusakan ringan dianggap tidak menghalangi pemakaian, dan perbaikannya diputuskan petugas saat pengembalian.
- Dampak ke kode: Aset.bisaDipinjam.
- Tes yang membuktikan: Minggu05AbstraksiTest.bisaDipinjamHanyaJikaTersediaDanTidakRusakBerat

## A-11: hasil urutan, pengelompokan, dan penghapusan jadwal (minggu 7)
- Pertanyaan: Apa yang dikembalikan `semuaUrutMulai`, `perAset`, dan `hapus`?
- Keputusan: `semuaUrutMulai` mengembalikan salinan terurut menaik menurut waktu mulai, jadi urutan penambahan di `daftar` tidak berubah. `perAset` membuat `HashMap` baru dengan kunci kode aset pada setiap pemanggilan (urutan kunci tidak dijamin). `hapus(id)` mengembalikan true bila ada yang terhapus dan false bila id tidak ditemukan; id peminjaman diasumsikan unik.
- Alasan: Mengurutkan daftar asli akan mengubah urutan penambahan dan membuat pemanggil bisa merusak isi jadwal lewat hasil method. Kode aset adalah identitas aset (A-02), sedangkan nama bisa berubah.
- Dampak ke kode: JadwalPeminjaman.semuaUrutMulai, perAset, hapus (memakai `removeIf`).
- Tes yang membuktikan: Minggu07JadwalTest.semuaUrutMulaiTerurutMenaik, perAsetMengelompokkanMenurutKodeAset, hapusMenghapusBerdasarkanId; JadwalDasarTest.semuaUrutMulaiTerurutDanTidakMengubahUrutanAsli, hapusIdTidakAdaMengembalikanFalse

## A-12: status yang menempati jadwal (minggu 9)
- Pertanyaan: Apakah peminjaman berstatus DITOLAK, DIBATALKAN, atau DIKEMBALIKAN masih menempati jadwal dan memicu bentrok?
- Keputusan: Tidak. Ketiganya dilewati dalam pemeriksaan bentrok. DIAJUKAN, DISETUJUI, DIPINJAM, dan TERLAMBAT tetap menempati jadwal.
- Alasan: Peminjaman yang ditolak, dibatalkan, atau sudah dikembalikan tidak lagi memakai aset, jadi slot waktunya layak dipakai orang lain. DIAJUKAN tetap dihitung karena tes minggu 7 dan 9 memakai status bawaan itu dan mengharapkan bentrok, dan karena aset perlu dilindungi sejak pengajuan.
- Dampak ke kode: JadwalPeminjaman.bentrok melewati peminjaman bila `selesaiAtauGagal(p)` bernilai true.
- Tes yang membuktikan: KeputusanMinggu9Test.peminjamanDitolakTidakMenghalangiPengajuanBaru; Minggu07JadwalTest.tumpangTindihSebagianBentrok

## A-13: kuota laptop dan kegagalan `ajukan` (minggu 9)
- Pertanyaan: Apakah DIAJUKAN dihitung dalam kuota laptop, dan bagaimana keadaan jadwal bila `ajukan` gagal?
- Keputusan: Kuota hanya dihitung dari peminjaman laptop berstatus DISETUJUI atau DIPINJAM milik peminjam yang sama, jadi DIAJUKAN tidak dihitung. `ajukan` memeriksa bentrok dulu, baru kuota, dan menambah ke jadwal hanya bila semua pemeriksaan lolos. Peminjam dibandingkan lewat id.
- Alasan: Sesuai aturan pasti minggu 9. Memeriksa sebelum menambah menjaga jadwal tetap konsisten bila terjadi exception, dan pesan exception menyebut kode aset (bentrok) atau id peminjam beserta angka kuota (kuota habis).
- Dampak ke kode: JadwalPeminjaman.ajukan, `PeminjamanBentrokException(String kodeAset)`, `KuotaHabisException(String idPeminjam, int kuota)`.
- Tes yang membuktikan: Minggu09ExceptionTest.ajukanBentrokMelemparExceptionDanTidakMenambahkan, kuotaLaptopHabisMelemparKuotaHabisException; KeputusanMinggu9Test.diajukanTidakDihitungKuotaLaptop

## A-14: perpindahan status tidak sah tidak mengubah objek (minggu 9)
- Pertanyaan: Bagaimana `Peminjaman.ubahStatus` memperlakukan perpindahan di luar tabel yang sah?
- Keputusan: Perpindahan hanya mengikuti tabel di `aturan-bisnis.md` (DIAJUKAN -> DISETUJUI/DITOLAK, DISETUJUI -> DIPINJAM/DIBATALKAN, DIPINJAM -> DIKEMBALIKAN/TERLAMBAT, TERLAMBAT -> DIKEMBALIKAN). Selain itu `StatusTidakSahException` dilempar dengan pesan yang menyebut status asal dan tujuan, dan dilempar sebelum status diubah.
- Alasan: Melempar sebelum menetapkan nilai menjamin status tidak berubah saat gagal, sehingga objek tetap konsisten. Status akhir (DITOLAK, DIBATALKAN, DIKEMBALIKAN) tidak boleh berpindah lagi.
- Dampak ke kode: Peminjaman.ubahStatus, `StatusTidakSahException(StatusPeminjaman asal, StatusPeminjaman tujuan)`.
- Tes yang membuktikan: Minggu09ExceptionTest.perpindahanSahDiterima, perpindahanTidakSahMelemparStatusTidakSahException, statusTidakBerubahKetikaPerpindahanDitolak, pesanStatusTidakSahMenyebutAsalDanTujuan

## A-15: pemetaan AsetRequest ke atribut AsetFactory (minggu 12)
- Pertanyaan: Bagaimana field permintaan (kapasitas, spesifikasi, dan seterusnya) dipetakan ke atribut `AsetFactory`, dan bagaimana nilai yang tidak diisi (null) diperlakukan?
- Keputusan: `AsetService` memilih atribut sesuai jenis: RUANG memakai `kapasitas` (diubah ke teks), LAPTOP memakai `spesifikasi` dan `nomorInventaris`, ALAT_LAB memakai `laboratorium` dan `tingkatRisiko`. Field yang tidak diisi diteruskan sebagai null, sehingga `AsetFactory` yang menolaknya dengan `IllegalArgumentException`. Jenis null ditolak lebih dulu di service.
- Alasan: Aturan jumlah dan validitas atribut sudah ada di `AsetFactory`, jadi service tidak mengulanginya. Meneruskan null mencegah `NullPointerException` yang tak terkendali, dan pesannya tetap jelas.
- Dampak ke kode: `AsetService.buat` dan `AsetService.atribut`.
- Tes yang membuktikan: `Minggu12AsetApiTest.membuatAsetMengembalikan201DanIsiAset`

## A-16: pemetaan exception ke respons HTTP (minggu 12)
- Pertanyaan: Kode HTTP apa untuk aset yang tidak ditemukan dan untuk data yang tidak valid?
- Keputusan: `AsetTidakDitemukanException` menjadi 404 dan `IllegalArgumentException` menjadi 400, keduanya dalam bentuk `KesalahanApi` (`status`, `pesan`, `kesalahan` kosong). Duplikat kode (409) dan validasi `@Valid` ditunda ke minggu 13.
- Alasan: Controller tidak boleh berisi logika bisnis dan tidak menangkap exception sendiri, jadi pemetaan dipusatkan di `GlobalExceptionHandler`. Hasilnya bentuk error seragam di semua endpoint.
- Dampak ke kode: `GlobalExceptionHandler.tidakDitemukan` dan `permintaanTidakValid`.
- Tes yang membuktikan: `Minggu12AsetApiTest.asetTidakAdaMengembalikan404`, `menghapusAsetYangTidakAdaMengembalikan404`

## A-17: anotasi validasi hanya untuk field yang selalu wajib (minggu 13)
- Pertanyaan: Anotasi validasi mana yang dipakai untuk atribut yang bergantung pada jenis aset?
- Keputusan: Hanya `jenis` (`@NotNull`), `kode`, dan `nama` (`@NotBlank`) yang diberi anotasi di `AsetRequest`. Atribut yang bergantung jenis (`kapasitas`, `spesifikasi`, `nomorInventaris`, `laboratorium`, `tingkatRisiko`) tidak diberi anotasi, dan aturannya tetap dijaga oleh `AsetFactory` dan konstruktor model.
- Alasan: Anotasi bersifat statis dan tidak tahu jenis mana yang dipilih, jadi `@NotNull` pada `kapasitas` akan menolak permintaan LAPTOP yang sah. Menjaga aturan atribut di satu tempat (factory dan model) mencegah aturan yang sama ditulis dua kali dan bisa berbeda. Pelanggaran dilaporkan sebagai `IllegalArgumentException` lalu dipetakan menjadi 400 dengan `pesan`.
- Dampak ke kode: `AsetRequest` (anotasi), `AsetController.buat` (`@Valid`), `GlobalExceptionHandler.validasiGagal` dan `aturanDomainDilanggar`.
- Tes yang membuktikan: `Minggu13LanjutanApiTest.kodeKosongDitolakDenganPesanPerField`, `jenisKosongDitolakDenganPesanPerField`, `aturanDomainYangDilanggarMenjadi400`

## A-18: kode ganda ditolak dengan 409 dan tidak menimpa (minggu 13)
- Pertanyaan: Apa yang terjadi bila aset dengan kode yang sudah ada dibuat lagi, dan mana yang diperiksa lebih dulu, kode ganda atau data tidak valid?
- Keputusan: Kode ganda melempar `AsetSudahAdaException` yang dipetakan menjadi 409, dan data yang sudah ada tidak berubah. Data tidak valid diperiksa lebih dulu, jadi permintaan yang tidak valid selalu mendapat 400 walaupun kodenya ganda.
- Alasan: Di minggu 12 repository memakai `Map.put`, sehingga kode yang sama diam-diam menimpa data lama. Itu berbahaya, jadi sekarang dicegah di service. Memeriksa validitas lebih dulu membuat pesan error lebih berguna untuk pemanggil, karena data yang rusak tidak perlu dibandingkan dengan data yang ada.
- Dampak ke kode: `AsetService.buat` (membuat objek lewat `AsetFactory`, memeriksa `cariByKode`, baru `simpan`), `GlobalExceptionHandler.sudahAda`.
- Tes yang membuktikan: `Minggu13LanjutanApiTest.kodeGandaMenjadi409`

## A-19: bentuk respons kesalahan seragam (minggu 13)
- Pertanyaan: Bagaimana bentuk respons untuk semua jenis kesalahan, dan bagaimana mengatasi JSON yang rusak atau nilai enum yang tidak dikenal?
- Keputusan: Semua kesalahan memakai bentuk `KesalahanApi` (`status`, `pesan`, `kesalahan`). Kode status: 404 tidak ditemukan, 409 kode ganda, 400 untuk validasi gagal (kolom `kesalahan` berisi pesan per field), aturan domain dilanggar, dan isi JSON yang tidak dapat dibaca (mis. `"jenis":"XYZ"`).
- Alasan: Pemanggil API cukup membaca satu bentuk JSON untuk semua kegagalan. Menangani JSON yang tidak terbaca di handler yang sama mencegah respons bawaan Spring yang bentuknya berbeda.
- Dampak ke kode: `GlobalExceptionHandler` (lima handler), `KesalahanApi`.
- Tes yang membuktikan: `Minggu13LanjutanApiTest.asetTidakDitemukanPunyaBentukKesalahanSeragam`, `kodeGandaMenjadi409`

## A-20: laporan dan pembungkus halaman generik (minggu 13)
- Pertanyaan: Bagaimana laporan per jenis diurutkan dan apakah jenis tanpa aset ditampilkan? Bagaimana aturan halaman?
- Keputusan: `GET /api/laporan/aset-per-jenis` memakai stream `groupingBy` dan `counting` dengan `TreeMap`, sehingga kunci terurut alfabet dan jenis tanpa aset tidak muncul. `Halaman<T>` memakai nomor halaman mulai dari 0 dan ukuran lebih dari 0 (nilai lain melempar `IllegalArgumentException`, jadi 400). Nomor halaman yang melewati data mengembalikan isi kosong, bukan error.
- Alasan: `TreeMap` membuat keluaran stabil untuk dibaca dan diuji. `Halaman<T>` dibuat generik supaya satu kelas dan satu method pembagi halaman bisa dipakai ulang untuk tipe data apa pun (aset sekarang, peminjaman nanti) tanpa cast dan tanpa menulis ulang logikanya.
- Dampak ke kode: `LaporanController.asetPerJenis`, `Halaman.dari`, `AsetService.halaman`, `AsetController.halaman`.
- Tes yang membuktikan: `Minggu13LanjutanApiTest.laporanAsetPerJenisMemakaiStream`