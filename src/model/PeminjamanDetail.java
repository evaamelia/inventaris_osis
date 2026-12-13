package model;

/** Entitas tabel peminjaman_detail. */
public class PeminjamanDetail {
    private int idDetail;
    private String noPeminjaman;
    private String idBarang;
    private int jumlah;
    private int jumlahRusak;
    private String catatanKondisi;

    // Field bantu hasil JOIN (tidak ada di tabel peminjaman_detail)
    private String namaBarang;

    public PeminjamanDetail() {}

    public PeminjamanDetail(String idBarang, String namaBarang, int jumlah) {
        this.idBarang = idBarang;
        this.namaBarang = namaBarang;
        this.jumlah = jumlah;
    }

    public int getIdDetail() { return idDetail; }
    public void setIdDetail(int idDetail) { this.idDetail = idDetail; }
    public String getNoPeminjaman() { return noPeminjaman; }
    public void setNoPeminjaman(String noPeminjaman) { this.noPeminjaman = noPeminjaman; }
    public String getIdBarang() { return idBarang; }
    public void setIdBarang(String idBarang) { this.idBarang = idBarang; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }
    public int getJumlahRusak() { return jumlahRusak; }
    public void setJumlahRusak(int jumlahRusak) { this.jumlahRusak = jumlahRusak; }
    public String getCatatanKondisi() { return catatanKondisi; }
    public void setCatatanKondisi(String catatanKondisi) { this.catatanKondisi = catatanKondisi; }
    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String namaBarang) { this.namaBarang = namaBarang; }
}
