package util;

import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;

/** Ikon garis sederhana untuk sidebar; warnanya mengikuti warna teks tombol. */
public class Ikon implements Icon {
    private final String menu;

    public Ikon(String menu) { this.menu = menu; }

    @Override public int getIconWidth() { return 18; }
    @Override public int getIconHeight() { return 18; }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x, y);
        g2.setColor(c.getForeground());
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (menu) {
            case "Dashboard": // rumah
                g2.drawPolyline(new int[] {2, 9, 16}, new int[] {8, 2, 8}, 3);
                g2.drawPolyline(new int[] {4, 4, 14, 14}, new int[] {7, 16, 16, 7}, 4);
                g2.drawRect(7, 11, 4, 5);
                break;
            case "Data Barang":
            case "Daftar Inventaris":
            case "Ajukan Peminjaman": // kotak
                g2.drawPolygon(new int[] {9, 16, 16, 9, 2, 2}, new int[] {1, 5, 13, 17, 13, 5}, 6);
                g2.drawPolyline(new int[] {2, 9, 16}, new int[] {5, 9, 5}, 3);
                g2.drawLine(9, 9, 9, 17);
                break;
            case "Data Kelas": // petak
                for (int i = 0; i < 4; i++) g2.drawRoundRect(2 + (i % 2) * 8, 2 + (i / 2) * 8, 6, 6, 2, 2);
                break;
            case "Data Pengguna": // orang
                g2.drawOval(4, 2, 7, 7);
                g2.drawArc(1, 11, 13, 11, 0, 180);
                g2.drawArc(10, 3, 6, 6, -80, 160);
                g2.drawArc(9, 11, 8, 11, 0, 80);
                break;
            case "Validasi Pengajuan": // centang
                g2.drawOval(1, 1, 16, 16);
                g2.drawPolyline(new int[] {5, 8, 13}, new int[] {9, 12, 6}, 3);
                break;
            case "Serahkan": // kirim
                g2.drawLine(2, 9, 15, 9);
                g2.drawPolyline(new int[] {10, 15, 10}, new int[] {4, 9, 14}, 3);
                break;
            case "Pengembalian": // putar balik
                g2.drawArc(2, 2, 14, 14, 160, -300);
                g2.drawPolyline(new int[] {2, 3, 8}, new int[] {2, 7, 6}, 3);
                break;
            case "Riwayat":
            case "Riwayat Peminjaman": // jam
                g2.drawOval(1, 1, 16, 16);
                g2.drawPolyline(new int[] {9, 9, 12}, new int[] {5, 9, 11}, 3);
                break;
            case "Keluar":
                g2.drawPolyline(new int[] {7, 2, 2, 7}, new int[] {2, 2, 16, 16}, 4);
                g2.drawLine(7, 9, 16, 9);
                g2.drawPolyline(new int[] {12, 16, 12}, new int[] {5, 9, 13}, 3);
                break;
            default: // dokumen
                g2.drawPolygon(new int[] {3, 11, 15, 15, 3}, new int[] {1, 1, 5, 17, 17}, 5);
                g2.drawLine(6, 8, 12, 8);
                g2.drawLine(6, 12, 12, 12);
        }
        g2.dispose();
    }
}
