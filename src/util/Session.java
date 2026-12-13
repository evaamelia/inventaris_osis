package util;

import model.Pengguna;

/** Menyimpan data pengguna yang sedang login (satu sesi per aplikasi). */
public class Session {
    private static Pengguna penggunaAktif;

    private Session() {}

    public static void mulai(Pengguna pengguna) {
        penggunaAktif = pengguna;
    }

    public static void akhiri() {
        penggunaAktif = null;
    }

    public static boolean isLogin() { return penggunaAktif != null; }
    public static Pengguna getPengguna() { return penggunaAktif; }

    public static String getIdPengguna() { return penggunaAktif == null ? null : penggunaAktif.getIdPengguna(); }
    public static String getNamaPengguna() { return penggunaAktif == null ? null : penggunaAktif.getNamaPengguna(); }
    public static String getNamaLengkap() { return penggunaAktif == null ? null : penggunaAktif.getNamaLengkap(); }
    public static String getKelas() { return penggunaAktif == null ? null : penggunaAktif.getKelas(); }
    public static String getPeran() { return penggunaAktif == null ? null : penggunaAktif.getPeran(); }

    public static boolean isAdmin() { return Pengguna.ADMIN.equals(getPeran()); }
    public static boolean isPetugas() { return Pengguna.PETUGAS.equals(getPeran()); }
    public static boolean isPeminjam() { return Pengguna.PEMINJAM.equals(getPeran()); }
}
