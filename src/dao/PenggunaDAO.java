package dao;

import config.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Pengguna;
import util.HashUtil;

/** Akses data tabel pengguna. Kata sandi selalu di-hash SHA-256 di sini. */
public class PenggunaDAO {

    private Pengguna map(ResultSet rs) throws SQLException {
        Pengguna p = new Pengguna(rs.getString("id_pengguna"), rs.getString("nama_lengkap"),
                rs.getString("nama_pengguna"), rs.getString("kata_sandi"), rs.getString("peran"),
                rs.getString("kelas"), rs.getString("status"));
        p.setJabatan(rs.getString("jabatan"));
        return p;
    }

    /**
     * Verifikasi login. Mengembalikan Pengguna jika nama pengguna dan kata sandi cocok (apa pun
     * statusnya, pemanggil memeriksa isAktif()), atau null jika tidak cocok.
     */
    public Pengguna login(String namaPengguna, String kataSandiPlain) throws SQLException {
        String sql = "SELECT * FROM pengguna WHERE nama_pengguna = ? AND kata_sandi = ?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, namaPengguna);
            ps.setString(2, HashUtil.sha256(kataSandiPlain));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<Pengguna> getAll() throws SQLException {
        return cari("");
    }

    public List<Pengguna> cari(String keyword) throws SQLException {
        String sql = "SELECT * FROM pengguna WHERE nama_lengkap LIKE ? OR nama_pengguna LIKE ? "
                + "OR peran LIKE ? OR kelas LIKE ? OR jabatan LIKE ? OR status LIKE ? "
                + "ORDER BY peran, kelas, nama_lengkap";
        List<Pengguna> hasil = new ArrayList<>();
        String k = "%" + keyword + "%";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 1; i <= 6; i++) ps.setString(i, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(map(rs));
            }
        }
        return hasil;
    }

    /** Membuat ID berikutnya, format USR-001. */
    public String generateId() throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTRING(id_pengguna, 5) AS UNSIGNED)) FROM pengguna";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int n = rs.next() ? rs.getInt(1) : 0;
            return String.format("USR-%03d", n + 1);
        }
    }

    public boolean namaSudahDipakai(String namaPengguna, String kecualiId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pengguna WHERE nama_pengguna = ? AND id_pengguna <> ?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, namaPengguna);
            ps.setString(2, kecualiId == null ? "" : kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /** Mengisi parameter teks opsional (kelas/jabatan): kosong disimpan sebagai NULL. */
    private void isiOpsional(PreparedStatement ps, int idx, String nilai) throws SQLException {
        if (nilai == null || nilai.trim().isEmpty()) ps.setNull(idx, Types.VARCHAR);
        else ps.setString(idx, nilai.trim());
    }

    public void tambah(Pengguna p, String kataSandiPlain) throws SQLException {
        String sql = "INSERT INTO pengguna (id_pengguna, nama_lengkap, nama_pengguna, kata_sandi, peran, kelas, jabatan, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getIdPengguna());
            ps.setString(2, p.getNamaLengkap());
            ps.setString(3, p.getNamaPengguna());
            ps.setString(4, HashUtil.sha256(kataSandiPlain));
            ps.setString(5, p.getPeran());
            isiOpsional(ps, 6, p.getKelas());
            isiOpsional(ps, 7, p.getJabatan());
            ps.setString(8, p.getStatus());
            ps.executeUpdate();
        }
    }

    /** Jika kataSandiPlain kosong/null, kata sandi lama dipertahankan. */
    public void ubah(Pengguna p, String kataSandiPlain) throws SQLException {
        boolean gantiSandi = kataSandiPlain != null && !kataSandiPlain.isEmpty();
        String sql = "UPDATE pengguna SET nama_lengkap = ?, nama_pengguna = ?, peran = ?, kelas = ?, jabatan = ?, status = ?"
                + (gantiSandi ? ", kata_sandi = ?" : "") + " WHERE id_pengguna = ?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNamaLengkap());
            ps.setString(2, p.getNamaPengguna());
            ps.setString(3, p.getPeran());
            isiOpsional(ps, 4, p.getKelas());
            isiOpsional(ps, 5, p.getJabatan());
            ps.setString(6, p.getStatus());
            int idx = 7;
            if (gantiSandi) ps.setString(idx++, HashUtil.sha256(kataSandiPlain));
            ps.setString(idx, p.getIdPengguna());
            ps.executeUpdate();
        }
    }

    public void hapus(String idPengguna) throws SQLException {
        String sql = "DELETE FROM pengguna WHERE id_pengguna = ?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idPengguna);
            ps.executeUpdate();
        }
    }
}