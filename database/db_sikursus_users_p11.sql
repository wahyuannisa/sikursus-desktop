-- Pertemuan 11: tabel users untuk login.
-- Jalankan di phpMyAdmin > db_sikursus > tab SQL.
CREATE TABLE IF NOT EXISTS users (
    id_user INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN','OPERATOR') NOT NULL DEFAULT 'OPERATOR',
    aktif BOOLEAN NOT NULL DEFAULT TRUE
);
