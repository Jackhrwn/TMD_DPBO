-- Struktur tabel tachievement sesuai spesifikasi TMD DPBO.
-- Tidak ada kolom tambahan maupun Primary Key di luar spesifikasi TMD.
-- Data tambahan game (skin, hewan, kepemilikan Shop, reward) disimpan pada mekanisme terpisah.
CREATE DATABASE IF NOT EXISTS dbecowarrior;
USE dbecowarrior;

CREATE TABLE IF NOT EXISTS tachievement (
    username    VARCHAR(30) NOT NULL,
    destroyer   INT NOT NULL DEFAULT 0,   -- jumlah destroyer yang berhasil dilumpuhkan
    fire        INT NOT NULL DEFAULT 0,   -- jumlah titik api yang berhasil dipadamkan
    achievement INT NOT NULL DEFAULT 0    -- skor kumulatif pemain
);
