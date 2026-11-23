# SIKURSUS Desktop - Pertemuan 10, 12, 13 (CRUD Peserta, Jasper Report, Report Relasional)

Nama: Surya Dharma | NIM: 241004613201038 | Mata kuliah: Pemrograman Berorientasi Objek

## Cara menjalankan (NetBeans + Laragon)
1. Ekstrak zip. NetBeans: File > Open Project > pilih folder ini (project Maven). Tunggu dependency selesai diunduh
   (butuh internet; JasperReports 6.21.5 cukup besar).
2. Nyalakan Laragon > Start All. phpMyAdmin > tab **Import** > pilih `db_sikursus.sql`.
   * Aman diulang. `peserta` dan `users` TIDAK dihapus. Tabel `instruktur`, `kursus`, `kelas` dibuat ulang dengan skema
     Pertemuan 13 (id_kursus, nama_kelas), lalu `pendaftaran` dan `pembayaran` dibuat beserta data contoh.
3. Bila tabel `users` kosong: klik kanan `util/UserSeeder.java` > Run File (sekali). Akun: `admin / Admin@123`,
   `operator / Operator@123`.
4. Bila password MySQL tidak kosong, ubah `PASS` di `config/Database.java`.
5. Clean and Build > Run Project (mulai dari Login).

## Isi pekerjaan per pertemuan
**P10 - CRUD Peserta + JTable + Search**: sudah ada di `PesertaFrame` + `PesertaDAO` (findAll, update, delete + konfirmasi,
search LIKE berparameter, refresh, reset). Ditambah penanganan foreign key (peserta ber-pendaftaran tidak bisa dihapus)
dan peserta uji `259901` di database.

**P12 - Jasper Report peserta**: `src/main/resources/report/laporan_peserta.jrxml`, dependency JasperReports 6.21.5 di `pom.xml`,
`report/ReportService.tampilkanLaporanPeserta()`, tombol **Cetak** di Master Peserta, menu Laporan > Laporan Peserta.

**P13 - Report relasional + parameter**:
* Skema relasional sesuai panduan (`db_sikursus.sql`).
* Master Kelas diperbarui (nama kelas + relasi `id_kursus`), `Kursus` memiliki `id_kursus`.
* Transaksi baru: `PendaftaranFrame` (CRUD + **Cetak Terpilih** -> `laporan_pendaftaran` dengan `P_ID_PENDAFTARAN`) dan
  `PembayaranFrame` (CRUD).
* `LaporanPembayaranFrame` (menu Laporan > Laporan Pembayaran): rentang tanggal `P_TANGGAL_AWAL` / `P_TANGGAL_AKHIR`
  (java.sql.Date), validasi tanggal, tampil di JasperViewer, atau Export PDF.

## Perubahan teknis lain
* Folder `Model/` dan `View/` diganti `model/` dan `view/` agar sesuai nama package (sebelumnya `FormPendaftaranKursus`
  dan `formpendaftaran` masih `package View;` sehingga Dashboard tidak bisa mengenalinya). `UjiPraktikum7` ikut diperbaiki.
* Menu Transaksi > Pendaftaran kini membuka `PendaftaranFrame` (versi database). Form lama `FormPendaftaranKursus`
  (simulasi biaya, P7) tetap ada di project.
* `database/db_sikursus_master_p11.sql` dipindahkan ke `database/_arsip_p11/` (digantikan `db_sikursus.sql`);
  `db_sikursus_data_uji_p10.sql` dihapus karena data uji sudah masuk `db_sikursus.sql`.
* `ReportService` memuat `.jasper` lebih dulu; bila belum ada / versi tidak cocok, otomatis mengompilasi `.jrxml`.

## Status: apa yang sudah dan belum
| Bagian | Status |
|---|---|
| Kode Java (compile `-source 8`) | Lolos kompilasi di lingkungan pembuatan (dengan stub JasperReports) |
| SQL, `.jrxml`, tampilan form | **Belum dijalankan terhadap MySQL/Jaspersoft sungguhan** (tidak tersedia saat pembuatan). Jalankan dan uji dulu |
| `*.jasper` | **Harus Anda compile** di Jaspersoft Studio 6.21.5 lalu salin ke `src/main/resources/report/` |
| PDF `Laporan_Peserta_SIKURSUS.pdf`, semua screenshot, hasil uji | **Harus Anda ambil sendiri**; template ada di folder `P10_...`, `P12_...`, `P13_...` |

## Catatan versi
* Panduan P12 menyebut `mysql-connector-j` versi `26.10.0`; `pom.xml` project memakai `8.2.0` yang sudah berjalan di
  P9-P11. Ganti hanya jika dosen mengharuskan.
* Jaspersoft Studio dan library harus sama-sama **6.21.5**. Bila kompilasi `.jrxml` saat runtime gagal pada JDK baru,
  gunakan `.jasper` hasil Studio.
* Bila Maven gagal mengunduh iText, pastikan repository `jaspersoft-third-party` di `pom.xml` bisa diakses.

## Peta berkas penting
```
db_sikursus.sql                         dump lengkap (P10-P13)
pom.xml                                 + JasperReports 6.21.5
src/main/java/report/ReportService.java
src/main/java/dao/{Pendaftaran,Pembayaran,Kelas,Kursus}DAO.java
src/main/java/model/{Pendaftaran,Pembayaran,Kelas,Kursus}.java
src/main/java/view/{Pendaftaran,Pembayaran,LaporanPembayaran,Kelas,Peserta,Dashboard}Frame.java
src/main/resources/report/*.jrxml       laporan_peserta, laporan_pendaftaran, laporan_pembayaran
P10_241004613201038_SuryaDharma/        checklist bukti, catatan uji, jawaban cek pemahaman
P12_241004613201038_SuryaDharma/        checklist Jasper Studio + SQL
P13_241004613201038_SuryaDharma/        checklist Bukti 1-8, uji end-to-end, SQL bukti
```
