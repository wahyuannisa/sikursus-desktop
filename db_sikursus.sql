-- =====================================================================
-- SIKURSUS Desktop - dump lengkap db_sikursus (Pertemuan 10, 12, 13)
-- Cara pakai : phpMyAdmin > Import  (atau tab SQL > tempel seluruh isi file)
-- Aman dijalankan berulang:
--   * peserta & users : CREATE TABLE IF NOT EXISTS (data TIDAK dihapus)
--   * instruktur, kursus, kelas, pendaftaran, pembayaran : dibuat ulang
--     sesuai skema Panduan Pertemuan 13 (data contoh diisi otomatis)
-- Setelah import, jalankan util/UserSeeder.java SEKALI bila tabel users kosong.
-- =====================================================================
CREATE DATABASE IF NOT EXISTS db_sikursus
  CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE db_sikursus;

-- ---------- tabel yang dipertahankan ----------
CREATE TABLE IF NOT EXISTS peserta (
  id_peserta     INT          NOT NULL AUTO_INCREMENT,
  nim            VARCHAR(20)  NOT NULL,
  nama           VARCHAR(100) NOT NULL,
  jenis_kelamin  CHAR(1)      NOT NULL,
  prodi          VARCHAR(100) NOT NULL,
  no_hp          VARCHAR(20)  DEFAULT NULL,
  email          VARCHAR(100) DEFAULT NULL,
  PRIMARY KEY (id_peserta),
  UNIQUE KEY uq_peserta_nim (nim)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS users (
  id_user       INT AUTO_INCREMENT PRIMARY KEY,
  username      VARCHAR(50)  NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role          ENUM('ADMIN','OPERATOR') NOT NULL DEFAULT 'OPERATOR',
  aktif         BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------- tabel yang dibuat ulang (urutan: anak dulu) ----------
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS pembayaran;
DROP TABLE IF EXISTS pendaftaran;
DROP TABLE IF EXISTS kelas;
DROP TABLE IF EXISTS kursus;
DROP TABLE IF EXISTS instruktur;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE instruktur (
  id_instruktur INT          NOT NULL AUTO_INCREMENT,
  nama          VARCHAR(100) NOT NULL,
  no_hp         VARCHAR(20)  NOT NULL DEFAULT '',
  keahlian      VARCHAR(100) NOT NULL,
  PRIMARY KEY (id_instruktur)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE kursus (
  id_kursus   INT           NOT NULL AUTO_INCREMENT,
  kode_kursus VARCHAR(20)   NOT NULL,
  nama_kursus VARCHAR(100)  NOT NULL,
  level       VARCHAR(30)   NOT NULL,
  biaya       DECIMAL(12,2) NOT NULL DEFAULT 0,
  PRIMARY KEY (id_kursus),
  UNIQUE KEY uq_kursus_kode (kode_kursus)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE kelas (
  id_kelas      INT         NOT NULL AUTO_INCREMENT,
  nama_kelas    VARCHAR(50) NOT NULL,
  id_kursus     INT         NOT NULL,
  id_instruktur INT         NOT NULL,
  hari          VARCHAR(10) NOT NULL,
  jam           VARCHAR(20) NOT NULL,
  PRIMARY KEY (id_kelas),
  UNIQUE KEY uq_kelas_nama (nama_kelas),
  CONSTRAINT fk_kelas_kursus     FOREIGN KEY (id_kursus)
      REFERENCES kursus(id_kursus),
  CONSTRAINT fk_kelas_instruktur FOREIGN KEY (id_instruktur)
      REFERENCES instruktur(id_instruktur)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE pendaftaran (
  id_pendaftaran INT         NOT NULL AUTO_INCREMENT,
  id_peserta     INT         NOT NULL,
  id_kelas       INT         NOT NULL,
  tanggal_daftar DATE        NOT NULL,
  status         VARCHAR(20) NOT NULL DEFAULT 'AKTIF',
  PRIMARY KEY (id_pendaftaran),
  UNIQUE KEY uq_pendaftaran (id_peserta, id_kelas),
  CONSTRAINT fk_pendaftaran_peserta FOREIGN KEY (id_peserta)
      REFERENCES peserta(id_peserta),
  CONSTRAINT fk_pendaftaran_kelas   FOREIGN KEY (id_kelas)
      REFERENCES kelas(id_kelas)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE pembayaran (
  id_pembayaran  INT           NOT NULL AUTO_INCREMENT,
  id_pendaftaran INT           NOT NULL,
  tanggal_bayar  DATE          NOT NULL,
  nominal        DECIMAL(12,2) NOT NULL,
  metode         VARCHAR(20)   NOT NULL,
  status         VARCHAR(20)   NOT NULL DEFAULT 'LUNAS',
  PRIMARY KEY (id_pembayaran),
  CONSTRAINT fk_pembayaran_pendaftaran FOREIGN KEY (id_pendaftaran)
      REFERENCES pendaftaran(id_pendaftaran)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------- data contoh ----------
INSERT IGNORE INTO peserta (nim, nama, jenis_kelamin, prodi, no_hp, email) VALUES
('252001', 'Ahmad Fauzan',  'L', 'Informatika', '081234567801', 'ahmad@example.test'),
('252002', 'Siti Rahmah',   'P', 'Informatika', '081234567802', 'siti@example.test'),
('252003', 'Rizky Maulana', 'L', 'Informatika', '081234567803', 'rizky@example.test'),
-- peserta khusus uji DELETE (tidak punya pendaftaran)
('259901', 'Data Uji CRUD', 'L', 'Informatika', '081200000001', 'uji.crud@example.test');

INSERT INTO instruktur (nama, no_hp, keahlian) VALUES
('Dina Pratama',  '081234567890', 'Java'),
('Budi Santoso',  '081234567891', 'Web');

INSERT INTO kursus (kode_kursus, nama_kursus, level, biaya) VALUES
('JV101', 'Java Desktop Fundamental', 'Pemula',   750000),
('WB201', 'Pengembangan Web',         'Menengah', 950000);

INSERT INTO kelas (nama_kelas, id_kursus, id_instruktur, hari, jam)
SELECT 'Java-A', k.id_kursus, i.id_instruktur, 'Senin',  '08:00 - 10:00'
FROM kursus k, instruktur i WHERE k.kode_kursus='JV101' AND i.nama='Dina Pratama';
INSERT INTO kelas (nama_kelas, id_kursus, id_instruktur, hari, jam)
SELECT 'Java-B', k.id_kursus, i.id_instruktur, 'Rabu',   '13:00 - 15:00'
FROM kursus k, instruktur i WHERE k.kode_kursus='JV101' AND i.nama='Dina Pratama';
INSERT INTO kelas (nama_kelas, id_kursus, id_instruktur, hari, jam)
SELECT 'Web-A',  k.id_kursus, i.id_instruktur, 'Jumat',  '09:00 - 11:00'
FROM kursus k, instruktur i WHERE k.kode_kursus='WB201' AND i.nama='Budi Santoso';

INSERT INTO pendaftaran (id_peserta, id_kelas, tanggal_daftar, status)
SELECT p.id_peserta, k.id_kelas, '2026-11-01', 'AKTIF'
FROM peserta p, kelas k WHERE p.nim='252001' AND k.nama_kelas='Java-A';
INSERT INTO pendaftaran (id_peserta, id_kelas, tanggal_daftar, status)
SELECT p.id_peserta, k.id_kelas, '2026-11-03', 'AKTIF'
FROM peserta p, kelas k WHERE p.nim='252002' AND k.nama_kelas='Java-A';
INSERT INTO pendaftaran (id_peserta, id_kelas, tanggal_daftar, status)
SELECT p.id_peserta, k.id_kelas, '2026-11-05', 'AKTIF'
FROM peserta p, kelas k WHERE p.nim='252002' AND k.nama_kelas='Web-A';
INSERT INTO pendaftaran (id_peserta, id_kelas, tanggal_daftar, status)
SELECT p.id_peserta, k.id_kelas, '2026-11-10', 'AKTIF'
FROM peserta p, kelas k WHERE p.nim='252003' AND k.nama_kelas='Java-B';

INSERT INTO pembayaran (id_pendaftaran, tanggal_bayar, nominal, metode, status)
SELECT p.id_pendaftaran, '2026-11-02', 750000, 'TRANSFER', 'LUNAS'
FROM pendaftaran p JOIN peserta s ON s.id_peserta=p.id_peserta
JOIN kelas k ON k.id_kelas=p.id_kelas WHERE s.nim='252001' AND k.nama_kelas='Java-A';
INSERT INTO pembayaran (id_pendaftaran, tanggal_bayar, nominal, metode, status)
SELECT p.id_pendaftaran, '2026-11-04', 400000, 'TUNAI', 'CICILAN'
FROM pendaftaran p JOIN peserta s ON s.id_peserta=p.id_peserta
JOIN kelas k ON k.id_kelas=p.id_kelas WHERE s.nim='252002' AND k.nama_kelas='Java-A';
INSERT INTO pembayaran (id_pendaftaran, tanggal_bayar, nominal, metode, status)
SELECT p.id_pendaftaran, '2026-11-12', 350000, 'TUNAI', 'LUNAS'
FROM pendaftaran p JOIN peserta s ON s.id_peserta=p.id_peserta
JOIN kelas k ON k.id_kelas=p.id_kelas WHERE s.nim='252002' AND k.nama_kelas='Java-A';
INSERT INTO pembayaran (id_pendaftaran, tanggal_bayar, nominal, metode, status)
SELECT p.id_pendaftaran, '2026-11-06', 950000, 'QRIS', 'LUNAS'
FROM pendaftaran p JOIN peserta s ON s.id_peserta=p.id_peserta
JOIN kelas k ON k.id_kelas=p.id_kelas WHERE s.nim='252002' AND k.nama_kelas='Web-A';
INSERT INTO pembayaran (id_pendaftaran, tanggal_bayar, nominal, metode, status)
SELECT p.id_pendaftaran, '2026-11-15', 750000, 'TRANSFER', 'LUNAS'
FROM pendaftaran p JOIN peserta s ON s.id_peserta=p.id_peserta
JOIN kelas k ON k.id_kelas=p.id_kelas WHERE s.nim='252003' AND k.nama_kelas='Java-B';

-- ---------- pemeriksaan cepat ----------
SELECT (SELECT COUNT(*) FROM peserta)     AS jumlah_peserta,
       (SELECT COUNT(*) FROM pendaftaran) AS jumlah_pendaftaran,
       (SELECT COUNT(*) FROM pembayaran)  AS jumlah_pembayaran;
