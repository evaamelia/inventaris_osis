package model;

/** Entitas tabel barang. */
public class Barang {
    private String idBarang;
    private String namaBarang;
    private int jumlahBaik;
    private int jumlahRusak;
    private int stokTersedia;
    private boolean dapatDipinjam;

    public Barang() {}

    public Barang(String idBarang, String namaBarang, int jumlahBaik, int jumlahRusak,
                  int stokTersedia, boolean dapatDipinjam) {
        this.idBarang = idBarang;
        this.namaBarang = namaBarang;
        this.jumlahBaik = jumlahBaik;
        this.jumlahRusak = jumlahRusak;
        this.stokTersedia = stokTersedia;
        this.dapatDipinjam = dapatDipinjam;
    }

    public String getIdBarang() { return idBarang; }
    public void setIdBarang(String idBarang) { this.idBarang = idBarang; }
    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String namaBarang) { this.namaBarang = namaBarang; }
    public int getJumlahBaik() { return jumlahBaik; }
    public void setJumlahBaik(int jumlahBaik) { this.jumlahBaik = jumlahBaik; }
    public int getJumlahRusak() { return jumlahRusak; }
    public void setJumlahRusak(int jumlahRusak) { this.jumlahRusak = jumlahRusak; }
    public int getStokTersedia() { return stokTersedia; }
    public void setStokTersedia(int stokTersedia) { this.stokTersedia = stokTersedia; }
    public boolean isDapatDipinjam() { return dapatDipinjam; }
    public void setDapatDipinjam(boolean dapatDipinjam) { this.dapatDipinjam = dapatDipinjam; }

    /** Dipakai langsung oleh JComboBox. */
    @Override
    public String toString() { return namaBarang + " (stok: " + stokTersedia + ")"; }
}
