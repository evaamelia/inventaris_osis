package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import util.UiUtil;

/** Menampilkan sebuah form sebagai jendela modal di tengah aplikasi. */
final class DialogForm {
    private JDialog dialog;

    /** Membuka modal; baru kembali setelah modal ditutup. */
    void buka(Component induk, String judul, JComponent isi) {
        Window pemilik = SwingUtilities.getWindowAncestor(induk);
        dialog = new JDialog(pemilik, judul, Dialog.ModalityType.APPLICATION_MODAL);
        UiUtil.tembus(isi);
        isi.setOpaque(true);
        isi.setBackground(Color.WHITE);
        JScrollPane sp = new JScrollPane(isi, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        dialog.setContentPane(sp);
        dialog.getRootPane().registerKeyboardAction(e -> tutup(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.pack();

        Dimension d = dialog.getSize();
        int maks = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().height - 60;
        // ruang tambahan untuk scrollbar bila form lebih tinggi dari layar
        if (d.height > maks) dialog.setSize(d.width + 20, maks);
        dialog.setLocationRelativeTo(pemilik);
        dialog.setVisible(true);
    }

    void tutup() {
        if (dialog != null) dialog.dispose();
    }
}
