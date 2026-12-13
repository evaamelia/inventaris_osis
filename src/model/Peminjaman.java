package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Entitas tabel peminjaman (master) beserta daftar rincian (detail). */
public class Peminjaman {
    public static final String PENDING = "Pending";
    public static final String DISETUJUI = "Disetujui";
    public static final String DITOLAK = "Ditolak";
    public static final String DIBATALKAN = "Dibatalkan";

    /** Masa peminjaman maksimal (hari) dihitung dari tanggal pinjam. */
    public static final int MAKS_HARI_PINJAM = 3;
    /** Denda keterlambatan per hari (Rupiah), per transaksi. */
    public static final int DENDA_PER_HARI = 5000;

    /** Jumlah hari lewat dari rencana kembali; 0 bila tepat waktu. */
    public static long hariTerlambat(LocalDate rencana, LocalDate kembali) {
        if (rencana == null || kembali == null || !kembali.isAfter(rencana)) return 0;
        return java.time.temporal.ChronoUnit.DAYS.between(rencana, kembali);
    }

    public static int hitungDenda(LocalDate rencana, LocalDate kembali) {
        return (int) (hariTerlambat(rencana, kembali) * DENDA_PER_HARI);
    }

    public static final String DIPINJAM = "Dipinjam";
    public static final String SELESAI = "Selesai";

    private String noPeminjaman;
    private LocalDate tglPengajuan;
    private String idPeminjam;
    private String idPetugas;
    private LocalDate tglValidasi;
    private LocalDate tglPinjam;
    private LocalDate tglRencanaKembali;
    private LocalDate tglKembali;
    private String status = PENDING;
    private String keperluan = "-";
    private String alasanPenolakan;
    private String sanksi;
    private int denda;

    // Field bantu hasil JOIN
    private String namaPeminjam;
    private String kelas;

    private List<PeminjamanDetail> daftarDetail = new ArrayList<>();

    public Peminjaman() {}

    public String getNoPeminjaman() { return noPeminjaman; }
    public void setNoPeminjaman(String noPeminjaman) { this.noPeminjaman = noPeminjaman; }
    public LocalDate getTglPengajuan() { return tglPengajuan; }
    public void setTglPengajuan(LocalDate tglPengajuan) { this.tglPengajuan = tglPengajuan; }
    public String getIdPeminjam() { return idPeminjam; }
    public void setIdPeminjam(String idPeminjam) { this.idPeminjam = idPeminjam; }
    public String getIdPetugas() { return idPetugas; }
    public void setIdPetugas(String idPetugas) { this.idPetugas = idPetugas; }
    public LocalDate getTglValidasi() { return tglValidasi; }
    public void setTglValidasi(LocalDate tglValidasi) { this.tglValidasi = tglValidasi; }
    public LocalDate getTglPinjam() { return tglPinjam; }
    public void setTglPinjam(LocalDate tglPinjam) { this.tglPinjam = tglPinjam; }
    public LocalDate getTglRencanaKembali() { return tglRencanaKembali; }
    public void setTglRencanaKembali(LocalDate tglRencanaKembali) { this.tglRencanaKembali = tglRencanaKembali; }
    public LocalDate getTglKembali() { return tglKembali; }
    public void setTglKembali(LocalDate tglKembali) { this.tglKembali = tglKembali; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getKeperluan() { return keperluan; }
    public void setKeperluan(String keperluan) { this.keperluan = keperluan; }
    public String getAlasanPenolakan() { return alasanPenolakan; }
    public void setAlasanPenolakan(String alasanPenolakan) { this.alasanPenolakan = alasanPenolakan; }
    public String getSanksi() { return sanksi; }
    public void setSanksi(String sanksi) { this.sanksi = sanksi; }
    public int getDenda() { return denda; }
    public void setDenda(int denda) { this.denda = denda; }
    public String getNamaPeminjam() { return namaPeminjam; }
    public void setNamaPeminjam(String namaPeminjam) { this.namaPeminjam = namaPeminjam; }
    public String getKelas() { return kelas; }
    public void setKelas(String kelas) { this.kelas = kelas; }
    public List<PeminjamanDetail> getDaftarDetail() { return daftarDetail; }
    public void setDaftarDetail(List<PeminjamanDetail> daftarDetail) { this.daftarDetail = daftarDetail; }

    public void tambahDetail(PeminjamanDetail d) { daftarDetail.add(d); }

    /** Terlambat jika sudah dikembalikan setelah tanggal rencana. */
    public boolean isTerlambat() {
        return tglKembali != null && tglRencanaKembali != null && tglKembali.isAfter(tglRencanaKembali);
    }

    @Override
    public String toString() { return noPeminjaman + " - " + namaPeminjam; }
}
