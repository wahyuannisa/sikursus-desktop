-- Pertemuan 11: tabel master Instruktur, Kursus, Kelas.
-- Jalankan di phpMyAdmin > db_sikursus > tab SQL (aman dijalankan berulang).

CREATE TABLE IF NOT EXISTS instruktur (
    id_instruktur INT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    no_hp VARCHAR(20) NOT NULL DEFAULT '',
    keahlian VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS kursus (
    kode_kursus VARCHAR(20) PRIMARY KEY,
    nama_kursus VARCHAR(100) NOT NULL,
    level VARCHAR(30) NOT NULL,
    biaya DECIMAL(12,2) NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS kelas (
    id_kelas INT AUTO_INCREMENT PRIMARY KEY,
    kode_kursus VARCHAR(20) NOT NULL,
    id_instruktur INT NOT NULL,
    hari VARCHAR(10) NOT NULL,
    jam VARCHAR(20) NOT NULL,
    CONSTRAINT fk_kelas_kursus FOREIGN KEY (kode_kursus)
        REFERENCES kursus(kode_kursus),
    CONSTRAINT fk_kelas_instruktur FOREIGN KEY (id_instruktur)
        REFERENCES instruktur(id_instruktur)
);

-- Data contoh (hanya terisi bila tabel masih kosong)
INSERT IGNORE INTO kursus (kode_kursus, nama_kursus, level, biaya) VALUES
('JV101', 'Dasar Pemrograman Java', 'Pemula', 750000),
('WB201', 'Pengembangan Web', 'Menengah', 950000);

INSERT INTO instruktur (nama, no_hp, keahlian)
SELECT 'Budi Santoso', '081234567890', 'Java' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM instruktur);
