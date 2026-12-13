package dao;

import config.Koneksi;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.RiwayatBaris;

/** Query riwayat peminjaman (read-only). Semua query memakai PreparedStatement. */
public class RiwayatDAO {

    private static final String DASAR =
            "SELECT p.no_peminjaman, u.nama_lengkap AS nama_peminjam, u.kelas, b.nama_barang, "
            + "d.jumlah, d.jumlah_rusak, d.catatan_kondisi, p.keperluan, p.tgl_pengajuan, p.tgl_pinjam, "
            + "p.tgl_rencana_kembali, p.tgl_kembali, pt.nama_lengkap AS nama_petugas, p.status, "
            + "p.sanksi, p.denda, p.alasan_penolakan "
            + "FROM peminjaman p "
            + "JOIN pengguna u ON u.id_pengguna = p.id_peminjam "
            + "JOIN peminjaman_detail d ON d.no_peminjaman = p.no_peminjaman "
            + "JOIN barang b ON b.id_barang = d.id_barang "
            + "LEFT JOIN pengguna pt ON pt.id_pengguna = p.id_petugas ";
    private static final String URUTAN =
            " ORDER BY p.tgl_pengajuan DESC, p.no_peminjaman DESC, d.id_detail";

    private static LocalDate tgl(Date d) {
        return d == null ? null : d.toLocalDate();
    }

    private RiwayatBaris map(ResultSet rs) throws SQLException {
        RiwayatBaris r = new RiwayatBaris();
        r.setNoPeminjaman(rs.getString("no_peminjaman"));
        r.setNamaPeminjam(rs.getString("nama_peminjam"));
        r.setKelas(rs.getString("kelas"));
        r.setNamaBarang(rs.getString("nama_barang"));
        r.setJumlah(rs.getInt("jumlah"));
        r.setJumlahRusak(rs.getInt("jumlah_rusak"));
        r.setCatatanKondisi(rs.getString("catatan_kondisi"));
        r.setKeperluan(rs.getString("keperluan"));
        r.setTglPengajuan(tgl(rs.getDate("tgl_pengajuan")));
        r.setTglPinjam(tgl(rs.getDate("tgl_pinjam")));
        r.setTglRencanaKembali(tgl(rs.getDate("tgl_rencana_kembali")));
        r.setTglKembali(tgl(rs.getDate("tgl_kembali")));
        r.setNamaPetugas(rs.getString("nama_petugas"));
        r.setStatus(rs.getString("status"));
        r.setSanksi(rs.getString("sanksi"));
        r.setDenda(rs.getInt("denda"));
        r.setAlasanPenolakan(rs.getString("alasan_penolakan"));
        return r;
    }

    /**
     * Riwayat lengkap seluruh peminjaman (Admin dan Petugas Piket).
     * status null = semua status; hanyaSanksi true = hanya transaksi yang tercatat denda/sanksi atau barang rusak.
     */
    public List<RiwayatBaris> cariSemua(String keyword, String status, boolean hanyaSanksi) throws SQLException {
        String sql = DASAR + "WHERE (p.no_peminjaman LIKE ? OR u.nama_lengkap LIKE ? OR u.kelas LIKE ? "
                + "OR b.nama_barang LIKE ?)" + (status != null ? " AND p.status = ?" : "")
                + (hanyaSanksi ? " AND (p.sanksi IS NOT NULL OR p.denda > 0 OR d.jumlah_rusak > 0)" : "") + URUTAN;
        List<RiwayatBaris> hasil = new ArrayList<>();
        String kata = "%" + keyword + "%";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) ps.setString(i, kata);
            if (status != null) ps.setString(5, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(map(rs));
            }
        }
        return hasil;
    }

    /** Riwayat milik satu peminjam: transaksi yang sudah berakhir (Selesai, Ditolak, Dibatalkan). */
    public List<RiwayatBaris> riwayatPeminjam(String idPeminjam) throws SQLException {
        String sql = DASAR + "WHERE p.id_peminjam = ? AND p.status IN ('Selesai', 'Ditolak', 'Dibatalkan')" + URUTAN;
        List<RiwayatBaris> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, idPeminjam);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(map(rs));
            }
        }
        return hasil;
    }
}
