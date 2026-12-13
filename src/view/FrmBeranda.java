package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JFrame;

/** Jendela pertama aplikasi: Beranda publik. Tombol "Masuk" membuka halaman login. */
public class FrmBeranda extends JFrame {

    public FrmBeranda() {
        super("Inventaris OSIS - SMK Pertiwi Kuningan");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setExtendedState(MAXIMIZED_BOTH);
        getContentPane().add(new PanelLanding(this::masuk), BorderLayout.CENTER);
    }

    private void masuk() {
        new FrmLogin().setVisible(true);
        dispose();
    }
}
