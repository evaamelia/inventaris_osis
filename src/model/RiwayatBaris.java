package model;

import java.time.LocalDate;

/** Satu baris riwayat: satu barang pada satu transaksi peminjaman (hasil gabungan beberapa tabel). */
public class RiwayatBaris {
    private String noPeminjaman;
    private String namaPeminjam;
    private String kelas;
    private String namaBarang;
    private int jumlah;
    private int jumlahRusak;
    private String catatanKondisi;
    private LocalDate tglPengajuan;
    private LocalDate tglPinjam;
    private LocalDate tglRencanaKembali;
    private LocalDate tglKembali;
    private String namaPetugas;
    private String status;
    private String keperluan;
    private String sanksi;
    private int denda;
    private String alasanPenolakan;

    public String getNoPeminjaman() { return noPeminjaman; }
    public void setNoPeminjaman(String v) { this.noPeminjaman = v; }
    public String getNamaPeminjam() { return namaPeminjam; }
    public void setNamaPeminjam(String v) { this.namaPeminjam = v; }
    public String getKelas() { return kelas; }
    public void setKelas(String v) { this.kelas = v; }
    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String v) { this.namaBarang = v; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int v) { this.jumlah = v; }
    public int getJumlahRusak() { return jumlahRusak; }
    public void setJumlahRusak(int v) { this.jumlahRusak = v; }
    public String getCatatanKondisi() { return catatanKondisi; }
    public void setCatatanKondisi(String v) { this.catatanKondisi = v; }
    public LocalDate getTglPengajuan() { return tglPengajuan; }
    public void setTglPengajuan(LocalDate v) { this.tglPengajuan = v; }
    public LocalDate getTglPinjam() { return tglPinjam; }
    public void setTglPinjam(LocalDate v) { this.tglPinjam = v; }
    public LocalDate getTglRencanaKembali() { return tglRencanaKembali; }
    public void setTglRencanaKembali(LocalDate v) { this.tglRencanaKembali = v; }
    public LocalDate getTglKembali() { return tglKembali; }
    public void setTglKembali(LocalDate v) { this.tglKembali = v; }
    public String getNamaPetugas() { return namaPetugas; }
    public void setNamaPetugas(String v) { this.namaPetugas = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }
    public String getKeperluan() { return keperluan; }
    public void setKeperluan(String v) { this.keperluan = v; }
    public String getSanksi() { return sanksi; }
    public void setSanksi(String v) { this.sanksi = v; }
    public int getDenda() { return denda; }
    public void setDenda(int v) { this.denda = v; }
    public String getAlasanPenolakan() { return alasanPenolakan; }
    public void setAlasanPenolakan(String v) { this.alasanPenolakan = v; }

    /** Kondisi barang saat dikembalikan; hanya bermakna untuk transaksi Selesai. */
    public String getKondisi() {
        if (!Peminjaman.SELESAI.equals(status)) return "-";
        if (jumlahRusak <= 0) return "Baik";
        if (jumlahRusak >= jumlah) return "Rusak";
        return "Rusak " + jumlahRusak + " dari " + jumlah + " unit";
    }
}
