package util;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

/** Tombol menu sidebar: ikon dan teks putih rata kiri; disorot saat aktif atau didekati kursor. */
public class TombolNav extends JToggleButton {
    private static final Color AKTIF = new Color(255, 255, 255, 50);
    private static final Color SOROT = new Color(255, 255, 255, 28);

    public TombolNav(String teks) {
        super(teks, new Ikon(teks));
        setFont(getFont().deriveFont(Font.BOLD));
        setForeground(Color.WHITE);
        setHorizontalAlignment(SwingConstants.LEFT);
        setIconTextGap(12);
        setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(super.getPreferredSize().width, 40);
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (isSelected() || getModel().isRollover()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isSelected() ? AKTIF : SOROT);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
