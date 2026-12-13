package dao;

import config.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Kelas;

/** Akses data tabel kelas (master). Semua query memakai PreparedStatement. */
public class KelasDAO {

    private static final String SELECT_DASAR =
            "SELECT k.id_kelas, k.tingkat, k.jurusan, "
            + "(SELECT COUNT(*) FROM pengguna p WHERE p.kelas = CONCAT(k.tingkat, ' ', k.jurusan)) AS jml "
            + "FROM kelas k ";
    private static final String URUTAN = "ORDER BY FIELD(k.tingkat, 'X', 'XI', 'XII'), k.jurusan";

    private Kelas map(ResultSet rs) throws SQLException {
        Kelas k = new Kelas(rs.getString("id_kelas"), rs.getString("tingkat"), rs.getString("jurusan"));
        k.setJumlahPengguna(rs.getInt("jml"));
        return k;
    }

    public List<Kelas> getAll() throws SQLException {
        return cari("");
    }

    public List<Kelas> cari(String keyword) throws SQLException {
        String sql = SELECT_DASAR
                + "WHERE CONCAT(k.tingkat, ' ', k.jurusan) LIKE ? OR k.id_kelas LIKE ? " + URUTAN;
        List<Kelas> hasil = new ArrayList<>();
        String kata = "%" + keyword + "%";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kata);
            ps.setString(2, kata);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(map(rs));
            }
        }
        return hasil;
    }

    /** Membuat ID berikutnya, format KLS-001. */
    public String generateId() throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTRING(id_kelas, 5) AS UNSIGNED)) FROM kelas";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int n = rs.next() ? rs.getInt(1) : 0;
            return String.format("KLS-%03d", n + 1);
        }
    }

    /** Apakah kombinasi tingkat + jurusan sudah ada (selain kelas dengan ID tertentu). */
    public boolean sudahAda(String tingkat, String jurusan, String kecualiId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM kelas WHERE tingkat = ? AND jurusan = ? AND id_kelas <> ?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tingkat);
            ps.setString(2, jurusan);
            ps.setString(3, kecualiId == null ? "" : kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void tambah(Kelas k) throws SQLException {
        String sql = "INSERT INTO kelas (id_kelas, tingkat, jurusan) VALUES (?, ?, ?)";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getIdKelas());
            ps.setString(2, k.getTingkat());
            ps.setString(3, k.getJurusan());
            ps.executeUpdate();
        }
    }

    /**
     * Ubah kelas. Nama kelas pada pengguna.kelas ikut diperbarui agar tetap sinkron;
     * kedua UPDATE berjalan dalam satu transaksi (commit/rollback).
     */
    public void ubah(Kelas k) throws SQLException {
        String selLama = "SELECT tingkat, jurusan FROM kelas WHERE id_kelas = ? FOR UPDATE";
        String updKelas = "UPDATE kelas SET tingkat = ?, jurusan = ? WHERE id_kelas = ?";
        String updPengguna = "UPDATE pengguna SET kelas = ? WHERE kelas = ?";

        Connection c = null;
        try {
            c = Koneksi.getConnection();
            c.setAutoCommit(false);
            String namaLama;
            try (PreparedStatement ps = c.prepareStatement(selLama)) {
                ps.setString(1, k.getIdKelas());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new SQLException("Kelas tidak ditemukan.");
                    namaLama = rs.getString("tingkat") + " " + rs.getString("jurusan");
                }
            }
            try (PreparedStatement ps = c.prepareStatement(updKelas)) {
                ps.setString(1, k.getTingkat());
                ps.setString(2, k.getJurusan());
                ps.setString(3, k.getIdKelas());
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(updPengguna)) {
                ps.setString(1, k.getNamaKelas());
                ps.setString(2, namaLama);
                ps.executeUpdate();
            }
            c.commit();
        } catch (SQLException e) {
            if (c != null) {
                try { c.rollback(); } catch (SQLException ignored) { }
            }
            throw e;
        } finally {
            if (c != null) c.close();
        }
    }

    /** Hapus kelas; ditolak bila masih dipakai oleh pengguna. */
    public void hapus(String idKelas) throws SQLException {
        String cek = "SELECT COUNT(*) FROM pengguna p JOIN kelas k "
                + "ON p.kelas = CONCAT(k.tingkat, ' ', k.jurusan) WHERE k.id_kelas = ?";
        String del = "DELETE FROM kelas WHERE id_kelas = ?";
        try (Connection c = Koneksi.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(cek)) {
                ps.setString(1, idKelas);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new SQLException("Kelas ini masih dipakai oleh " + rs.getInt(1)
                                + " pengguna sehingga tidak dapat dihapus.");
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement(del)) {
                ps.setString(1, idKelas);
                ps.executeUpdate();
            }
        }
    }
}
