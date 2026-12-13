package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Beranda publik (sebelum login) untuk Admin, Petugas Piket, dan Peminjam. Sederhana:
 * nama sistem, Tentang Kami, Cara Meminjam, Alur Peminjaman, dan Kontak.
 */
public class PanelLanding extends JPanel {
    private final JScrollPane scroll;
    private final JPanel pembungkus = new JPanel(new GridBagLayout());
    private final JComponent bagianTentang = PanelBeranda.bagianTentang();
    private final JComponent bagianCara = PanelBeranda.bagianCara();
    private final JComponent bagianAlur = PanelBeranda.bagianAlur();
    private final JComponent bagianKontak = PanelBeranda.bagianKontak();

    public PanelLanding(Runnable aksiMasuk) {
        super(new BorderLayout());
        setBackground(PanelBeranda.LATAR);

        add(buatNavbar(aksiMasuk), BorderLayout.NORTH);

        JPanel isi = new JPanel(new GridBagLayout()) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(PanelBeranda.LEBAR, super.getPreferredSize().height);
            }
        };
        isi.setOpaque(false);
        isi.setBorder(BorderFactory.createEmptyBorder(40, 0, 44, 0));

        GridBagConstraints g = PanelBeranda.baris(0);
        g.fill = GridBagConstraints.HORIZONTAL;
        isi.add(buatJudul(), g);

        g = PanelBeranda.baris(1);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(36, 0, 0, 0);
        isi.add(PanelBeranda.tumpuk(30, bagianTentang, bagianCara, bagianAlur, bagianKontak), g);

        pembungkus.setBackground(PanelBeranda.LATAR);
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.NORTH;
        c.weightx = 1;
        c.weighty = 1;
        pembungkus.add(isi, c);

        scroll = new JScrollPane(pembungkus);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(PanelBeranda.LATAR);
        scroll.getVerticalScrollBar().setUnitIncrement(28);
        add(scroll, BorderLayout.CENTER);
    }

    // ------------------------------------------------------------------ bagian

    private JPanel buatNavbar(Runnable aksiMasuk) {
        JPanel bar = new JPanel(new BorderLayout(20, 0));
        bar.setBackground(PanelBeranda.BIRU);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0x3C5A85)),
                BorderFactory.createEmptyBorder(10, 36, 10, 36)));

        bar.add(PanelBeranda.teks("Inventaris OSIS", 18, true, Color.WHITE), BorderLayout.WEST);

        JPanel menu = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 4));
        menu.setOpaque(false);
        menu.add(tautan("Tentang Kami", bagianTentang));
        menu.add(tautan("Cara Meminjam", bagianCara));
        menu.add(tautan("Alur Peminjaman", bagianAlur));
        menu.add(tautan("Kontak", bagianKontak));
        bar.add(menu, BorderLayout.CENTER);

        TombolMasuk masuk = new TombolMasuk("Masuk");
        masuk.addActionListener(e -> aksiMasuk.run());
        bar.add(masuk, BorderLayout.EAST);
        return bar;
    }

    private JButton tautan(String teks, Component tujuan) {
        JButton b = new JButton(teks);
        b.setForeground(Color.WHITE);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> gulirKe(tujuan));
        return b;
    }

    /** Menggulir halaman ke bagian tertentu. */
    private void gulirKe(Component tujuan) {
        Rectangle r = SwingUtilities.convertRectangle(tujuan.getParent(), tujuan.getBounds(), pembungkus);
        scroll.getViewport().setViewPosition(new Point(0, Math.max(0, r.y - 16)));
    }

    private JPanel buatJudul() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 0;
        p.add(PanelBeranda.teks("Sistem Peminjaman Barang Inventaris OSIS", 38, true, PanelBeranda.GELAP), g);
        g.gridy = 1;
        g.insets = new Insets(6, 0, 0, 0);
        p.add(PanelBeranda.teks("SMK Pertiwi Kuningan", 20, false, PanelBeranda.BIRU), g);
        g.gridy = 2;
        g.insets = new Insets(10, 0, 0, 0);
        JLabel sub = PanelBeranda.teks(
                "Ajukan, setujui, dan kembalikan barang inventaris OSIS dengan rapi dalam satu tempat.",
                16, false, PanelBeranda.ABU);
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(sub, g);
        return p;
    }

    /** Tombol biru sederhana. */
    private static class TombolMasuk extends JButton {
        TombolMasuk(String teks) {
            super(teks);
            setForeground(PanelBeranda.BIRU);
            setFont(getFont().deriveFont(Font.BOLD));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(110, 38));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isPressed() ? PanelBeranda.BIRU_MUDA : Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
