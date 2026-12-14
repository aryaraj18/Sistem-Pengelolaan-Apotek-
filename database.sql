CREATE DATABASE IF NOT EXISTS apotek_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE apotek_db;

-- 1. Tabel pengguna
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    name VARCHAR(150) NOT NULL,
    phone VARCHAR(25),
    role VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

-- 2. Tabel obat
CREATE TABLE IF NOT EXISTS medicines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    category VARCHAR(100) NOT NULL,
    unit VARCHAR(30) NOT NULL,
    sell_price DECIMAL(15,2) NOT NULL,
    minimum_stock INT NOT NULL DEFAULT 0,
    description TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
);

-- 3. Tabel batch stok
CREATE TABLE IF NOT EXISTS stock_batches (
    id_batch VARCHAR(50) PRIMARY KEY,
    id_obat BIGINT NOT NULL,
    jumlah_stok INT NOT NULL,
    tanggal_masuk DATE NOT NULL,
    tanggal_kedaluwarsa DATE,
    FOREIGN KEY (id_obat) REFERENCES medicines(id)
);

-- 4. Tabel pergerakan stok
CREATE TABLE IF NOT EXISTS stock_movements (
    id_movement VARCHAR(50) PRIMARY KEY,
    id_batch VARCHAR(50) NOT NULL,
    perubahan_jumlah INT NOT NULL,
    jenis_pergerakan VARCHAR(50) NOT NULL,
    alasan TEXT,
    dibuat_pada DATETIME NOT NULL,
    FOREIGN KEY (id_batch) REFERENCES stock_batches(id_batch)
);

-- 5. Tabel transaksi
CREATE TABLE IF NOT EXISTS sales (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_number VARCHAR(70) NOT NULL UNIQUE,
    cashier_id BIGINT NOT NULL,
    sub_total DECIMAL(15,2) NOT NULL,
    discount_total DECIMAL(15,2) NOT NULL DEFAULT 0,
    total DECIMAL(15,2) NOT NULL,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    cancelled BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (cashier_id) REFERENCES users(id)
);

-- 6. Tabel detail transaksi
CREATE TABLE IF NOT EXISTS sale_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sale_id BIGINT NOT NULL,
    medicine_id BIGINT NOT NULL,
    medicine_name_snapshot VARCHAR(150) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(15,2) NOT NULL,
    discount_amount DECIMAL(15,2) NOT NULL DEFAULT 0,
    line_total DECIMAL(15,2) NOT NULL,
    FOREIGN KEY (sale_id) REFERENCES sales(id),
    FOREIGN KEY (medicine_id) REFERENCES medicines(id)
);

-- 7. Tabel pembayaran
CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sale_id BIGINT NOT NULL UNIQUE,
    payment_method VARCHAR(20) NOT NULL,
    amount_paid DECIMAL(15,2) NOT NULL,
    payment_reference VARCHAR(150),
    confirmed BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (sale_id) REFERENCES sales(id)
);