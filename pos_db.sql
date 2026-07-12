CREATE DATABASE IF NOT EXISTS pos_db;
USE pos_db;

CREATE TABLE users (
    id_user INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('Admin', 'Kasir') NOT NULL,
    nama VARCHAR(100) NOT NULL
);

CREATE TABLE barang (
    id_barang INT AUTO_INCREMENT PRIMARY KEY,
    nama_barang VARCHAR(100) NOT NULL,
    harga_beli DOUBLE NOT NULL,
    harga_jual DOUBLE NOT NULL,
    stok INT NOT NULL
);

CREATE TABLE pelanggan (
    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
    nama_pelanggan VARCHAR(100) NOT NULL,
    no_telp VARCHAR(20),
    alamat TEXT
);

CREATE TABLE penjualan (
    id_penjualan INT AUTO_INCREMENT PRIMARY KEY,
    tanggal DATETIME DEFAULT CURRENT_TIMESTAMP,
    id_pelanggan INT,
    id_user INT,
    total_harga DOUBLE NOT NULL,
    FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan) ON DELETE SET NULL,
    FOREIGN KEY (id_user) REFERENCES users(id_user) ON DELETE SET NULL
);

CREATE TABLE detail_penjualan (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    id_penjualan INT,
    id_barang INT,
    harga DOUBLE NOT NULL,
    jumlah INT NOT NULL,
    subtotal DOUBLE NOT NULL,
    FOREIGN KEY (id_penjualan) REFERENCES penjualan(id_penjualan) ON DELETE CASCADE,
    FOREIGN KEY (id_barang) REFERENCES barang(id_barang) ON DELETE RESTRICT
);

-- VIEW: Laporan Penjualan
CREATE OR REPLACE VIEW v_laporan_penjualan AS
SELECT 
    p.id_penjualan, 
    p.tanggal, 
    pl.nama_pelanggan, 
    u.nama AS kasir, 
    p.total_harga
FROM penjualan p
LEFT JOIN pelanggan pl ON p.id_pelanggan = pl.id_pelanggan
LEFT JOIN users u ON p.id_user = u.id_user;

-- FUNCTION: Total Pendapatan Harian
DELIMITER $$
CREATE FUNCTION fn_total_pendapatan_hari_ini(tgl DATE) RETURNS DOUBLE
DETERMINISTIC
BEGIN
    DECLARE total DOUBLE;
    SELECT SUM(total_harga) INTO total FROM penjualan WHERE DATE(tanggal) = tgl;
    RETURN IFNULL(total, 0);
END$$
DELIMITER ;

-- PROCEDURE: Tambah Stok Barang (Bisa dipanggil dari GUI saat barang masuk)
DELIMITER $$
CREATE PROCEDURE sp_tambah_stok(IN p_id_barang INT, IN p_tambahan_stok INT)
BEGIN
    UPDATE barang SET stok = stok + p_tambahan_stok WHERE id_barang = p_id_barang;
END$$
DELIMITER ;

-- TRIGGER: Kurangi stok otomatis saat transaksi penjualan
DELIMITER $$
CREATE TRIGGER trg_kurangi_stok
AFTER INSERT ON detail_penjualan
FOR EACH ROW
BEGIN
    UPDATE barang SET stok = stok - NEW.jumlah WHERE id_barang = NEW.id_barang;
END$$
DELIMITER ;

-- Insert initial Admin user
INSERT INTO users (username, password, role, nama) VALUES ('admin', 'admin', 'Admin', 'Administrator');
