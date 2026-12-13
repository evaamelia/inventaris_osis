package util;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;

/** Tombol aksi utama berwarna biru (putih saat aktif, pudar saat nonaktif). */
public class TombolBiru extends JButton {
    private static final Color BIRU = new Color(0x1F3A5F);
    private static final Color BIRU_SOROT = new Color(0x2C5088);
    private static final Color BIRU_TEKAN = new Color(0x15294A);
    private static final Color NONAKTIF = new Color(0xC9D1DE);

    public TombolBiru(String teks) {
        super(teks);
        setForeground(Color.WHITE);
        setFont(getFont().deriveFont(Font.BOLD));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width + 20, Math.max(d.height + 8, 36));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color isi;
        if (!isEnabled()) isi = NONAKTIF;
        else if (getModel().isPressed()) isi = BIRU_TEKAN;
        else if (getModel().isRollover()) isi = BIRU_SOROT;
        else isi = BIRU;
        g2.setColor(isi);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        g2.dispose();
        super.paintComponent(g);
    }
}
