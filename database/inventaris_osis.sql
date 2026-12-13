-- =====================================================================
-- Sistem Peminjaman Barang Inventaris OSIS - SMK Pertiwi Kuningan
-- Database : inventaris_osis (MySQL/MariaDB, Engine InnoDB)
-- Cara pakai: phpMyAdmin (XAMPP) -> tab Import, atau jalankan di tab SQL
-- PERHATIAN: skrip ini MENGHAPUS database inventaris_osis lalu membuatnya ulang.
-- =====================================================================
DROP DATABASE IF EXISTS inventaris_osis;
CREATE DATABASE inventaris_osis CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE inventaris_osis;

-- 0. KELAS (MASTER) -----------------------------------------------------
CREATE TABLE kelas (
  id_kelas VARCHAR(10) NOT NULL COMMENT 'Format KLS-001',
  tingkat  VARCHAR(5)  NOT NULL COMMENT 'X, XI, atau XII',
  jurusan  VARCHAR(10) NOT NULL COMMENT 'Mis. TKJ, TKR, TSM, RPL, LP',
  PRIMARY KEY (id_kelas),
  UNIQUE KEY uq_kelas (tingkat, jurusan)
) ENGINE=InnoDB;

-- 1. PENGGUNA (akun login sekaligus data siswa untuk peran Peminjam) ------
CREATE TABLE pengguna (
  id_pengguna   VARCHAR(10) NOT NULL,
  nama_lengkap  VARCHAR(60) NOT NULL,
  nama_pengguna VARCHAR(30) NOT NULL COMMENT 'Username',
  kata_sandi    CHAR(64)    NOT NULL COMMENT 'Hash SHA-256',
  peran         ENUM('Admin','Petugas Piket','Peminjam') NOT NULL,
  kelas         VARCHAR(15) NULL COMMENT 'Hanya untuk Peminjam, mis. XI TKJ',
  jabatan       VARCHAR(60) NULL COMMENT 'Untuk Admin/Petugas Piket, mis. Pengurus OSIS',
  status        ENUM('Aktif','Nonaktif') NOT NULL DEFAULT 'Aktif',
  PRIMARY KEY (id_pengguna),
  UNIQUE KEY uq_nama_pengguna (nama_pengguna)
) ENGINE=InnoDB;

-- 2. BARANG -----------------------------------------------------------
CREATE TABLE barang (
  id_barang      VARCHAR(10) NOT NULL COMMENT 'Format BRG-001',
  nama_barang    VARCHAR(60) NOT NULL,
  jumlah_baik    INT NOT NULL DEFAULT 0 COMMENT 'Total unit baik, termasuk yang sedang dipinjam',
  jumlah_rusak   INT NOT NULL DEFAULT 0,
  stok_tersedia  INT NOT NULL DEFAULT 0 COMMENT 'Unit baik yang siap dipinjam',
  dapat_dipinjam TINYINT(1) NOT NULL DEFAULT 1 COMMENT '1=Dapat Dipinjam, 0=Aset Tetap',
  PRIMARY KEY (id_barang)
) ENGINE=InnoDB;

-- 3. PEMINJAMAN (MASTER) ----------------------------------------------
CREATE TABLE peminjaman (
  no_peminjaman       VARCHAR(20) NOT NULL COMMENT 'Format PMJ-2026-001',
  tgl_pengajuan       DATE NOT NULL,
  id_peminjam         VARCHAR(10) NOT NULL COMMENT 'Pengguna berperan Peminjam',
  id_petugas          VARCHAR(10) NULL,
  tgl_validasi        DATE NULL,
  tgl_pinjam          DATE NOT NULL,
  tgl_rencana_kembali DATE NOT NULL,
  tgl_kembali         DATE NULL,
  keperluan           VARCHAR(200) NOT NULL DEFAULT '-' COMMENT 'Keperluan peminjaman, diisi peminjam',
  status ENUM('Pending','Disetujui','Ditolak','Dibatalkan','Dipinjam','Selesai') NOT NULL DEFAULT 'Pending',
  alasan_penolakan VARCHAR(200) NULL COMMENT 'Diisi Admin saat menolak pengajuan',
  sanksi VARCHAR(200) NULL COMMENT 'Sanksi kerusakan yang dicatat Petugas Piket saat pengembalian',
  denda  INT NOT NULL DEFAULT 0 COMMENT 'Denda keterlambatan (Rp), otomatis Rp5.000 per hari',
  PRIMARY KEY (no_peminjaman),
  CONSTRAINT fk_pinjam_peminjam FOREIGN KEY (id_peminjam)
    REFERENCES pengguna (id_pengguna) ON UPDATE CASCADE,
  CONSTRAINT fk_pinjam_petugas FOREIGN KEY (id_petugas)
    REFERENCES pengguna (id_pengguna) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- 4. PEMINJAMAN_DETAIL ------------------------------------------------
CREATE TABLE peminjaman_detail (
  id_detail       INT NOT NULL AUTO_INCREMENT,
  no_peminjaman   VARCHAR(20) NOT NULL,
  id_barang       VARCHAR(10) NOT NULL,
  jumlah          INT NOT NULL,
  jumlah_rusak    INT NOT NULL DEFAULT 0,
  catatan_kondisi VARCHAR(200) NULL,
  PRIMARY KEY (id_detail),
  CONSTRAINT fk_detail_pinjam FOREIGN KEY (no_peminjaman)
    REFERENCES peminjaman (no_peminjaman) ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_detail_barang FOREIGN KEY (id_barang)
    REFERENCES barang (id_barang) ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================================
-- DATA AWAL
-- Akun bawaan (username -> kata sandi, disimpan sebagai hash SHA-256):
--   ADMIN        -> fadlanadmin   (Admin: Fadlan, Koordinator Administrasi)
--   242510066157 -> piket1        (Petugas Piket: Abifa Shidqi Ali, Pengurus OSIS)
--   242510066159 -> piket2        (Petugas Piket: Ali Hafidz Nurhasan, Pengurus OSIS)
--   siswa1 / siswa2 -> siswa123   (Peminjam contoh)
-- =====================================================================
INSERT INTO kelas (id_kelas, tingkat, jurusan) VALUES
('KLS-001','X','TKR'),
('KLS-002','X','TKJ'),
('KLS-003','X','TSM'),
('KLS-004','X','RPL'),
('KLS-005','X','LP'),
('KLS-006','XI','TKR'),
('KLS-007','XI','TKJ'),
('KLS-008','XI','TSM'),
('KLS-009','XI','RPL'),
('KLS-010','XI','LP'),
('KLS-011','XII','TKR'),
('KLS-012','XII','TKJ'),
('KLS-013','XII','TSM'),
('KLS-014','XII','RPL'),
('KLS-015','XII','LP');

INSERT INTO pengguna (id_pengguna, nama_lengkap, nama_pengguna, kata_sandi, peran, kelas, jabatan, status) VALUES
('USR-001','Fadlan','ADMIN','17bc84570e1ed28a8d43bff19454eb9245b20b74c724829abfaa0eb2c169c6ed','Admin',NULL,'Koordinator Administrasi','Aktif'),
('USR-002','Abifa Shidqi Ali','242510066157','7e76b2bfdff70baadd784bfe5e498509684fe076c3b71a157cd253fb1a800f93','Petugas Piket',NULL,'Pengurus OSIS','Aktif'),
('USR-003','Aditya Pratama','siswa1','ca82d8a67832679fdc39c9156f087e31236b833ee7371eb3d6e081aeb90016c9','Peminjam','XI TKJ',NULL,'Aktif'),
('USR-004','Siti Nurhaliza','siswa2','ca82d8a67832679fdc39c9156f087e31236b833ee7371eb3d6e081aeb90016c9','Peminjam','XI LP',NULL,'Aktif'),
('USR-005','Ali Hafidz Nurhasan','242510066159','c58ccd5f2e6f48d2fd67ff4d969b17678a37645ee983b68afd386f769df3f056','Petugas Piket',NULL,'Pengurus OSIS','Aktif');

INSERT INTO barang (id_barang, nama_barang, jumlah_baik, jumlah_rusak, stok_tersedia, dapat_dipinjam) VALUES
('BRG-001','Mikrofon Kabel',6,0,6,1),
('BRG-002','Mikrofon Wireless',3,1,3,1),
('BRG-003','Speaker Aktif Portable',2,0,2,1),
('BRG-004','Sound System Set',1,0,1,1),
('BRG-005','Proyektor LCD',2,0,2,1),
('BRG-006','Layar Proyektor',1,0,1,1),
('BRG-007','Kabel Roll 10 Meter',5,1,5,1),
('BRG-008','Tenda Lipat 3x3',4,0,4,1),
('BRG-009','Tikar Lipat',10,2,10,1),
('BRG-010','Kursi Lipat',30,3,30,1),
('BRG-011','Meja Lipat',8,0,8,1),
('BRG-012','Bendera Merah Putih',4,0,4,1),
('BRG-013','Tiang Bendera Portable',2,0,2,1),
('BRG-014','Stopwatch',6,0,6,1),
('BRG-015','Pluit Wasit',12,0,12,1),
('BRG-016','Bola Voli',4,1,4,1),
('BRG-017','Bola Futsal',4,0,4,1),
('BRG-018','Kamera DSLR',1,0,1,1),
('BRG-019','Tripod Kamera',2,0,2,1),
('BRG-020','Megaphone / Toa',2,0,2,1),
('BRG-021','Lemari Arsip Sekretariat',2,0,2,0),
('BRG-022','Meja Sekretariat',3,0,3,0);
