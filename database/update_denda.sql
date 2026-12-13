-- Jalankan SATU KALI pada database lama agar data yang sudah ada tidak hilang.
-- (Instalasi baru cukup mengimpor inventaris_osis.sql.)
USE inventaris_osis;

ALTER TABLE peminjaman
  ADD COLUMN IF NOT EXISTS denda INT NOT NULL DEFAULT 0
  COMMENT 'Denda keterlambatan (Rp), otomatis Rp5.000 per hari' AFTER sanksi;

-- OPSIONAL: hitung denda untuk transaksi lama yang dulu terlambat.
-- Hapus tanda "--" pada tiga baris di bawah bila memang ingin diberlakukan surut.
-- UPDATE peminjaman
--    SET denda = DATEDIFF(tgl_kembali, tgl_rencana_kembali) * 5000
--  WHERE status = 'Selesai' AND tgl_kembali > tgl_rencana_kembali;
