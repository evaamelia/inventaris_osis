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
import model.Peminjaman;
import model.PeminjamanDetail;

/**
 * Akses data peminjaman (master) dan peminjaman_detail.
 * Proses yang mengubah banyak tabel (ajukan, serahkan, pengembalian) memakai
 * setAutoCommit(false) + commit/rollback.
 */
public class PeminjamanDAO {

    private static final String SELECT_MASTER =
            "SELECT p.*, a.nama_lengkap AS nama_peminjam, a.kelas FROM peminjaman p "
            + "JOIN pengguna a ON a.id_pengguna = p.id_peminjam ";

    // ------------------------------------------------------------------ pemetaan

    private LocalDate tgl(Date d) { return d == null ? null : d.toLocalDate(); }

    private Peminjaman map(ResultSet rs) throws SQLException {
        Peminjaman p = new Peminjaman();
        p.setNoPeminjaman(rs.getString("no_peminjaman"));
        p.setTglPengajuan(tgl(rs.getDate("tgl_pengajuan")));
        p.setIdPeminjam(rs.getString("id_peminjam"));
        p.setIdPetugas(rs.getString("id_petugas"));
        p.setTglValidasi(tgl(rs.getDate("tgl_validasi")));
        p.setTglPinjam(tgl(rs.getDate("tgl_pinjam")));
        p.setTglRencanaKembali(tgl(rs.getDate("tgl_rencana_kembali")));
        p.setTglKembali(tgl(rs.getDate("tgl_kembali")));
        p.setStatus(rs.getString("status"));
        p.setKeperluan(rs.getString("keperluan"));
        p.setAlasanPenolakan(rs.getString("alasan_penolakan"));
        p.setSanksi(rs.getString("sanksi"));
        p.setDenda(rs.getInt("denda"));
        p.setNamaPeminjam(rs.getString("nama_peminjam"));
        p.setKelas(rs.getString("kelas"));
        return p;
    }

    private void rollbackDiam(Connection c) {
        try { if (c != null) c.rollback(); } catch (SQLException ignored) { }
    }

    // ------------------------------------------------------------------ pengajuan

    /** Membuat nomor berikutnya, format PMJ-2026-001 (urutan di-reset tiap tahun). */
    private String generateNo(Connection c) throws SQLException {
        String prefix = "PMJ-" + LocalDate.now().getYear() + "-";
        String sql = "SELECT MAX(CAST(SUBSTRING(no_peminjaman, ?) AS UNSIGNED)) FROM peminjaman "
                + "WHERE no_peminjaman LIKE ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, prefix.length() + 1);
            ps.setString(2, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                int n = rs.next() ? rs.getInt(1) : 0;
                return prefix + String.format("%03d", n + 1);
            }
        }
    }

    /**
     * Menyimpan pengajuan (master + detail) dalam satu transaksi dengan status Pending.
     * Stok belum dikurangi. Mengembalikan nomor peminjaman yang dibuat.
     */
    public String ajukan(Peminjaman p) throws SQLException {
        String insMaster = "INSERT INTO peminjaman (no_peminjaman, tgl_pengajuan, id_peminjam, tgl_pinjam, "
                + "tgl_rencana_kembali, keperluan, status) VALUES (?, ?, ?, ?, ?, ?, 'Pending')";
        String insDetail = "INSERT INTO peminjaman_detail (no_peminjaman, id_barang, jumlah) VALUES (?, ?, ?)";
        String cekStok = "SELECT nama_barang, stok_tersedia, dapat_dipinjam FROM barang WHERE id_barang = ?";

        if (p.getDaftarDetail().isEmpty()) throw new SQLException("Rincian barang masih kosong.");
        validasiTanggal(p);
        if (p.getKeperluan() == null || p.getKeperluan().trim().isEmpty() || p.getKeperluan().length() > 200) {
            throw new SQLException("Keperluan wajib diisi (maksimal 200 karakter).");
        }

        Connection c = null;
        try {
            c = Koneksi.getConnection();
            c.setAutoCommit(false);

            // Pengaman tambahan di sisi DAO: stok harus mencukupi dan barang boleh dipinjam
            try (PreparedStatement ps = c.prepareStatement(cekStok)) {
                for (PeminjamanDetail d : p.getDaftarDetail()) {
                    ps.setString(1, d.getIdBarang());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Barang " + d.getIdBarang() + " tidak ditemukan.");
                        if (rs.getInt("dapat_dipinjam") != 1)
                            throw new SQLException(rs.getString("nama_barang") + " adalah aset tetap dan tidak dapat dipinjam.");
                        if (d.getJumlah() <= 0 || d.getJumlah() > rs.getInt("stok_tersedia"))
                            throw new SQLException("Jumlah " + rs.getString("nama_barang")
                                    + " melebihi stok tersedia (" + rs.getInt("stok_tersedia") + ").");
                    }
                }
            }

            String no = generateNo(c);
            try (PreparedStatement ps = c.prepareStatement(insMaster)) {
                ps.setString(1, no);
                ps.setDate(2, Date.valueOf(LocalDate.now()));
                ps.setString(3, p.getIdPeminjam());
                ps.setDate(4, Date.valueOf(p.getTglPinjam()));
                ps.setDate(5, Date.valueOf(p.getTglRencanaKembali()));
                ps.setString(6, p.getKeperluan().trim());
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(insDetail)) {
                for (PeminjamanDetail d : p.getDaftarDetail()) {
                    ps.setString(1, no);
                    ps.setString(2, d.getIdBarang());
                    ps.setInt(3, d.getJumlah());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            c.commit();
            return no;
        } catch (SQLException e) {
            rollbackDiam(c);
            throw e;
        } finally {
            if (c != null) c.close();
        }
    }

    // ------------------------------------------------------------------ pembacaan

    public Peminjaman getByNo(String no) throws SQLException {
        String sql = SELECT_MASTER + "WHERE p.no_peminjaman = ?";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** Riwayat milik satu peminjam (untuk FrmRiwayatPinjaman). */
    public List<Peminjaman> getByPeminjam(String idPeminjam) throws SQLException {
        return daftar(SELECT_MASTER + "WHERE p.id_peminjam = ? ORDER BY p.tgl_pengajuan DESC, p.no_peminjaman DESC", idPeminjam);
    }

    /** Aturan tanggal: tidak boleh mundur, dan masa pinjam maksimal Peminjaman.MAKS_HARI_PINJAM hari. */
    private void validasiTanggal(Peminjaman p) throws SQLException {
        LocalDate pinjam = p.getTglPinjam();
        LocalDate kembali = p.getTglRencanaKembali();
        if (pinjam == null || kembali == null) {
            throw new SQLException("Tanggal pinjam dan rencana kembali wajib diisi.");
        }
        if (pinjam.isBefore(LocalDate.now())) {
            throw new SQLException("Tanggal pinjam tidak boleh sebelum hari ini.");
        }
        if (kembali.isBefore(pinjam)) {
            throw new SQLException("Tanggal rencana kembali tidak boleh sebelum tanggal pinjam.");
        }
        if (java.time.temporal.ChronoUnit.DAYS.between(pinjam, kembali) > Peminjaman.MAKS_HARI_PINJAM) {
            throw new SQLException("Masa peminjaman maksimal " + Peminjaman.MAKS_HARI_PINJAM + " hari.");
        }
    }

    /** Peminjaman yang masih berjalan milik satu peminjam (Pending, Disetujui, Dipinjam), lengkap dengan rincian. */
    public List<Peminjaman> getAktifByPeminjam(String idPeminjam) throws SQLException {
        List<Peminjaman> hasil = daftar(SELECT_MASTER + "WHERE p.id_peminjam = ? "
                + "AND p.status IN ('Pending', 'Disetujui', 'Dipinjam') "
                + "ORDER BY p.tgl_pengajuan DESC, p.no_peminjaman DESC", idPeminjam);
        for (Peminjaman p : hasil) p.setDaftarDetail(getDetail(p.getNoPeminjaman()));
        return hasil;
    }

    /** Peminjam membatalkan pengajuannya sendiri selama masih Pending (stok belum berkurang). */
    public boolean batalkan(String no, String idPeminjam) throws SQLException {
        String sql = "UPDATE peminjaman SET status = 'Dibatalkan' "
                + "WHERE no_peminjaman = ? AND id_peminjam = ? AND status = 'Pending'";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, no);
            ps.setString(2, idPeminjam);
            return ps.executeUpdate() > 0;
        }
    }

    /** Daftar berdasarkan status (Pending / Disetujui / Dipinjam / ...). */
    public List<Peminjaman> getByStatus(String status) throws SQLException {
        return daftar(SELECT_MASTER + "WHERE p.status = ? ORDER BY p.tgl_pengajuan, p.no_peminjaman", status);
    }

    private List<Peminjaman> daftar(String sql, String param) throws SQLException {
        List<Peminjaman> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(map(rs));
            }
        }
        return hasil;
    }

    /** Rincian barang suatu transaksi (nama barang ikut diambil lewat JOIN). */
    public List<PeminjamanDetail> getDetail(String no) throws SQLException {
        String sql = "SELECT d.*, b.nama_barang FROM peminjaman_detail d "
                + "JOIN barang b ON b.id_barang = d.id_barang WHERE d.no_peminjaman = ? ORDER BY d.id_detail";
        List<PeminjamanDetail> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PeminjamanDetail d = new PeminjamanDetail();
                    d.setIdDetail(rs.getInt("id_detail"));
                    d.setNoPeminjaman(rs.getString("no_peminjaman"));
                    d.setIdBarang(rs.getString("id_barang"));
                    d.setNamaBarang(rs.getString("nama_barang"));
                    d.setJumlah(rs.getInt("jumlah"));
                    d.setJumlahRusak(rs.getInt("jumlah_rusak"));
                    d.setCatatanKondisi(rs.getString("catatan_kondisi"));
                    hasil.add(d);
                }
            }
        }
        return hasil;
    }

    // ------------------------------------------------------------------ validasi (Admin)

    /** Setujui: Pending -> Disetujui, tgl_validasi = hari ini. Mengembalikan true jika berhasil. */
    public boolean setujui(String no) throws SQLException {
        String sql = "UPDATE peminjaman SET status = 'Disetujui', tgl_validasi = CURDATE() "
                + "WHERE no_peminjaman = ? AND status = 'Pending'";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, no);
            return ps.executeUpdate() > 0;
        }
    }

    /** Tolak: Pending -> Ditolak, tgl_validasi = hari ini, alasan penolakan disimpan. */
    public boolean tolak(String no, String alasan) throws SQLException {
        String sql = "UPDATE peminjaman SET status = 'Ditolak', tgl_validasi = CURDATE(), alasan_penolakan = ? "
                + "WHERE no_peminjaman = ? AND status = 'Pending'";
        try (Connection c = Koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, alasan);
            ps.setString(2, no);
            return ps.executeUpdate() > 0;
        }
    }

    // ------------------------------------------------------------------ serahkan barang (Petugas)

    /** Mengunci baris transaksi dan memastikan statusnya sesuai yang diharapkan. */
    private void kunciDanCekStatus(Connection c, String no, String statusHarus) throws SQLException {
        String sql = "SELECT status FROM peminjaman WHERE no_peminjaman = ? FOR UPDATE";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Transaksi " + no + " tidak ditemukan.");
                String status = rs.getString("status");
                if (!statusHarus.equals(status))
                    throw new SQLException("Transaksi " + no + " berstatus " + status
                            + ", seharusnya " + statusHarus + ".");
            }
        }
    }

    /**
     * Disetujui -> Dipinjam: isi id_petugas dan kurangi stok_tersedia seluruh barang
     * dalam satu transaksi database.
     */
    public void prosesBarangKeluar(String no, String idPetugas) throws SQLException {
        String selDetail = "SELECT id_barang, jumlah FROM peminjaman_detail WHERE no_peminjaman = ?";
        String updStok = "UPDATE barang SET stok_tersedia = stok_tersedia - ? "
                + "WHERE id_barang = ? AND stok_tersedia >= ?";
        String updMaster = "UPDATE peminjaman SET status = 'Dipinjam', id_petugas = ? WHERE no_peminjaman = ?";

        Connection c = null;
        try {
            c = Koneksi.getConnection();
            c.setAutoCommit(false);
            kunciDanCekStatus(c, no, Peminjaman.DISETUJUI);

            try (PreparedStatement sel = c.prepareStatement(selDetail);
                 PreparedStatement upd = c.prepareStatement(updStok)) {
                sel.setString(1, no);
                try (ResultSet rs = sel.executeQuery()) {
                    while (rs.next()) {
                        String idBarang = rs.getString("id_barang");
                        int jml = rs.getInt("jumlah");
                        upd.setInt(1, jml);
                        upd.setString(2, idBarang);
                        upd.setInt(3, jml);
                        if (upd.executeUpdate() == 0)
                            throw new SQLException("Stok " + idBarang + " tidak mencukupi untuk diproses.");
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement(updMaster)) {
                ps.setString(1, idPetugas);
                ps.setString(2, no);
                ps.executeUpdate();
            }
            c.commit();
        } catch (SQLException e) {
            rollbackDiam(c);
            throw e;
        } finally {
            if (c != null) c.close();
        }
    }

    // ------------------------------------------------------------------ pengembalian (Petugas)

    /**
     * Dipinjam -> Selesai. Untuk tiap rincian (jumlahRusak & catatanKondisi diisi petugas):
     *  - simpan jumlah_rusak dan catatan_kondisi di peminjaman_detail
     *  - stok_tersedia += (jumlah - rusak); jumlah_baik -= rusak; jumlah_rusak += rusak
     * lalu isi tgl_kembali = hari ini dan hitung denda keterlambatan. Seluruhnya satu transaksi.
     * Mengembalikan denda (Rupiah) yang disimpan.
     * Setelah selesai, panggil getByNo(no).isTerlambat() untuk notifikasi kedisiplinan.
     */
    public int konfirmasiPengembalian(String no, List<PeminjamanDetail> rincian, String sanksi)
            throws SQLException {
        String updDetail = "UPDATE peminjaman_detail SET jumlah_rusak = ?, catatan_kondisi = ? "
                + "WHERE id_detail = ? AND no_peminjaman = ?";
        String updBarang = "UPDATE barang SET stok_tersedia = stok_tersedia + ?, "
                + "jumlah_baik = jumlah_baik - ?, jumlah_rusak = jumlah_rusak + ? WHERE id_barang = ?";
        String updMaster = "UPDATE peminjaman SET status = 'Selesai', tgl_kembali = ?, sanksi = ?, "
                + "denda = ? WHERE no_peminjaman = ?";
        String selRencana = "SELECT tgl_rencana_kembali FROM peminjaman WHERE no_peminjaman = ?";

        Connection c = null;
        try {
            c = Koneksi.getConnection();
            c.setAutoCommit(false);
            kunciDanCekStatus(c, no, Peminjaman.DIPINJAM);

            try (PreparedStatement pd = c.prepareStatement(updDetail);
                 PreparedStatement pb = c.prepareStatement(updBarang)) {
                for (PeminjamanDetail d : rincian) {
                    int rusak = d.getJumlahRusak();
                    if (rusak < 0 || rusak > d.getJumlah())
                        throw new SQLException("Jumlah rusak " + d.getNamaBarang()
                                + " harus antara 0 dan " + d.getJumlah() + ".");

                    String catatan = d.getCatatanKondisi();
                    pd.setInt(1, rusak);
                    if (catatan == null || catatan.trim().isEmpty()) pd.setNull(2, java.sql.Types.VARCHAR);
                    else pd.setString(2, catatan.trim());
                    pd.setInt(3, d.getIdDetail());
                    pd.setString(4, no);
                    if (pd.executeUpdate() == 0)
                        throw new SQLException("Rincian " + d.getNamaBarang() + " tidak ditemukan pada transaksi ini.");

                    pb.setInt(1, d.getJumlah() - rusak);
                    pb.setInt(2, rusak);
                    pb.setInt(3, rusak);
                    pb.setString(4, d.getIdBarang());
                    pb.executeUpdate();
                }
            }
            LocalDate hariIni = LocalDate.now();
            int denda;
            try (PreparedStatement ps = c.prepareStatement(selRencana)) {
                ps.setString(1, no);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    denda = Peminjaman.hitungDenda(tgl(rs.getDate(1)), hariIni);
                }
            }
            try (PreparedStatement ps = c.prepareStatement(updMaster)) {
                ps.setDate(1, Date.valueOf(hariIni));
                if (sanksi == null || sanksi.trim().isEmpty()) ps.setNull(2, java.sql.Types.VARCHAR);
                else ps.setString(2, sanksi.trim());
                ps.setInt(3, denda);
                ps.setString(4, no);
                ps.executeUpdate();
            }
            c.commit();
            return denda;
        } catch (SQLException e) {
            rollbackDiam(c);
            throw e;
        } finally {
            if (c != null) c.close();
        }
    }
}
