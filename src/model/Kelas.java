package model;

/** Entitas tabel kelas (master): kombinasi tingkat dan jurusan, mis. "XI TKJ". */
public class Kelas {
    private String idKelas;
    private String tingkat;
    private String jurusan;
    private int jumlahPengguna; // hasil hitung, tidak disimpan di tabel kelas

    public Kelas() {}

    public Kelas(String idKelas, String tingkat, String jurusan) {
        this.idKelas = idKelas;
        this.tingkat = tingkat;
        this.jurusan = jurusan;
    }

    public String getIdKelas() { return idKelas; }
    public void setIdKelas(String idKelas) { this.idKelas = idKelas; }
    public String getTingkat() { return tingkat; }
    public void setTingkat(String tingkat) { this.tingkat = tingkat; }
    public String getJurusan() { return jurusan; }
    public void setJurusan(String jurusan) { this.jurusan = jurusan; }
    public int getJumlahPengguna() { return jumlahPengguna; }
    public void setJumlahPengguna(int jumlahPengguna) { this.jumlahPengguna = jumlahPengguna; }

    /** Nama kelas seperti yang disimpan pada kolom pengguna.kelas. */
    public String getNamaKelas() { return tingkat + " " + jurusan; }

    @Override
    public String toString() { return getNamaKelas(); }
}
