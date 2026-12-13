package model;

/** Entitas tabel pengguna (mencakup data siswa untuk peran Peminjam). */
public class Pengguna {
    public static final String ADMIN = "Admin";
    public static final String PETUGAS = "Petugas Piket";
    public static final String PEMINJAM = "Peminjam";

    public static final String AKTIF = "Aktif";
    public static final String NONAKTIF = "Nonaktif";

    private String idPengguna;
    private String namaLengkap;
    private String namaPengguna; // username
    private String kataSandi;    // hash SHA-256 (64 karakter)
    private String peran;
    private String kelas;        // hanya untuk Peminjam, mis. "XI TKJ"; null untuk peran lain
    private String jabatan;      // untuk Admin/Petugas Piket, mis. "Pengurus OSIS"; null untuk Peminjam
    private String status = AKTIF;

    public Pengguna() {}

    public Pengguna(String idPengguna, String namaLengkap, String namaPengguna, String kataSandi,
                    String peran, String kelas, String status) {
        this.idPengguna = idPengguna;
        this.namaLengkap = namaLengkap;
        this.namaPengguna = namaPengguna;
        this.kataSandi = kataSandi;
        this.peran = peran;
        this.kelas = kelas;
        this.status = status;
    }

    public String getIdPengguna() { return idPengguna; }
    public void setIdPengguna(String idPengguna) { this.idPengguna = idPengguna; }
    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }
    public String getNamaPengguna() { return namaPengguna; }
    public void setNamaPengguna(String namaPengguna) { this.namaPengguna = namaPengguna; }
    public String getKataSandi() { return kataSandi; }
    public void setKataSandi(String kataSandi) { this.kataSandi = kataSandi; }
    public String getPeran() { return peran; }
    public void setPeran(String peran) { this.peran = peran; }
    public String getKelas() { return kelas; }
    public void setKelas(String kelas) { this.kelas = kelas; }
    public String getJabatan() { return jabatan; }
    public void setJabatan(String jabatan) { this.jabatan = jabatan; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isAktif() { return AKTIF.equals(status); }

    @Override
    public String toString() { return idPengguna + " - " + namaLengkap; }
}
