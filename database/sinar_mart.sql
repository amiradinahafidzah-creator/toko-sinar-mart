-- Database: `sinar_mart`
CREATE DATABASE IF NOT EXISTS `sinar_mart` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `sinar_mart`;

CREATE TABLE IF NOT EXISTS `pengguna` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `nama` varchar(100) NOT NULL,
  `username` varchar(50) NOT NULL UNIQUE,
  `password_hash` varchar(255) NOT NULL,
  `peran` enum('pemilik','kasir','admin_gudang') NOT NULL,
  `aktif` tinyint(1) DEFAULT 1,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO `pengguna` (`id`, `nama`, `username`, `password_hash`, `peran`, `aktif`) VALUES
(1, 'Pemilik', 'pemilik', 'ce6a7ecb9ee3c6d2b1c1d77fca97eb3afcd8aa8e226dfb2b71895c33a9888c97', 'pemilik', 1),
(2, 'Rina', 'rina', 'ce6a7ecb9ee3c6d2b1c1d77fca97eb3afcd8aa8e226dfb2b71895c33a9888c97', 'kasir', 1),
(3, 'Admin Gudang', 'admin_gudang', 'ce6a7ecb9ee3c6d2b1c1d77fca97eb3afcd8aa8e226dfb2b71895c33a9888c97', 'admin_gudang', 1);

CREATE TABLE IF NOT EXISTS `barang` (
  `kode` varchar(20) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `kategori` varchar(50) NOT NULL,
  `satuan` varchar(20) NOT NULL,
  `harga_beli` decimal(12,2) NOT NULL,
  `harga_jual` decimal(12,2) NOT NULL,
  `stok` int(11) NOT NULL,
  `stok_minimum` int(11) NOT NULL,
  `aktif` tinyint(1) DEFAULT 1,
  PRIMARY KEY (`kode`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO `barang` (`kode`, `nama`, `kategori`, `satuan`, `harga_beli`, `harga_jual`, `stok`, `stok_minimum`, `aktif`) VALUES
('B001', 'Beras 5 kg', 'Sembako', 'kantong', 62000.00, 68000.00, 38, 10, 1),
('B002', 'Minyak 1 L', 'Sembako', 'botol', 16000.00, 18000.00, 60, 15, 1),
('B003', 'Teh Botol', 'Minuman', 'botol', 3800.00, 5000.00, 120, 24, 1),
('B004', 'Air Mineral 600 ml', 'Minuman', 'botol', 2000.00, 3000.00, 32, 24, 1),
('B005', 'Gula 1 kg', 'Sembako', 'kantong', 14000.00, 16000.00, 8, 12, 1),
('B999', 'Uji Replikasi', 'Sembako', 'pcs', 1000.00, 2000.00, 10, 5, 1);

CREATE TABLE IF NOT EXISTS `pemasok` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `nama` varchar(100) NOT NULL,
  `kontak` varchar(50) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT IGNORE INTO `pemasok` (`id`, `nama`, `kontak`) VALUES
(1, 'CV Tirta Makmur', '0812-0000-0001');

CREATE TABLE IF NOT EXISTS `shift` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `kasir_id` int(11) NOT NULL,
  `waktu_buka` datetime NOT NULL,
  `waktu_tutup` datetime DEFAULT NULL,
  `modal_awal` decimal(12,2) NOT NULL,
  `uang_fisik` decimal(12,2) DEFAULT NULL,
  `selisih` decimal(12,2) DEFAULT NULL,
  `terkunci` tinyint(1) DEFAULT 0,
  `catatan_klarifikasi` text DEFAULT NULL,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`kasir_id`) REFERENCES `pengguna`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `transaksi` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `no_transaksi` varchar(50) NOT NULL UNIQUE,
  `kunci_idempoten` varchar(100) UNIQUE DEFAULT NULL,
  `shift_id` int(11) NOT NULL,
  `waktu` datetime NOT NULL,
  `subtotal` decimal(12,2) NOT NULL,
  `diskon` decimal(12,2) NOT NULL,
  `total` decimal(12,2) NOT NULL,
  `metode_bayar` enum('tunai','qris','transfer') NOT NULL,
  `nominal_bayar` decimal(12,2) NOT NULL,
  `kembalian` decimal(12,2) NOT NULL,
  `status` enum('lunas','diduga_duplikat') DEFAULT 'lunas',
  PRIMARY KEY (`id`),
  FOREIGN KEY (`shift_id`) REFERENCES `shift`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `detail_transaksi` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `transaksi_id` int(11) NOT NULL,
  `kode_barang` varchar(20) NOT NULL,
  `jumlah` int(11) NOT NULL,
  `harga_satuan` decimal(12,2) NOT NULL,
  `harga_beli` decimal(12,2) NOT NULL,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`transaksi_id`) REFERENCES `transaksi`(`id`),
  FOREIGN KEY (`kode_barang`) REFERENCES `barang`(`kode`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `penerimaan` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `no_faktur` varchar(50) NOT NULL UNIQUE,
  `pemasok_id` int(11) NOT NULL,
  `tanggal` date NOT NULL,
  `status_verifikasi` enum('menunggu','disetujui','ditolak') DEFAULT 'menunggu',
  `status_bayar` enum('tunai','utang') NOT NULL,
  `jatuh_tempo` date DEFAULT NULL,
  `dibuat_oleh` int(11) NOT NULL,
  `diverifikasi_oleh` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`pemasok_id`) REFERENCES `pemasok`(`id`),
  FOREIGN KEY (`dibuat_oleh`) REFERENCES `pengguna`(`id`),
  FOREIGN KEY (`diverifikasi_oleh`) REFERENCES `pengguna`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `detail_penerimaan` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `penerimaan_id` int(11) NOT NULL,
  `kode_barang` varchar(20) NOT NULL,
  `jumlah_faktur` int(11) NOT NULL,
  `jumlah_baik` int(11) NOT NULL,
  `jumlah_rusak` int(11) NOT NULL,
  `catatan` text DEFAULT NULL,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`penerimaan_id`) REFERENCES `penerimaan`(`id`),
  FOREIGN KEY (`kode_barang`) REFERENCES `barang`(`kode`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `retur` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `no_retur` varchar(50) NOT NULL UNIQUE,
  `transaksi_id` int(11) NOT NULL,
  `kode_barang` varchar(20) NOT NULL,
  `jumlah` int(11) NOT NULL,
  `alasan` text NOT NULL,
  `tindakan` enum('uang_kembali','tukar_barang') NOT NULL,
  `layak_jual` tinyint(1) NOT NULL,
  `status` enum('menunggu','disetujui','ditolak') DEFAULT 'menunggu',
  `disetujui_oleh` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`transaksi_id`) REFERENCES `transaksi`(`id`),
  FOREIGN KEY (`kode_barang`) REFERENCES `barang`(`kode`),
  FOREIGN KEY (`disetujui_oleh`) REFERENCES `pengguna`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `jejak_perubahan` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `waktu` datetime NOT NULL,
  `pengguna_id` int(11) NOT NULL,
  `tabel` varchar(50) NOT NULL,
  `aksi` varchar(50) NOT NULL,
  `nilai_lama` text DEFAULT NULL,
  `nilai_baru` text DEFAULT NULL,
  `alasan` text DEFAULT NULL,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`pengguna_id`) REFERENCES `pengguna`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
