package dao;

import config.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Data ringkasan untuk dashboard Admin, Petugas Piket, dan Peminjam (hanya membaca). */
public class DashboardDAO {

    /** Angka-angka ringkasan. Satuan barang adalah unit. */
    public static class Ringkasan {
        public long total;
        public long tersedia;
        public long dipinjam;
        public long rusak;
        public int menunggu;   // transaksi berstatus Pending
        public int terlambat;  // transaksi Dipinjam yang melewati tanggal rencana kembali
    }

    /** Ringkasan tugas untuk Petugas Piket. */
    public static class RingkasanPetugas {
        public int siapDiserahkan;   // transaksi Disetujui, menunggu diserahkan
        public int sedangDipinjam;   // transaksi Dipinjam
        public int jatuhTempoHariIni;
        public int terlambat;
        public long stokTersedia;    // unit
    }

    /** Ringkasan peminjaman milik satu Peminjam. */
    public static class RingkasanPeminjam {
        public int menunggu;    // Pending
        public int disetujui;
        public int dipinjam;
        public int terlambat;   // Dipinjam yang lewat tanggal rencana kembali
        public int selesai;
        public int ditolak;
    }

    /** Satu baris peringkat barang yang paling sering dipinjam. */
    public static class Populer {
        public final String nama;
        public final int jumlah;

        public Populer(String nama, int jumlah) {
            this.nama = nama;
            this.jumlah = jumlah;
        }
    }

    public Ringkasan ringkasan() throws SQLException {
        String sqlStok = "SELECT COALESCE(SUM(stok_tersedia), 0), COALESCE(SUM(jumlah_baik - stok_tersedia), 0), "
                + "COALESCE(SUM(jumlah_rusak), 0) FROM barang";
        Ringkasan r = new Ringkasan();
        try (Connection c = Koneksi.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(sqlStok); ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    r.tersedia = rs.getLong(1);
                    r.dipinjam = rs.getLong(2);
                    r.rusak = rs.getLong(3);
                }
            }
            r.total = r.tersedia + r.dipinjam + r.rusak;
            r.menunggu = hitung(c, "SELECT COUNT(*) FROM peminjaman WHERE status = 'Pending'");
            r.terlambat = hitung(c, "SELECT COUNT(*) FROM peminjaman "
                    + "WHERE status = 'Dipinjam' AND tgl_rencana_kembali < CURDATE()");
        }
        return r;
    }

    /** Barang yang paling sering dipinjam (jumlah transaksi berstatus Dipinjam/Selesai). */
    public List<Populer> terpopuler(int batas) throws SQLException {
        String sql = "SELECT b.nama_barang, COUNT(*) AS frekuensi "
                + "FROM peminjaman_detail d "
                + "JOIN peminjaman p ON p.no_peminjaman = d.no_peminjaman "
                + "JOIN barang b ON b.id_barang = d.id_barang "
                + "WHERE p.status IN ('Dipinjam', 'Selesai') "
                + "GROUP BY b.id_barang, b.nama_barang "
                + "ORDER BY frekuensi DESC, b.nama_barang LIMIT ?";
        List<Populer> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(new Populer(rs.getString(1), rs.getInt(2)));
            }
        }
        return hasil;
    }

    /** Satu transaksi yang masih berjalan, untuk tabel di dashboard. */
    public static class Aktif {
        public String no;
        public String peminjam;
        public String barang;
        public java.time.LocalDate rencanaKembali;
        public java.time.LocalDate tglPinjam;
        public String status;
    }

    /** Transaksi Pending/Disetujui/Dipinjam; idPeminjam null = semua peminjam. */
    public List<Aktif> aktif(String idPeminjam, int batas) throws SQLException {
        String sql = "SELECT p.no_peminjaman, u.nama_lengkap, p.tgl_rencana_kembali, p.status, "
                + "(SELECT GROUP_CONCAT(CONCAT(b.nama_barang, ' (', d.jumlah, ')') SEPARATOR ', ') "
                + " FROM peminjaman_detail d JOIN barang b ON b.id_barang = d.id_barang "
                + " WHERE d.no_peminjaman = p.no_peminjaman) AS barang "
                + "FROM peminjaman p JOIN pengguna u ON u.id_pengguna = p.id_peminjam "
                + "WHERE p.status IN ('Pending', 'Disetujui', 'Dipinjam') "
                + (idPeminjam == null ? "" : "AND p.id_peminjam = ? ")
                + "ORDER BY p.tgl_rencana_kembali, p.no_peminjaman LIMIT ?";
        List<Aktif> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            if (idPeminjam != null) ps.setString(i++, idPeminjam);
            ps.setInt(i, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Aktif a = new Aktif();
                    a.no = rs.getString("no_peminjaman");
                    a.peminjam = rs.getString("nama_lengkap");
                    a.barang = rs.getString("barang");
                    a.rencanaKembali = rs.getDate("tgl_rencana_kembali").toLocalDate();
                    a.status = rs.getString("status");
                    hasil.add(a);
                }
            }
        }
        return hasil;
    }

    /** Transaksi terbaru milik satu peminjam, semua status. */
    public List<Aktif> aktivitas(String idPeminjam, int batas) throws SQLException {
        String sql = "SELECT u.nama_lengkap, p.tgl_pinjam, p.tgl_rencana_kembali, p.status, "
                + "(SELECT GROUP_CONCAT(b.nama_barang SEPARATOR ', ') FROM peminjaman_detail d "
                + " JOIN barang b ON b.id_barang = d.id_barang WHERE d.no_peminjaman = p.no_peminjaman) AS barang "
                + "FROM peminjaman p JOIN pengguna u ON u.id_pengguna = p.id_peminjam "
                + "WHERE p.id_peminjam = ? ORDER BY p.tgl_pengajuan DESC, p.no_peminjaman DESC LIMIT ?";
        List<Aktif> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idPeminjam);
            ps.setInt(2, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Aktif a = new Aktif();
                    a.peminjam = rs.getString("nama_lengkap");
                    a.barang = rs.getString("barang");
                    a.tglPinjam = rs.getDate("tgl_pinjam").toLocalDate();
                    a.rencanaKembali = rs.getDate("tgl_rencana_kembali").toLocalDate();
                    a.status = rs.getString("status");
                    hasil.add(a);
                }
            }
        }
        return hasil;
    }

    /** Jumlah seluruh denda keterlambatan yang tercatat. */
    public long totalDenda() throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            return hitung(c, "SELECT COALESCE(SUM(denda), 0) FROM peminjaman");
        }
    }

    private int hitung(Connection c, String sql) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public RingkasanPetugas ringkasanPetugas() throws SQLException {
        RingkasanPetugas r = new RingkasanPetugas();
        try (Connection c = Koneksi.getConnection()) {
            r.siapDiserahkan = hitung(c, "SELECT COUNT(*) FROM peminjaman WHERE status = 'Disetujui'");
            r.sedangDipinjam = hitung(c, "SELECT COUNT(*) FROM peminjaman WHERE status = 'Dipinjam'");
            r.jatuhTempoHariIni = hitung(c, "SELECT COUNT(*) FROM peminjaman "
                    + "WHERE status = 'Dipinjam' AND tgl_rencana_kembali = CURDATE()");
            r.terlambat = hitung(c, "SELECT COUNT(*) FROM peminjaman "
                    + "WHERE status = 'Dipinjam' AND tgl_rencana_kembali < CURDATE()");
            r.stokTersedia = hitung(c, "SELECT COALESCE(SUM(stok_tersedia), 0) FROM barang");
        }
        return r;
    }

    public RingkasanPeminjam ringkasanPeminjam(String idPeminjam) throws SQLException {
        RingkasanPeminjam r = new RingkasanPeminjam();
        String sqlStatus = "SELECT status, COUNT(*) FROM peminjaman WHERE id_peminjam = ? GROUP BY status";
        String sqlLambat = "SELECT COUNT(*) FROM peminjaman WHERE id_peminjam = ? "
                + "AND status = 'Dipinjam' AND tgl_rencana_kembali < CURDATE()";
        try (Connection c = Koneksi.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(sqlStatus)) {
                ps.setString(1, idPeminjam);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String st = rs.getString(1);
                        int n = rs.getInt(2);
                        if ("Pending".equals(st)) r.menunggu = n;
                        else if ("Disetujui".equals(st)) r.disetujui = n;
                        else if ("Dipinjam".equals(st)) r.dipinjam = n;
                        else if ("Selesai".equals(st)) r.selesai = n;
                        else if ("Ditolak".equals(st)) r.ditolak = n;
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement(sqlLambat)) {
                ps.setString(1, idPeminjam);
                try (ResultSet rs = ps.executeQuery()) {
                    r.terlambat = rs.next() ? rs.getInt(1) : 0;
                }
            }
        }
        return r;
    }

    /** Barang yang paling sering dipinjam oleh satu peminjam. */
    public List<Populer> terpopulerPeminjam(String idPeminjam, int batas) throws SQLException {
        String sql = "SELECT b.nama_barang, COUNT(*) AS frekuensi "
                + "FROM peminjaman_detail d "
                + "JOIN peminjaman p ON p.no_peminjaman = d.no_peminjaman "
                + "JOIN barang b ON b.id_barang = d.id_barang "
                + "WHERE p.id_peminjam = ? AND p.status IN ('Dipinjam', 'Selesai') "
                + "GROUP BY b.id_barang, b.nama_barang "
                + "ORDER BY frekuensi DESC, b.nama_barang LIMIT ?";
        List<Populer> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idPeminjam);
            ps.setInt(2, batas);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(new Populer(rs.getString(1), rs.getInt(2)));
            }
        }
        return hasil;
    }
}
