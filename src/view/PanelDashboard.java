package view;

import dao.DashboardDAO;
import java.awt.BorderLayout;
import model.Peminjaman;
import javax.swing.table.DefaultTableModel;
import javax.swing.Scrollable;
import javax.swing.JTable;
import java.awt.geom.Arc2D;
import java.awt.Rectangle;
import java.awt.GradientPaint;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import util.UiUtil;

/**
 * Dashboard untuk semua peran (Admin, Petugas Piket, Peminjam): pita peringatan, kartu angka,
 * dan dua grafik batang. Isinya ditentukan oleh pembuatnya lewat metode admin(), petugas(), peminjam().
 */
public class PanelDashboard extends JPanel {
    private static final Color HIJAU = new Color(0x16A34A);
    private static final Color BIRU_GRAFIK = new Color(0x2B5CD6);
    private static final Color MERAH = new Color(0xDC2626);
    private static final Color JINGGA = new Color(0xD97706);

    private static final int PITA_KUNING = 0;
    private static final int PITA_MERAH = 1;
    private static final int PITA_BIRU = 2;

    /** Pengambil data dashboard (dijalankan setiap muat()). */
    public interface Sumber {
        Data ambil() throws SQLException;
    }

    /** Satu pita peringatan. */
    public static class Pita {
        final int jenis;
        final String tebal;
        final String biasa;
        final String tautan;
        final Runnable aksi;

        Pita(int jenis, String tebal, String biasa, String tautan, Runnable aksi) {
            this.jenis = jenis;
            this.tebal = tebal;
            this.biasa = biasa;
            this.tautan = tautan;
            this.aksi = aksi;
        }
    }

    /** Seluruh isi dashboard pada satu waktu. */
    public static class Data {
        public String[] nilaiKartu = new String[0];
        public Color[] warnaNilai = new Color[0]; // null = warna biasa
        public final List<Pita> pita = new ArrayList<>();
        public String[] label1 = new String[0];
        public long[] nilai1 = new long[0];
        public Color[] warna1 = new Color[0];
        public String[] label2 = new String[0];
        public long[] nilai2 = new long[0];
        public Color[] warna2 = new Color[0];
        public List<DashboardDAO.Aktif> aktif = new ArrayList<>();
        public String catatanAktif = "";

        void grafik2(List<DashboardDAO.Populer> populer) {
            label2 = new String[populer.size()];
            nilai2 = new long[populer.size()];
            for (int i = 0; i < populer.size(); i++) {
                label2[i] = populer.get(i).nama;
                nilai2[i] = populer.get(i).jumlah;
            }
            warna2 = new Color[] {BIRU_GRAFIK};
        }
    }

    private final Sumber sumber;
    private final int jumlahKartu;

    private final JLabel lblTanggal = PanelBeranda.teks(" ", 14, false, PanelBeranda.ABU);
    private final JPanel panelBanner = new JPanel();
    private final JLabel[] nilai;
    private final GrafikDonat grafik1 = new GrafikDonat();
    private final GrafikBaris grafik2 = new GrafikBaris();
    private final DefaultTableModel modelAktif = UiUtil.modelTabel(
            "No", "Peminjam", "Barang", "Rencana Kembali", "Status", "Denda Berjalan");
    private final JTable tabelAktif = UiUtil.tabel(modelAktif);
    private final JLabel lblCatatanAktif = PanelBeranda.teks(" ", 14, false, PanelBeranda.ABU);

    private PanelDashboard(String nama, String subjudul, String[] judulKartu, Color[] titikKartu,
                           String judulGrafik1, String judulGrafik2, Sumber sumber) {
        super(new BorderLayout());
        this.sumber = sumber;
        this.jumlahKartu = judulKartu.length;
        this.nilai = new JLabel[jumlahKartu];
        setBackground(PanelBeranda.LATAR);

        Halaman isi = new Halaman();
        isi.setOpaque(false);
        isi.setBorder(BorderFactory.createEmptyBorder(22, 0, 30, 0));

        GridBagConstraints g = PanelBeranda.baris(0);
        g.fill = GridBagConstraints.HORIZONTAL;
        isi.add(buatJudul(nama, subjudul), g);

        panelBanner.setLayout(new BoxLayout(panelBanner, BoxLayout.Y_AXIS));
        panelBanner.setOpaque(false);
        g = PanelBeranda.baris(1);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(18, 0, 0, 0);
        isi.add(panelBanner, g);

        g = PanelBeranda.baris(2);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(8, 0, 0, 0);
        isi.add(buatKartuAngka(judulKartu, titikKartu), g);

        g = PanelBeranda.baris(3);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(18, 0, 0, 0);
        isi.add(buatBarisGrafik(judulGrafik1, judulGrafik2), g);

        g = PanelBeranda.baris(4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(16, 0, 0, 0);
        isi.add(buatAktivitas(), g);

        Pembungkus pembungkus = new Pembungkus(isi);

        JScrollPane sp = new JScrollPane(pembungkus);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(PanelBeranda.LATAR);
        sp.getVerticalScrollBar().setUnitIncrement(24);
        add(sp, BorderLayout.CENTER);

        muat();
    }

    // ------------------------------------------------------------------ pembuat per peran

    /** Dashboard Admin: stok, pengajuan menunggu, keterlambatan, komposisi barang, dan barang terpopuler. */
    public static PanelDashboard admin(String nama, Runnable aksiTinjau, Runnable aksiLihat) {
        DashboardDAO dao = new DashboardDAO();
        return new PanelDashboard(nama, "Ringkasan inventaris dan peminjaman OSIS",
                new String[] {"Total Barang", "Tersedia", "Dipinjam", "Menunggu", "Terlambat"},
                new Color[] {BIRU_GRAFIK, HIJAU, BIRU_GRAFIK, JINGGA, MERAH},
                "Komposisi Barang", "Barang Paling Sering Dipinjam", () -> {
                    DashboardDAO.Ringkasan r = dao.ringkasan();
                    Data d = new Data();
                    d.nilaiKartu = new String[] {String.valueOf(r.total), String.valueOf(r.tersedia),
                        String.valueOf(r.dipinjam), String.valueOf(r.menunggu), String.valueOf(r.terlambat)};
                    d.warnaNilai = new Color[] {null, null, null, null, r.terlambat > 0 ? MERAH : null};
                    if (r.menunggu > 0) {
                        d.pita.add(new Pita(PITA_KUNING, r.menunggu + " pengajuan menunggu persetujuan.",
                                "Tinjau lalu setujui atau tolak.", "Tinjau", aksiTinjau));
                    }
                    if (r.terlambat > 0) {
                        d.pita.add(new Pita(PITA_MERAH, r.terlambat + " peminjaman terlambat.",
                                "Segera hubungi peminjam.", "Lihat", aksiLihat));
                    }
                    d.label1 = new String[] {"Tersedia", "Dipinjam", "Rusak"};
                    d.nilai1 = new long[] {r.tersedia, r.dipinjam, r.rusak};
                    d.warna1 = new Color[] {HIJAU, BIRU_GRAFIK, MERAH};
                    d.grafik2(dao.terpopuler(5));
                    d.aktif = dao.aktif(null, 6);
                    d.catatanAktif = "Total denda tercatat: " + UiUtil.rupiah(dao.totalDenda());
                    return d;
                });
    }

    /** Dashboard Petugas Piket: tugas penyerahan dan pengembalian. */
    public static PanelDashboard petugas(String nama, Runnable aksiSerahkan, Runnable aksiKembali) {
        DashboardDAO dao = new DashboardDAO();
        return new PanelDashboard(nama, "Ringkasan tugas piket peminjaman barang OSIS",
                new String[] {"Siap Diserahkan", "Sedang Dipinjam", "Jatuh Tempo Hari Ini", "Terlambat",
                    "Barang Tersedia"},
                new Color[] {JINGGA, BIRU_GRAFIK, JINGGA, MERAH, HIJAU},
                "Status Peminjaman Aktif", "Barang Paling Sering Dipinjam", () -> {
                    DashboardDAO.RingkasanPetugas r = dao.ringkasanPetugas();
                    Data d = new Data();
                    d.nilaiKartu = new String[] {String.valueOf(r.siapDiserahkan), String.valueOf(r.sedangDipinjam),
                        String.valueOf(r.jatuhTempoHariIni), String.valueOf(r.terlambat),
                        String.valueOf(r.stokTersedia)};
                    d.warnaNilai = new Color[] {null, null, null, r.terlambat > 0 ? MERAH : null, null};
                    if (r.siapDiserahkan > 0) {
                        d.pita.add(new Pita(PITA_KUNING, r.siapDiserahkan + " transaksi siap diserahkan.",
                                "Serahkan barang kepada peminjam.", "Serahkan", aksiSerahkan));
                    }
                    if (r.jatuhTempoHariIni > 0) {
                        d.pita.add(new Pita(PITA_BIRU, r.jatuhTempoHariIni + " peminjaman jatuh tempo hari ini.",
                                "Ingatkan peminjam untuk mengembalikan.", "Pengembalian", aksiKembali));
                    }
                    if (r.terlambat > 0) {
                        d.pita.add(new Pita(PITA_MERAH, r.terlambat + " peminjaman terlambat.",
                                "Segera tindak lanjuti.", "Pengembalian", aksiKembali));
                    }
                    d.label1 = new String[] {"Siap Diserahkan", "Dipinjam", "Terlambat"};
                    d.nilai1 = new long[] {r.siapDiserahkan, Math.max(0, r.sedangDipinjam - r.terlambat), r.terlambat};
                    d.warna1 = new Color[] {JINGGA, BIRU_GRAFIK, MERAH};
                    d.grafik2(dao.terpopuler(5));
                    d.aktif = dao.aktif(null, 6);
                    return d;
                });
    }

    // ------------------------------------------------------------------ susunan

    private JPanel buatJudul(String nama, String subjudul) {
        JPanel kiri = new JPanel(new GridLayout(2, 1, 0, 4));
        kiri.setOpaque(false);
        kiri.add(PanelBeranda.teks("Selamat datang, " + nama, 28, true, Color.WHITE));
        kiri.add(PanelBeranda.teks(subjudul, 15, false, new Color(0xC7D6F0)));

        lblTanggal.setForeground(Color.WHITE);
        JPanel p = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(0x1F3A5F), getWidth(), 0, new Color(0x2F5C99)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(20, 26, 20, 26));
        p.add(kiri, BorderLayout.WEST);
        p.add(lblTanggal, BorderLayout.EAST);
        return p;
    }

    private JPanel buatAktivitas() {
        JScrollPane sp = new JScrollPane(tabelAktif);
        sp.setPreferredSize(new Dimension(100, 40 + 6 * 37 + 22));
        sp.setMinimumSize(sp.getPreferredSize());
        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.add(sp, BorderLayout.CENTER);
        isi.add(lblCatatanAktif, BorderLayout.SOUTH);
        return UiUtil.kartu("Peminjaman berjalan", isi);
    }

    private JPanel buatKartuAngka(String[] judul, Color[] titik) {
        JPanel baris = new JPanel(new GridLayout(1, jumlahKartu, 14, 0));
        baris.setOpaque(false);
        for (int i = 0; i < jumlahKartu; i++) {
            final Color aksen = titik[i];
            util.Kartu k = new util.Kartu(new GridBagLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    g.setColor(aksen);
                    g.fillRect(1, 16, 5, getHeight() - 32);
                }
            };
            k.setBorder(BorderFactory.createEmptyBorder(16, 22, 14, 14));
            GridBagConstraints g = PanelBeranda.baris(0);
            k.add(PanelBeranda.teks(judul[i], 14, false, PanelBeranda.ABU), g);

            nilai[i] = PanelBeranda.teks("0", 36, true, PanelBeranda.GELAP);
            g = PanelBeranda.baris(1);
            g.insets = new Insets(6, 0, 0, 0);
            k.add(nilai[i], g);
            baris.add(k);
        }
        return baris;
    }

    private JPanel buatBarisGrafik(String judul1, String judul2) {
        JPanel baris = new JPanel(new GridBagLayout());
        baris.setOpaque(false);

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;
        g.weighty = 1;
        g.gridy = 0;

        g.gridx = 0;
        g.weightx = 0.42;
        g.insets = new Insets(0, 0, 0, 8);
        JPanel k1 = UiUtil.kartu(judul1, grafik1);
        k1.setPreferredSize(new Dimension(100, 300));
        k1.setMinimumSize(new Dimension(100, 300));
        baris.add(k1, g);

        g.gridx = 1;
        g.weightx = 0.58;
        g.insets = new Insets(0, 8, 0, 0);
        JPanel k2 = UiUtil.kartu(judul2, grafik2);
        k2.setPreferredSize(new Dimension(100, 300));
        k2.setMinimumSize(new Dimension(100, 300));
        baris.add(k2, g);
        return baris;
    }

    // ------------------------------------------------------------------ data

    /** Mengambil data terbaru dari database lalu menampilkannya. */
    public void muat() {
        try {
            tampilkan(sumber.ambil(), null);
        } catch (SQLException e) {
            tampilkan(null, UiUtil.pesanDb(e));
        }
    }

    /** Menampilkan data; bila galat tidak null, ditampilkan sebagai pita merah. */
    private void tampilkan(Data d, String galat) {
        lblTanggal.setText(LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID"))));

        panelBanner.removeAll();
        if (galat != null) {
            tambahBanner(new Banner(new Color(0xFDECEC), new Color(0xF2B8B8), MERAH, "!", "Data belum dapat dimuat.",
                    galat.replace('\n', ' '), null, MERAH, null));
        }
        if (d != null) {
            for (Pita p : d.pita) tambahBanner(buatBanner(p));
            for (int i = 0; i < jumlahKartu; i++) {
                nilai[i].setText(d.nilaiKartu[i]);
                Color w = i < d.warnaNilai.length ? d.warnaNilai[i] : null;
                nilai[i].setForeground(w == null ? PanelBeranda.GELAP : w);
            }
            grafik1.setData(d.label1, d.nilai1, d.warna1);
            grafik2.setData(d.label2, d.nilai2, d.warna2);
            modelAktif.setRowCount(0);
            for (DashboardDAO.Aktif a : d.aktif) {
                boolean dipinjam = "Dipinjam".equals(a.status);
                long hari = dipinjam ? Peminjaman.hariTerlambat(a.rencanaKembali, LocalDate.now()) : 0;
                modelAktif.addRow(new Object[] {a.no, a.peminjam, a.barang, UiUtil.tgl(a.rencanaKembali),
                    hari > 0 ? "Terlambat " + hari + " hari" : a.status,
                    hari > 0 ? UiUtil.rupiah(hari * Peminjaman.DENDA_PER_HARI) : "-"});
            }
            lblCatatanAktif.setText(d.aktif.isEmpty() ? "Belum ada peminjaman yang berjalan."
                    : d.catatanAktif.isEmpty() ? " " : d.catatanAktif);
        } else {
            for (JLabel l : nilai) {
                l.setText("-");
                l.setForeground(PanelBeranda.GELAP);
            }
            grafik1.setData(new String[0], new long[0], new Color[0]);
            grafik2.setData(new String[0], new long[0], new Color[0]);
            modelAktif.setRowCount(0);
        }
        panelBanner.revalidate();
        panelBanner.repaint();
    }

    private static Banner buatBanner(Pita p) {
        switch (p.jenis) {
            case PITA_MERAH:
                return new Banner(new Color(0xFDECEC), new Color(0xF2B8B8), MERAH, "x", p.tebal, p.biasa,
                        p.tautan, new Color(0xB42318), p.aksi);
            case PITA_BIRU:
                return new Banner(new Color(0xE8F0FE), new Color(0xB9CDF5), BIRU_GRAFIK, "i", p.tebal, p.biasa,
                        p.tautan, new Color(0x1F3A5F), p.aksi);
            default:
                return new Banner(new Color(0xFFF8DB), new Color(0xF1D98A), new Color(0xE8A400), "!", p.tebal,
                        p.biasa, p.tautan, new Color(0x8A5A00), p.aksi);
        }
    }

    private void tambahBanner(Banner b) {
        b.setAlignmentX(LEFT_ALIGNMENT);
        panelBanner.add(b);
        panelBanner.add(Box.createVerticalStrut(10));
    }

    // ------------------------------------------------------------------ komponen

    /** Pita peringatan berwarna dengan ikon, teks, dan tautan aksi di kanan. */
    private static class Banner extends JPanel {
        private final Color isi;
        private final Color garis;

        Banner(Color isi, Color garis, Color warnaIkon, String simbol, String tebal, String biasa,
               String tautan, Color warnaTeks, Runnable aksi) {
            super(new BorderLayout(14, 0));
            this.isi = isi;
            this.garis = garis;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 18));

            JPanel ikon = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            ikon.setOpaque(false);
            ikon.add(new PanelBeranda.Lencana(simbol, 26, warnaIkon, Color.WHITE));
            add(ikon, BorderLayout.WEST);

            JLabel teks = new JLabel("<html><b>" + tebal + "</b> " + biasa + "</html>");
            teks.setFont(teks.getFont().deriveFont(Font.PLAIN, 14f));
            teks.setForeground(warnaTeks);
            add(teks, BorderLayout.CENTER);

            if (tautan != null) {
                JButton b = new JButton(tautan);
                b.setFont(b.getFont().deriveFont(Font.BOLD, 14f));
                b.setForeground(warnaTeks);
                b.setBorderPainted(false);
                b.setContentAreaFilled(false);
                b.setFocusPainted(false);
                b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                if (aksi != null) b.addActionListener(e -> aksi.run());
                add(b, BorderLayout.EAST);
            }
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isi);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(garis);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
        }
    }

    /** Grafik donat dengan total di tengah dan keterangan di kanan. */
    static class GrafikDonat extends JComponent {
        private String[] label = new String[0];
        private long[] nilai = new long[0];
        private Color[] warna = new Color[0];

        void setData(String[] label, long[] nilai, Color[] warna) {
            this.label = label;
            this.nilai = nilai;
            this.warna = warna;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = halus(g);
            long total = 0;
            for (long v : nilai) total += v;
            int d = Math.max(80, Math.min(getHeight() - 16, getWidth() / 2));
            int x = 8, y = (getHeight() - d) / 2, tebal = d / 6;
            g2.setStroke(new BasicStroke(tebal, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
            int r = d - tebal;
            g2.setColor(new Color(0xE9EDF3));
            g2.drawOval(x + tebal / 2, y + tebal / 2, r, r);
            double mulai = 90;
            for (int i = 0; i < nilai.length && total > 0; i++) {
                double sudut = -360.0 * nilai[i] / total;
                g2.setColor(warna[i]);
                g2.draw(new Arc2D.Double(x + tebal / 2.0, y + tebal / 2.0, r, r, mulai, sudut, Arc2D.OPEN));
                mulai += sudut;
            }
            g2.setFont(getFont().deriveFont(Font.BOLD, 30f));
            g2.setColor(PanelBeranda.GELAP);
            String t = String.valueOf(total);
            g2.drawString(t, x + (d - g2.getFontMetrics().stringWidth(t)) / 2, y + d / 2 + 6);
            g2.setFont(getFont().deriveFont(13f));
            g2.setColor(PanelBeranda.ABU);
            g2.drawString("total", x + (d - g2.getFontMetrics().stringWidth("total")) / 2, y + d / 2 + 24);

            int kx = x + d + 28;
            int ky = getHeight() / 2 - label.length * 15;
            for (int i = 0; i < label.length; i++) {
                g2.setColor(warna[i]);
                g2.fillRoundRect(kx, ky + i * 30 + 7, 12, 12, 4, 4);
                g2.setColor(PanelBeranda.GELAP);
                g2.setFont(getFont().deriveFont(14f));
                g2.drawString(label[i], kx + 20, ky + i * 30 + 18);
                g2.setFont(getFont().deriveFont(Font.BOLD, 14f));
                String v = String.valueOf(nilai[i]);
                g2.drawString(v, getWidth() - 8 - g2.getFontMetrics().stringWidth(v), ky + i * 30 + 18);
            }
            g2.dispose();
        }
    }

    /** Grafik batang mendatar, sehingga nama barang yang panjang tetap terbaca. */
    static class GrafikBaris extends JComponent {
        private String[] label = new String[0];
        private long[] nilai = new long[0];
        private Color[] warna = new Color[] {Color.GRAY};

        void setData(String[] label, long[] nilai, Color[] warna) {
            this.label = label;
            this.nilai = nilai;
            this.warna = warna.length == 0 ? new Color[] {Color.GRAY} : warna;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = halus(g);
            g2.setFont(getFont().deriveFont(14f));
            if (label.length == 0) {
                g2.setColor(PanelBeranda.ABU);
                g2.drawString("Belum ada data untuk ditampilkan", 4, getHeight() / 2);
                g2.dispose();
                return;
            }
            long maks = 1;
            for (long v : nilai) maks = Math.max(maks, v);
            FontMetrics fm = g2.getFontMetrics();
            int lebarLabel = Math.min(220, getWidth() * 2 / 5);
            int slot = Math.min(48, getHeight() / label.length);
            int area = getWidth() - lebarLabel - 56;
            for (int i = 0; i < label.length; i++) {
                int y = i * slot + slot / 2;
                String l = label[i];
                while (l.length() > 4 && fm.stringWidth(l) > lebarLabel - 10) {
                    l = l.substring(0, l.length() - 4) + "...";
                }
                g2.setColor(PanelBeranda.GELAP);
                g2.drawString(l, 0, y + 5);
                g2.setColor(new Color(0xEEF1F6));
                g2.fillRoundRect(lebarLabel, y - 7, area, 14, 14, 14);
                g2.setColor(warna[i % warna.length]);
                g2.fillRoundRect(lebarLabel, y - 7, Math.max(14, (int) (area * nilai[i] / maks)), 14, 14, 14);
                g2.setColor(PanelBeranda.GELAP);
                g2.drawString(nilai[i] + "x", lebarLabel + area + 12, y + 5);
            }
            g2.dispose();
        }
    }

    private static Graphics2D halus(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    /** Isi dashboard. */
    private static class Halaman extends JPanel {
        Halaman() {
            super(new GridBagLayout());
        }
    }

    /** Menaruh isi di tengah dengan lebar mengikuti jendela (maksimal 1500), bergulir vertikal. */
    private static class Pembungkus extends JPanel implements Scrollable {
        private final JPanel isi;

        Pembungkus(JPanel isi) {
            super(null);
            this.isi = isi;
            setBackground(PanelBeranda.LATAR);
            add(isi);
        }

        @Override
        public void doLayout() {
            int w = Math.min(1500, getWidth() - 48);
            isi.setBounds((getWidth() - w) / 2, 0, w, isi.getPreferredSize().height);
        }

        @Override public Dimension getPreferredSize() { return new Dimension(960, isi.getPreferredSize().height); }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 24; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 200; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }
}
