package util;

import java.io.File;
import java.net.URISyntaxException;

/**
 * Mencari file pendamping aplikasi (mis. folder reports/) secara relatif, sehingga tetap
 * ditemukan saat dijalankan dari VS Code maupun setelah dikemas menjadi .jar.
 * Urutan pencarian: folder kerja -> folder .jar -> satu tingkat di atas folder .jar/bin.
 */
public class PathUtil {

    private PathUtil() {}

    public static File cari(String pathRelatif) {
        File f = new File(System.getProperty("user.dir"), pathRelatif);
        if (f.exists()) return f;
        try {
            File lokasi = new File(PathUtil.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            File dir = lokasi.getParentFile();
            if (dir != null) {
                File f2 = new File(dir, pathRelatif);
                if (f2.exists()) return f2;
                if (dir.getParentFile() != null) {
                    File f3 = new File(dir.getParentFile(), pathRelatif);
                    if (f3.exists()) return f3;
                }
            }
        } catch (URISyntaxException | SecurityException ignored) {
            // abaikan, kembalikan null di bawah
        }
        return null;
    }
}
