# Langkah melengkapi P12 & P13 (urut, +- 15 menit)

1. Laragon > Start All. phpMyAdmin > Import `db_sikursus.sql`.
2. NetBeans: Open Project folder ini, tunggu Maven selesai unduh dependency, lalu **Clean and Build**.
3. Klik kanan `src/main/java/app/KompilasiReport.java` > **Run File**.
   Output harus: `[OK] laporan_peserta.jasper`, `[OK] laporan_pendaftaran.jasper`,
   `[OK] laporan_pembayaran.jasper`, `[OK] PDF dibuat`.
   - File `.jasper` muncul di `src/main/resources/report/`.
   - `Laporan_Peserta_SIKURSUS.pdf` muncul di folder project. Buka dan cek isinya.
   (Klik kanan project > Refresh bila belum terlihat di tab Projects/Files.)
4. **Clean and Build** lagi, lalu Run Project (mulai dari Login: admin / Admin@123).
5. Uji dan ambil screenshot:
   - Master > Peserta > **Cetak** -> JasperViewer (P12).
   - Transaksi > Pendaftaran > pilih baris ID 1 > **Cetak Terpilih**; ulangi ID lain. Lihat Output NetBeans "ID terpilih: N".
   - Tanpa memilih baris > Cetak Terpilih -> muncul pesan.
   - Laporan > Laporan Pembayaran: periode sempit dan luas; periode tanpa transaksi.
6. Di Jaspersoft Studio 6.21.5 (bila tersedia): import 3 jrxml ke project `SIKURSUS_REPORT`, buat Data Adapter
   `SIKURSUS MySQL`, Read Fields, Preview, lalu ambil screenshot Test Connection / Design / Preview / Parameter.
7. Isi checklist di folder `P12_...` dan `P13_...` (centang hanya yang sudah diuji) dan susun screenshot ke
   `SCREENSHOOT BUKTI/pertemuan 12` dan `pertemuan 13`.
