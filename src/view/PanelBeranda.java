package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.net.URI;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import util.UiUtil;

/**
 * Kumpulan komponen halaman informasi (Tentang Kami, Cara Meminjam, Alur Peminjaman, Kontak)
 * yang dipakai bersama oleh PanelLanding dan PanelDashboard.
 */
public final class PanelBeranda {
    private PanelBeranda() { }

    static final int LEBAR = 1180;
    /** Abu-abu latar yang sama dengan form lainnya. */
    static final Color LATAR = UiUtil.WARNA_LATAR;
    static final Color GELAP = new Color(0x1F2937);
    static final Color ABU = new Color(0x5B6475);
    static final Color BIRU = new Color(0x1F3A5F);
    static final Color BIRU_MUDA = new Color(0xDCE6F8);
    private static final Color GARIS = new Color(0xD5D9E0);

    // ------------------------------------------------------------------ komponen kecil

    /** Panel kartu putih bersudut halus. */
    static class Kartu extends JPanel {
        Kartu(LayoutManager lm, boolean tidakDipakai) {
            super(lm);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(GARIS);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.dispose();
        }
    }

    /** Lingkaran berisi nomor atau simbol. */
    static class Lencana extends JComponent {
        private final String nomor;
        private final Color latar;
        private final Color tulisan;

        Lencana(int nomor, int diameter, Color latar, Color tulisan) {
            this(String.valueOf(nomor), diameter, latar, tulisan);
        }

        Lencana(String teks, int diameter, Color latar, Color tulisan) {
            this.nomor = teks;
            this.latar = latar;
            this.tulisan = tulisan;
            setPreferredSize(new Dimension(diameter, diameter));
            setMinimumSize(new Dimension(diameter, diameter));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(latar);
            g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            g2.setColor(tulisan);
            g2.setFont(getFont().deriveFont(Font.BOLD, getHeight() * 0.42f));
            int x = (getWidth() - g2.getFontMetrics().stringWidth(nomor)) / 2;
            int y = (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
            g2.drawString(nomor, x, y);
            g2.dispose();
        }
    }

    static JLabel teks(String isi, int ukuran, boolean tebal, Color warna) {
        JLabel l = new JLabel(isi);
        l.setFont(l.getFont().deriveFont(tebal ? Font.BOLD : Font.PLAIN, (float) ukuran));
        l.setForeground(warna);
        return l;
    }

    private static double skalaCss = 0;

    /**
     * Swing melebarkan satuan "px" pada CSS HTML (biasanya sekitar 1,33x, dan berubah mengikuti skala
     * tampilan Windows). Nilai ini diukur sekali supaya lebar paragraf sesuai dengan yang diminta.
     */
    private static synchronized double skalaCss() {
        if (skalaCss == 0) {
            JLabel uji = new JLabel("<html><body style='width:400px'>" + "kata ".repeat(300) + "</body></html>");
            double r = uji.getPreferredSize().width / 400.0;
            skalaCss = (r < 0.5 || r > 4) ? 1.0 : r;
        }
        return skalaCss;
    }

    /** Paragraf yang membungkus pada lebar (piksel layar) tertentu. */
    static JLabel paragraf(String isi, int lebar, int ukuran, Color warna) {
        int css = (int) Math.floor(lebar / skalaCss());
        JLabel l = new JLabel("<html><body style='width:" + css + "px'>" + isi + "</body></html>");
        l.setFont(l.getFont().deriveFont(Font.PLAIN, (float) ukuran));
        l.setForeground(warna);
        return l;
    }

    static GridBagConstraints baris(int y) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = y;
        g.anchor = GridBagConstraints.WEST;
        g.weightx = 1;
        return g;
    }

    private static JPanel pengisi() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        return p;
    }

    // ------------------------------------------------------------------ bagian informasi

    /** Judul bagian di kiri atas, isi di bawahnya. */
    static JPanel bagian(String judul, JComponent isi) {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);
        p.add(teks(judul, 22, true, GELAP), BorderLayout.NORTH);
        p.add(isi, BorderLayout.CENTER);
        return p;
    }

    static JPanel bagianTentang() {
        JPanel k = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BIRU);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
        k.setOpaque(false);
        k.setBorder(BorderFactory.createEmptyBorder(20, 26, 20, 26));
        k.add(paragraf("OSIS SMK Pertiwi Kuningan adalah organisasi siswa yang mengelola kegiatan sekolah, "
                + "mulai dari upacara, lomba, hingga acara pentas. Untuk mendukung kegiatan itu, OSIS memiliki "
                + "barang inventaris seperti mikrofon, sound system, proyektor, tenda, dan bendera. Dahulu "
                + "peminjamannya dicatat secara manual sehingga data mudah hilang dan stok sulit dipantau.<br><br>"
                + "Sistem ini dibuat agar siswa dapat mengajukan peminjaman, admin dapat memvalidasi pengajuan, "
                + "petugas piket dapat menyerahkan dan menerima kembali barang, dan seluruh riwayat serta stok "
                + "tersimpan rapi.", 1090, 15, Color.WHITE), BorderLayout.CENTER);
        return bagian("Tentang Kami", k);
    }

    static JPanel bagianCara() {
        String[] langkah = {
            "Minta akun kepada <b>Admin</b> atau Petugas OSIS.",
            "Login dengan username dan kata sandi.",
            "Buka menu <b>Ajukan Peminjaman</b> dan lihat tabel barang yang masih tersedia.",
            "Pilih barang, isi jumlah, tanggal pinjam, dan tanggal kembali (maksimal 3 hari), lalu klik <b>Ajukan</b>.",
            "Pantau di <b>Peminjaman Saya</b>. Setelah disetujui Admin, ambil barang dari Petugas Piket di ruang OSIS.",
            "Kembalikan barang tepat waktu. Hasil akhir dan catatannya tersimpan di menu <b>Riwayat</b>."
        };
        Kartu k = new Kartu(new GridBagLayout(), false);
        k.setBorder(BorderFactory.createEmptyBorder(14, 26, 14, 26));
        for (int i = 0; i < langkah.length; i++) {
            JPanel r = new JPanel(new BorderLayout(14, 0));
            r.setOpaque(false);
            r.setBorder(BorderFactory.createCompoundBorder(
                    i < langkah.length - 1 ? BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xE8EBF0))
                            : BorderFactory.createEmptyBorder(),
                    BorderFactory.createEmptyBorder(9, 0, 9, 0)));
            JPanel sisi = new JPanel(new BorderLayout());
            sisi.setOpaque(false);
            sisi.add(new Lencana(i + 1, 30, BIRU_MUDA, BIRU), BorderLayout.NORTH);
            r.add(sisi, BorderLayout.WEST);
            r.add(paragraf(langkah[i], 1040, 15, GELAP), BorderLayout.CENTER);
            GridBagConstraints g = baris(i);
            g.fill = GridBagConstraints.HORIZONTAL;
            k.add(r, g);
        }
        return bagian("Cara Meminjam", k);
    }

    static JPanel bagianAlur() {
        String[][] data = {
            {"Siswa Mengajukan", "Pilih barang, isi jumlah dan tanggal pinjam, lalu kirim pengajuan."},
            {"Admin Memutuskan", "Admin menyetujui atau menolak pengajuan yang masuk."},
            {"Petugas Menyerahkan", "Petugas piket menyerahkan barang yang sudah disetujui. Stok otomatis berkurang."},
            {"Petugas Menerima", "Barang dikembalikan, kondisinya diperiksa, keterlambatan atau kerusakan dicatat."}
        };
        JPanel baris = new JPanel(new GridLayout(1, 4, 16, 0));
        baris.setOpaque(false);
        for (int i = 0; i < data.length; i++) {
            Kartu k = new Kartu(new GridBagLayout(), false);
            k.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
            GridBagConstraints g = baris(0);
            k.add(new Lencana(i + 1, 34, BIRU, Color.WHITE), g);
            g = baris(1);
            g.insets = new Insets(10, 0, 0, 0);
            k.add(teks(data[i][0], 16, true, GELAP), g);
            g = baris(2);
            g.insets = new Insets(6, 0, 0, 0);
            k.add(paragraf(data[i][1], 235, 14, ABU), g);
            g = baris(3);
            g.weighty = 1;
            k.add(pengisi(), g);
            baris.add(k);
        }
        return bagian("Alur Peminjaman", baris);
    }

    static JPanel bagianKontak() {
        Kartu k = new Kartu(new GridBagLayout(), false);
        k.setBorder(BorderFactory.createEmptyBorder(18, 26, 18, 26));
        String[][] kontak = {
            {"Instagram", "https://www.instagram.com/osissmkpertiwikng",
                "https://www.instagram.com/osissmkpertiwikng"},
            {"Youtube", "https://www.youtube.com/@osissmkpertiwikuningan1172",
                "https://www.youtube.com/@osissmkpertiwikuningan1172"},
            {"Email", "osiscasper79@gmail.com", "mailto:osiscasper79@gmail.com"}
        };
        for (int i = 0; i < kontak.length; i++) {
            JPanel r = new JPanel(new BorderLayout(10, 0));
            r.setOpaque(false);
            r.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
            JLabel nama = teks(kontak[i][0], 15, true, GELAP);
            nama.setPreferredSize(new Dimension(100, 28));
            r.add(nama, BorderLayout.WEST);
            r.add(tautan(kontak[i][1], kontak[i][2]), BorderLayout.CENTER);
            GridBagConstraints g = baris(i);
            g.fill = GridBagConstraints.HORIZONTAL;
            k.add(r, g);
        }
        return bagian("Kontak", k);
    }

    /** Tombol bergaya tautan yang membuka alamat web atau aplikasi email. */
    private static JButton tautan(String tampilan, String uri) {
        JButton b = new JButton("<html><u>" + tampilan + "</u></html>");
        b.setForeground(new Color(0x1D5FD1));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> bukaTautan(b, uri));
        return b;
    }

    private static void bukaTautan(Component induk, String uri) {
        try {
            if (!Desktop.isDesktopSupported()) throw new UnsupportedOperationException();
            Desktop d = Desktop.getDesktop();
            if (uri.startsWith("mailto:") && d.isSupported(Desktop.Action.MAIL)) d.mail(new URI(uri));
            else d.browse(new URI(uri));
        } catch (Exception e) {
            UiUtil.informasi(induk, "Tautan tidak dapat dibuka otomatis.\nSalin alamat berikut ke peramban:\n" + uri);
        }
    }

    /** Menumpuk bagian-bagian secara vertikal dengan jarak yang sama. */
    static JPanel tumpuk(int jarak, JComponent... bagian) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        for (int i = 0; i < bagian.length; i++) {
            GridBagConstraints g = baris(i);
            g.fill = GridBagConstraints.HORIZONTAL;
            if (i > 0) g.insets = new Insets(jarak, 0, 0, 0);
            p.add(bagian[i], g);
        }
        return p;
    }
}
