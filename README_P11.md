> **Pembaruan P10/P12/P13:** lihat `README_P10_P12_P13.md`. Skema database kini memakai `db_sikursus.sql` (root);
> `db_sikursus_master_p11.sql` diarsipkan di `database/_arsip_p11/`.

# SIKURSUS Desktop - Pertemuan 11 (Menu, Login, Dashboard, Role)

## Cara memakai di NetBeans
1. Ekstrak zip. File > Open Project > pilih folder project ini.
2. Nyalakan Laragon + MySQL. phpMyAdmin > db_sikursus > tab SQL, jalankan
   `database/db_sikursus_users_p11.sql` LALU `database/db_sikursus_master_p11.sql`
   (tabel instruktur, kursus, kelas).
3. Klik kanan `src/main/java/util/UserSeeder.java` > Run File (cukup SEKALI).
   Akun: admin / Admin@123 (ADMIN), operator / Operator@123 (OPERATOR).
4. Clean and Build, lalu Run Project. Aplikasi mulai dari Login.
5. Jika password MySQL tidak kosong, ubah PASS di `config/Database.java`.

## Perubahan pada versi ini
- Folder `Model/` dan `View/` diganti `model/` dan `view/` (sesuai package & panduan).
- `package View;` di FormPendaftaranKursus & formpendaftaran diganti `package view;`.
- Ditambah `model/Kelas.java`.
- Instruktur, Kursus, Kelas kini CRUD LENGKAP (Simpan/Ubah/Hapus/Reset/Cari + JTable):
  `dao/{Instruktur,Kursus,Kelas}DAO.java`, `view/MasterFrame.java` (kerangka bersama),
  `view/{Instruktur,Kursus,Kelas}Frame.java`.
- Semua form lama (FormPeserta, FormPendaftaranKursus, formpendaftaran) kini DISPOSE_ON_CLOSE.
- Ditambah folder `P11_NIM_NAMA/` (daftar screenshot + template catatan pengujian).

## Catatan
- Jika di database Anda sudah ada tabel `instruktur`/`kursus`/`kelas` dengan kolom berbeda,
  hapus dulu tabel lama (DROP TABLE kelas, kursus, instruktur) lalu jalankan SQL master.
- LoginFrame & DashboardFrame ditulis dengan kode (tanpa tab Design), nama variabel sama dengan panduan.
- Screenshot bukti harus Anda ambil sendiri dari aplikasi yang berjalan.

## Pembaruan terakhir
- Menu Transaksi > Pendaftaran kini membuka FormPendaftaranKursus lewat WindowManager.
- Folder bukti diganti nama menjadi P11_241004613201038_SuryaDharma; ditambah jawaban_refleksi.txt.
- BELUM ada: 7 screenshot dan hasil uji T01-T12 (harus diambil dari aplikasi yang berjalan).
- Versi khusus Pertemuan 11: screenshot dan latihan pertemuan 1-10 dikeluarkan.
