CREATE DATABASE IF NOT EXISTS arac_kiralama_db CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci;
USE arac_kiralama_db;

CREATE TABLE IF NOT EXISTS musteriler (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ad_soyad VARCHAR(100),
    ehliyet_no VARCHAR(50),
    telefon VARCHAR(30)
);

CREATE TABLE IF NOT EXISTS araclar (
    id INT AUTO_INCREMENT PRIMARY KEY,
    plaka VARCHAR(20) UNIQUE,
    marka VARCHAR(50),
    model VARCHAR(50),
    yil INT DEFAULT 2023,
    yakit_tipi VARCHAR(20) DEFAULT 'Benzin',
    vites_tipi VARCHAR(20) DEFAULT 'Otomatik',
    sehir VARCHAR(30) DEFAULT 'İstanbul',
    arac_tipi VARCHAR(20),
    gunluk_ucret DOUBLE,
    ekstra_ozellik VARCHAR(50),
    musait_mi BOOLEAN DEFAULT TRUE,
    kampanya_mi BOOLEAN DEFAULT FALSE
);