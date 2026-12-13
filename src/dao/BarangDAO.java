package dao;

import config.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Barang;

/** Akses data tabel barang. */
public class BarangDAO {

    private Barang map(ResultSet rs) throws SQLException {
        return new Barang(rs.getString("id_barang"), rs.getString("nama_barang"),
                rs.getInt("jumlah_baik"), rs.getInt("jumlah_rusak"),
                rs.getInt("stok_tersedia"), rs.getInt("dapat_dipinjam") == 1);
    }

    public List<Barang> getAll() throws SQLException {
        return cari("");
    }

    public List<Barang> cari(String keyword) throws SQLException {
        return query("SELECT * FROM barang WHERE nama_barang LIKE ? OR id_barang LIKE ? ORDER BY id_barang", keyword);
    }

    /** Barang yang boleh dipinjam dan stoknya masih ada (untuk FrmDaftarInventaris & FrmPengajuan). */
    public List<Barang> getTersedia(String keyword) throws SQLException {
        return query("SELECT * FROM barang WHERE dapat_dipinjam = 1 AND stok_tersedia > 0 "
                + "AND (nama_barang LIKE ? OR id_barang LIKE ?) ORDER BY nama_barang", keyword);
    }

    private List<Barang> query(String sql, String keyword) throws SQLException {
        List<Barang> hasil = new ArrayList<>();
        String k = "%" + keyword + "%";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k);
            ps.setString(2, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(map(rs));
            }
        }
        return hasil;
    }

    public Barang getById(String idBarang) throws SQLException {
        String sql = "SELECT * FROM barang WHERE id_barang = ?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idBarang);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Membuat ID berikutnya, format BRG-001. */
    public String generateId() throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTRING(id_barang, 5) AS UNSIGNED)) FROM barang";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int n = rs.next() ? rs.getInt(1) : 0;
            return String.format("BRG-%03d", n + 1);
        }
    }

    /** Barang baru: stok_tersedia = jumlah_baik. */
    public void tambah(Barang b) throws SQLException {
        String sql = "INSERT INTO barang (id_barang, nama_barang, jumlah_baik, jumlah_rusak, stok_tersedia, dapat_dipinjam) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getIdBarang());
            ps.setString(2, b.getNamaBarang());
            ps.setInt(3, b.getJumlahBaik());
            ps.setInt(4, b.getJumlahRusak());
            ps.setInt(5, b.getJumlahBaik());
            ps.setInt(6, b.isDapatDipinjam() ? 1 : 0);
            ps.executeUpdate();
        }
    }

    /**
     * Ubah data barang. Perubahan jumlah_baik otomatis menggeser stok_tersedia dengan selisih yang sama.
     * Ditolak jika jumlah_baik baru lebih kecil dari unit yang sedang dipinjam.
     */
    public void ubah(Barang b) throws SQLException {
        String cek = "SELECT jumlah_baik, stok_tersedia FROM barang WHERE id_barang = ? FOR UPDATE";
        String upd = "UPDATE barang SET nama_barang = ?, jumlah_rusak = ?, dapat_dipinjam = ?, "
                + "stok_tersedia = stok_tersedia + (? - jumlah_baik), jumlah_baik = ? WHERE id_barang = ?";
        try (Connection c = Koneksi.getConnection()) {
            try {
                c.setAutoCommit(false);
                int sedangDipinjam;
                try (PreparedStatement ps = c.prepareStatement(cek)) {
                    ps.setString(1, b.getIdBarang());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Barang tidak ditemukan.");
                        sedangDipinjam = rs.getInt("jumlah_baik") - rs.getInt("stok_tersedia");
                    }
                }
                if (b.getJumlahBaik() < sedangDipinjam) {
                    throw new SQLException("Jumlah baik tidak boleh kurang dari unit yang sedang dipinjam ("
                            + sedangDipinjam + ").");
                }
                try (PreparedStatement ps = c.prepareStatement(upd)) {
                    ps.setString(1, b.getNamaBarang());
                    ps.setInt(2, b.getJumlahRusak());
                    ps.setInt(3, b.isDapatDipinjam() ? 1 : 0);
                    ps.setInt(4, b.getJumlahBaik());
                    ps.setInt(5, b.getJumlahBaik());
                    ps.setString(6, b.getIdBarang());
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void hapus(String idBarang) throws SQLException {
        String sql = "DELETE FROM barang WHERE id_barang = ?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idBarang);
            ps.executeUpdate();
        }
    }
}
