package view;

import dao.DashboardDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.Scrollable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Peminjaman;
import util.Kartu;
import util.UiUtil;

/** Dashboard Peminjam: sapaan, peringatan keterlambatan, empat kartu angka, dan aktivitas terbaru. */
class DashboardPeminjam extends JPanel {
    private static final Color LATAR = new Color(0xF4F7FD);
    private static final Color NAVY = new Color(0x0F2A5E);
    private static final Color ABU = new Color(0x64748B);

    private final DashboardDAO dao = new DashboardDAO();
    private final String idPeminjam;
    private final String nama;
    private final JLabel lblTanggal = PanelBeranda.teks(" ", 14, false, ABU);
    private final JPanel pita = new JPanel();
    private final JLabel[] angka = new JLabel[4];
    private final DefaultTableModel model = UiUtil.modelTabel("NO", "PEMINJAM", "BARANG", "TGL PINJAM", "STATUS");
    private final JTable tabel = UiUtil.tabel(model);
    private final JLabel lblKosong = PanelBeranda.teks(" ", 14, false, ABU);

    DashboardPeminjam(String nama, String idPeminjam) {
        super(new BorderLayout());
        this.nama = nama;
        this.idPeminjam = idPeminjam;

        Isi isi = new Isi();
        isi.setBackground(LATAR);
        isi.setBorder(BorderFactory.createEmptyBorder(24, 26, 26, 26));
        pita.setLayout(new BoxLayout(pita, BoxLayout.Y_AXIS));
        pita.setOpaque(false);

        tambah(isi, 0, buatJudul(), 0);
        tambah(isi, 1, pita, 14);
        tambah(isi, 2, buatKartu(), 10);
        tambah(isi, 3, buatAktivitas(), 16);
        GridBagConstraints g = PanelBeranda.baris(4);
        g.weighty = 1;
        isi.add(new JLabel(), g);

        JScrollPane sp = new JScrollPane(isi);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getVerticalScrollBar().setUnitIncrement(24);
        add(sp);
        muat();
    }

    private static void tambah(JPanel induk, int baris, Component c, int jarakAtas) {
        GridBagConstraints g = PanelBeranda.baris(baris);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(jarakAtas, 0, 0, 0);
        induk.add(c, g);
    }

    private JPanel buatJudul() {
        JPanel kiri = new JPanel(new GridLayout(2, 1, 0, 2));
        kiri.setOpaque(false);
        kiri.add(PanelBeranda.teks("Selamat datang, " + nama.trim().split(" ")[0] + "!", 26, true, NAVY));
        kiri.add(PanelBeranda.teks("Ringkasan inventaris dan peminjaman OSIS", 14, false, ABU));
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(kiri, BorderLayout.WEST);
        lblTanggal.setVerticalAlignment(JLabel.BOTTOM);
        p.add(lblTanggal, BorderLayout.EAST);
        return p;
    }

    private JPanel buatKartu() {
        String[] judul = {"Barang Tersedia", "Pengajuan Aktif", "Sedang Dipinjam", "Riwayat"};
        Color[] titik = {new Color(0x16A34A), new Color(0xD97706), new Color(0x2563EB), new Color(0x2563EB)};
        JPanel baris = new JPanel(new GridLayout(1, 4, 16, 0));
        baris.setOpaque(false);
        for (int i = 0; i < 4; i++) {
            Kartu k = new Kartu(new GridBagLayout());
            k.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 14));
            JLabel l = PanelBeranda.teks(judul[i], 13, false, ABU);
            l.setIcon(new Titik(titik[i]));
            l.setIconTextGap(8);
            k.add(l, PanelBeranda.baris(0));
            angka[i] = PanelBeranda.teks("0", 30, true, NAVY);
            GridBagConstraints g = PanelBeranda.baris(1);
            g.insets = new Insets(8, 0, 0, 0);
            k.add(angka[i], g);
            baris.add(k);
        }
        return baris;
    }

    private JPanel buatAktivitas() {
        tabel.setRowSelectionAllowed(false);
        tabel.setFocusable(false);
        DefaultTableCellRenderer kepala = new DefaultTableCellRenderer();
        kepala.setBackground(Color.WHITE);
        kepala.setForeground(ABU);
        kepala.setFont(tabel.getFont().deriveFont(Font.BOLD, 11f));
        kepala.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xE9EDF3)),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        tabel.getTableHeader().setDefaultRenderer(kepala);
        for (int i = 0; i < tabel.getColumnCount(); i++) {
            tabel.getColumnModel().getColumn(i).setHeaderRenderer(kepala);
        }
        tabel.getColumnModel().getColumn(4).setCellRenderer(new Lencana());

        JScrollPane sp = new JScrollPane(tabel);
        sp.setPreferredSize(new Dimension(100, 40 + 6 * 37 + 22));
        sp.setMinimumSize(sp.getPreferredSize());
        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.add(sp, BorderLayout.CENTER);
        isi.add(lblKosong, BorderLayout.SOUTH);
        JPanel kartu = UiUtil.kartu("Aktivitas Terbaru", isi);
        sp.setBorder(BorderFactory.createEmptyBorder());
        return kartu;
    }

    /** Mengambil data terbaru dari database. */
    void muat() {
        lblTanggal.setText(LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID"))));
        pita.removeAll();
        model.setRowCount(0);
        try {
            DashboardDAO.RingkasanPeminjam r = dao.ringkasanPeminjam(idPeminjam);
            long tersedia = dao.ringkasanPetugas().stokTersedia;
            long[] n = {tersedia, r.menunggu + r.disetujui, r.dipinjam, r.selesai + r.ditolak};
            for (int i = 0; i < 4; i++) angka[i].setText(String.valueOf(n[i]));

            for (DashboardDAO.Aktif a : dao.aktif(idPeminjam, 50)) {
                long hari = "Dipinjam".equals(a.status)
                        ? Peminjaman.hariTerlambat(a.rencanaKembali, LocalDate.now()) : 0;
                if (hari > 0) {
                    pesan(true, a.barang + " terlambat " + hari + " hari.", "Denda "
                            + UiUtil.rupiah(hari * Peminjaman.DENDA_PER_HARI)
                            + ". Segera kembalikan ke petugas piket.");
                } else if ("Disetujui".equals(a.status)) {
                    pesan(false, a.barang + " sudah disetujui.", "Ambil barang di petugas piket.");
                }
            }

            int no = 1;
            for (DashboardDAO.Aktif a : dao.aktivitas(idPeminjam, 6)) {
                boolean lambat = "Dipinjam".equals(a.status)
                        && Peminjaman.hariTerlambat(a.rencanaKembali, LocalDate.now()) > 0;
                model.addRow(new Object[] {no++, a.peminjam, a.barang, UiUtil.tgl(a.tglPinjam),
                    lambat ? "Terlambat" : a.status});
            }
            lblKosong.setText(model.getRowCount() == 0 ? "Belum ada aktivitas peminjaman." : " ");
        } catch (SQLException e) {
            for (JLabel l : angka) l.setText("-");
            pesan(true, "Data belum dapat dimuat.", UiUtil.pesanDb(e).replace('\n', ' '));
        }
        pita.revalidate();
        pita.repaint();
    }

    private void pesan(boolean merah, String tebal, String biasa) {
        if (pita.getComponentCount() > 0) pita.add(Box.createVerticalStrut(8));
        final Color latar = new Color(merah ? 0xFDECEC : 0xE8F0FE);
        final Color garis = new Color(merah ? 0xE58A8A : 0xB9CDF5);
        JPanel p = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(latar);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.setColor(garis);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        p.add(new PanelBeranda.Lencana(merah ? "x" : "i", 22, new Color(merah ? 0xDC2626 : 0x2563EB),
                Color.WHITE), BorderLayout.WEST);
        // JTextArea/HTML tidak dipakai agar tinggi pita tetap; teks panjang tampil lewat tooltip.
        JLabel l = new JLabel("<html><nobr><b>" + aman(tebal) + "</b> " + aman(biasa) + "</nobr></html>");
        l.setForeground(new Color(merah ? 0xB42318 : 0x1F3A5F));
        l.setToolTipText(tebal + " " + biasa);
        l.setMinimumSize(new Dimension(10, 20));
        p.add(l, BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        p.setPreferredSize(new Dimension(100, 48));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        pita.add(p);
    }

    private static String aman(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Status berbentuk lencana bulat. */
    private static class Lencana extends DefaultTableCellRenderer {
        private Color latar = Color.WHITE;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean pilih, boolean fokus,
                int baris, int kolom) {
            super.getTableCellRendererComponent(t, v, false, false, baris, kolom);
            String s = String.valueOf(v);
            int[] w = s.equals("Terlambat") || s.equals("Ditolak") ? new int[] {0xFDE8E8, 0xB42318}
                    : s.equals("Pending") ? new int[] {0xFFF4D6, 0x9A6B00}
                    : s.equals("Selesai") ? new int[] {0xE6F4EA, 0x15803D}
                    : new int[] {0xE0EAFF, 0x1D4ED8};
            latar = new Color(w[0]);
            setForeground(new Color(w[1]));
            setFont(t.getFont().deriveFont(Font.BOLD));
            setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
            setOpaque(false);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, getWidth(), getHeight());
            int lebar = g2.getFontMetrics(getFont()).stringWidth(getText()) + 20;
            g2.setColor(latar);
            g2.fillRoundRect(10, 7, lebar, getHeight() - 14, 20, 20);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class Titik implements javax.swing.Icon {
        private final Color warna;
        Titik(Color warna) { this.warna = warna; }
        @Override public int getIconWidth() { return 8; }
        @Override public int getIconHeight() { return 8; }
        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(warna);
            g2.fillOval(x, y, 8, 8);
            g2.dispose();
        }
    }

    /** Panel yang selalu selebar jendela dan hanya bergulir vertikal. */
    private static class Isi extends JPanel implements Scrollable {
        Isi() { super(new GridBagLayout()); }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 24; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 200; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }
}
