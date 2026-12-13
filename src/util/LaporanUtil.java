package util;

import config.Koneksi;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.sql.Connection;
import java.util.Map;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;

/**
 * Pembuat laporan JasperReports. Template .jrxml dicari di folder reports/ (di samping
 * db.properties / file .jar); jika tidak ada, dicari di classpath (/reports/...).
 */
public class LaporanUtil {

    private LaporanUtil() {}

    /** Mengompilasi template lalu mengisinya dengan data dari database. */
    public static JasperPrint isi(String namaTemplate, Map<String, Object> parameter) throws Exception {
        JasperReport laporan = kompilasi(namaTemplate);
        try (Connection c = Koneksi.getConnection()) {
            return JasperFillManager.fillReport(laporan, parameter, c);
        }
    }

    private static JasperReport kompilasi(String namaTemplate) throws Exception {
        File f = PathUtil.cari("reports/" + namaTemplate);
        if (f != null) {
            try (InputStream in = new FileInputStream(f)) {
                return JasperCompileManager.compileReport(in);
            }
        }
        try (InputStream in = LaporanUtil.class.getResourceAsStream("/reports/" + namaTemplate)) {
            if (in != null) return JasperCompileManager.compileReport(in);
        }
        throw new FileNotFoundException("Template laporan reports/" + namaTemplate
                + " tidak ditemukan. Pastikan folder reports/ ada di samping db.properties.");
    }
}
