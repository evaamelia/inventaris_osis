import java.awt.Font;
import java.util.Collections;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import util.UiUtil;
import view.FrmBeranda;

/** Titik masuk aplikasi: menampilkan Beranda (sebelum login). */
public class App {
    /** Penambah ukuran font seluruh komponen (poin). Ubah angka ini bila ingin lebih besar/kecil. */
    private static final float TAMBAH_FONT = 2f;

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // gunakan tampilan bawaan Swing
        }
        perbesarFont(TAMBAH_FONT);
        samakanLatar();
        SwingUtilities.invokeLater(() -> new FrmBeranda().setVisible(true));
    }

    /** Memperbesar semua font bawaan Swing; harus dipanggil sebelum komponen dibuat. */
    private static void perbesarFont(float tambah) {
        for (Object kunci : Collections.list(UIManager.getDefaults().keys())) {
            Object nilai = UIManager.get(kunci);
            if (nilai instanceof Font) {
                Font f = (Font) nilai;
                UIManager.put(kunci, new FontUIResource(f.deriveFont(f.getSize2D() + tambah)));
            }
        }
    }

    /** Menyeragamkan warna latar (abu-abu) pada panel dan komponen dasar di seluruh halaman. */
    private static void samakanLatar() {
        ColorUIResource abu = new ColorUIResource(UiUtil.WARNA_LATAR);
        String[] kunci = {"Panel.background", "OptionPane.background", "CheckBox.background",
            "RadioButton.background", "SplitPane.background", "DesktopPane.background",
            "ScrollPane.background", "TabbedPane.background"};
        for (String k : kunci) {
            UIManager.put(k, abu);
        }
    }
}
