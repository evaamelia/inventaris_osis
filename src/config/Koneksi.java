package config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Pengelola koneksi JDBC. Seluruh parameter dibaca dari db.properties
 * (tidak ada nilai yang di-hardcode).
 *
 * Pencarian db.properties:
 *  1. Folder kerja saat aplikasi dijalankan (root proyek / folder tempat .jar dijalankan)
 *  2. Folder tempat file .jar berada
 */
public class Koneksi {

    private static final String NAMA_FILE = "db.properties";
    private static Properties props;

    private Koneksi() {}

    private static File cariFileKonfigurasi() {
        File f = new File(System.getProperty("user.dir"), NAMA_FILE);
        if (f.exists()) return f;
        try {
            File lokasi = new File(Koneksi.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            File dir = lokasi.isFile() ? lokasi.getParentFile() : lokasi.getParentFile();
            File f2 = new File(dir, NAMA_FILE);
            if (f2.exists()) return f2;
            // fallback saat dijalankan dari folder bin/ : naik satu level ke root proyek
            if (dir != null && dir.getParentFile() != null) {
                File f3 = new File(dir.getParentFile(), NAMA_FILE);
                if (f3.exists()) return f3;
            }
        } catch (URISyntaxException | SecurityException ignored) {
        }
        return f; // dipakai untuk pesan error
    }

    private static synchronized Properties muatKonfigurasi() throws IOException {
        if (props == null) {
            File f = cariFileKonfigurasi();
            if (!f.exists()) {
                throw new IOException("File " + NAMA_FILE + " tidak ditemukan di: " + f.getAbsolutePath());
            }
            Properties p = new Properties();
            try (InputStream in = new FileInputStream(f)) {
                p.load(in);
            }
            props = p;
        }
        return props;
    }

    /** Membuat koneksi BARU setiap dipanggil. Pemanggil wajib menutupnya (try-with-resources). */
    public static Connection getConnection() throws SQLException {
        try {
            Properties p = muatKonfigurasi();
            String url = "jdbc:mysql://" + p.getProperty("db.host", "localhost")
                    + ":" + p.getProperty("db.port", "3306")
                    + "/" + p.getProperty("db.name")
                    + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
            return DriverManager.getConnection(url,
                    p.getProperty("db.user", "root"),
                    p.getProperty("db.password", ""));
        } catch (IOException e) {
            throw new SQLException("Gagal membaca konfigurasi database: " + e.getMessage(), e);
        }
    }

    /** Tes sederhana apakah koneksi berhasil dibuat. */
    public static boolean tesKoneksi() {
        try (Connection c = getConnection()) {
            return c != null && !c.isClosed();
        } catch (SQLException e) {
            System.err.println("Koneksi gagal: " + e.getMessage());
            return false;
        }
    }
}
