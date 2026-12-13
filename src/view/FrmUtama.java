package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.PropertyVetoException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JDesktopPane;
import javax.swing.JFrame;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;
import javax.swing.plaf.basic.BasicInternalFrameUI;
import util.Session;
import util.TombolNav;
import util.UiUtil;

/**
 * Jendela utama (MDI) setelah login. Tidak ada beranda lagi: setiap peran langsung masuk ke Dashboard.
 * Navigasi berupa sidebar yang menampilkan semua menu sekaligus (tanpa menu turun).
 * Form dibuka memenuhi area kerja. Nama dan peran tampil di sidebar; tombol Keluar (logout) di bawahnya.
 */
public class FrmUtama extends JFrame {
    private static final Color BIRU = new Color(0x1F3A5F);
    private static final String KUNCI_DASHBOARD = "dashboard";

    private final JDesktopPane desktop = new JDesktopPane();
    private final Map<Class<?>, JInternalFrame> terbuka = new HashMap<>();
    private final Map<Object, TombolNav> navigasi = new HashMap<>();
    private final ButtonGroup grupNav = new ButtonGroup();
    private final JPanel navbar = new JPanel(new GridLayout(0, 1, 0, 4));
    private final JPanel dashboard;
    private Runnable muatDashboard;

    public FrmUtama() {
        super("Sistem Peminjaman Inventaris OSIS - SMK Pertiwi Kuningan");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 640));
        setExtendedState(MAXIMIZED_BOTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                keluar();
            }
        });

        dashboard = buatDashboard();
        desktop.setBackground(UiUtil.WARNA_LATAR);
        desktop.add(dashboard, JLayeredPane.FRAME_CONTENT_LAYER);
        desktop.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                sesuaikanUkuran();
            }
        });

        buatNavbar();
        navbar.setOpaque(false);
        if (!Session.isAdmin() && !Session.isPetugas()) {
            ((GridLayout) navbar.getLayout()).setVgap(12); // menu siswa lebih renggang
        }

        getContentPane().add(buatSidebar(), BorderLayout.WEST);
        getContentPane().add(desktop, BorderLayout.CENTER);
        keDashboard();
    }

    // ------------------------------------------------------------------ kerangka tampilan

    /** Sidebar biru tua: nama aplikasi, kartu pengguna, menu, dan tombol Keluar di bawah. */
    private JPanel buatSidebar() {
        JPanel atas = new JPanel(new GridBagLayout());
        atas.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;

        JLabel merek = new JLabel("Inventaris OSIS");
        merek.setForeground(Color.WHITE);
        merek.setFont(merek.getFont().deriveFont(Font.BOLD, 18f));
        g.insets = new Insets(0, 8, 18, 0);
        atas.add(merek, g);

        g.insets = new Insets(0, 0, 18, 0);
        atas.add(buatKartuPengguna(), g);

        JLabel menu = new JLabel("MENU");
        menu.setForeground(new Color(0x9FB3D6));
        menu.setFont(menu.getFont().deriveFont(Font.BOLD, 11f));
        g.insets = new Insets(0, 8, 8, 0);
        atas.add(menu, g);

        g.insets = new Insets(0, 0, 0, 0);
        atas.add(navbar, g);

        TombolNav keluar = new TombolNav("Keluar");
        keluar.addActionListener(e -> {
            keluar.setSelected(false);
            logout();
        });

        final boolean siswa = !Session.isAdmin() && !Session.isPetugas();
        JPanel sisi = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(siswa ? new Color(0x0F2A5E) : BIRU);
                int bulat = siswa ? 28 : 0;
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), bulat, bulat);
                g2.dispose();
            }
        };
        sisi.setOpaque(false);
        sisi.setBorder(BorderFactory.createEmptyBorder(20, 14, 14, 14));
        sisi.add(atas, BorderLayout.NORTH);
        sisi.add(keluar, BorderLayout.SOUTH);
        sisi.setPreferredSize(new Dimension(Math.max(240, sisi.getPreferredSize().width), 100));
        if (!siswa) return sisi;
        JPanel bingkai = new JPanel(new BorderLayout());
        bingkai.setBackground(new Color(0xF4F7FD));
        bingkai.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 0));
        bingkai.add(sisi);
        return bingkai;
    }

    /** Lingkaran berisi huruf awal, nama, dan peran. */
    private JPanel buatKartuPengguna() {
        JPanel kartu = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(new Color(255, 255, 255, 22));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            }
        };
        kartu.setOpaque(false);
        kartu.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String nama = Session.getNamaLengkap();
        String awal = nama.isEmpty() ? "?" : nama.substring(0, 1).toUpperCase();
        kartu.add(new PanelBeranda.Lencana(awal, 38, new Color(0xDCE6F8), BIRU), BorderLayout.WEST);

        JPanel teks = new JPanel(new GridLayout(2, 1));
        teks.setOpaque(false);
        JLabel lblNama = new JLabel(nama);
        lblNama.setForeground(Color.WHITE);
        lblNama.setFont(lblNama.getFont().deriveFont(Font.BOLD));
        lblNama.setToolTipText(nama);
        JLabel lblPeran = new JLabel("Peminjam".equals(Session.getPeran()) ? "Siswa" : Session.getPeran());
        lblPeran.setForeground(new Color(0xB9C9E6));
        teks.add(lblNama);
        teks.add(lblPeran);
        kartu.add(teks, BorderLayout.CENTER);
        return kartu;
    }

    /** Dashboard sesuai peran pengguna yang login. */
    private JPanel buatDashboard() {
        if (!Session.isAdmin() && !Session.isPetugas()) {
            DashboardPeminjam d = new DashboardPeminjam(Session.getNamaLengkap(), Session.getIdPengguna());
            muatDashboard = d::muat;
            return d;
        }
        PanelDashboard d = buatDashboardPengurus();
        muatDashboard = d::muat;
        return d;
    }

    private PanelDashboard buatDashboardPengurus() {
        if (Session.isAdmin()) {
            return PanelDashboard.admin(Session.getNamaLengkap(),
                    () -> buka(FrmValidasi.class, FrmValidasi::new), () -> bukaLaporan(1));
        }
        return PanelDashboard.petugas(Session.getNamaLengkap(),
                () -> buka(FrmBarangKeluar.class, FrmBarangKeluar::new),
                () -> buka(FrmPengembalian.class, FrmPengembalian::new));
    }

    private void sesuaikanUkuran() {
        int w = desktop.getWidth();
        int h = desktop.getHeight();
        dashboard.setBounds(0, 0, w, h);
        for (JInternalFrame f : desktop.getAllFrames()) {
            if (f.isMaximum()) f.setBounds(0, 0, w, h);
        }
        desktop.revalidate();
    }

    // ------------------------------------------------------------------ navbar

    /** Navbar: semua menu langsung terlihat sesuai peran (tanpa menu turun). */
    private void buatNavbar() {
        tambahNav("Dashboard", KUNCI_DASHBOARD, this::keDashboard);

        if (Session.isAdmin()) {
            tambahNav("Data Barang", FrmBarang.class, () -> buka(FrmBarang.class, FrmBarang::new));
            tambahNav("Data Kelas", FrmKelas.class, () -> buka(FrmKelas.class, FrmKelas::new));
            tambahNav("Data Pengguna", FrmPengguna.class, () -> buka(FrmPengguna.class, FrmPengguna::new));
            tambahNav("Validasi Pengajuan", FrmValidasi.class, () -> buka(FrmValidasi.class, FrmValidasi::new));
            tambahNav("Riwayat Peminjaman", FrmRiwayatAdmin.class,
                    () -> buka(FrmRiwayatAdmin.class, FrmRiwayatAdmin::new));
            tambahNav("Laporan", FrmLaporan.class, () -> buka(FrmLaporan.class, () -> new FrmLaporan(0)));
        } else if (Session.isPetugas()) {
            tambahNav("Daftar Inventaris", FrmDaftarInventaris.class,
                    () -> buka(FrmDaftarInventaris.class, FrmDaftarInventaris::new));
            tambahNav("Serahkan", FrmBarangKeluar.class, () -> buka(FrmBarangKeluar.class, FrmBarangKeluar::new));
            tambahNav("Pengembalian", FrmPengembalian.class,
                    () -> buka(FrmPengembalian.class, FrmPengembalian::new));
            tambahNav("Riwayat Peminjaman", FrmRiwayatAdmin.class,
                    () -> buka(FrmRiwayatAdmin.class, FrmRiwayatAdmin::new));
        } else {
            tambahNav("Ajukan Peminjaman", FrmPengajuan.class, () -> buka(FrmPengajuan.class, FrmPengajuan::new));
            tambahNav("Peminjaman Saya", FrmPeminjamanSaya.class,
                    () -> buka(FrmPeminjamanSaya.class, FrmPeminjamanSaya::new));
            tambahNav("Riwayat", FrmRiwayat.class, () -> buka(FrmRiwayat.class, FrmRiwayat::new));
        }
    }

    private void tambahNav(String teks, Object kunci, Runnable aksi) {
        TombolNav t = new TombolNav(teks);
        t.addActionListener(e -> aksi.run());
        grupNav.add(t);
        navbar.add(t);
        navigasi.put(kunci, t);
    }

    /** Menandai menu navbar yang sedang aktif. */
    private void sorot(Object kunci) {
        TombolNav t = navigasi.get(kunci);
        if (t != null) t.setSelected(true);
        else grupNav.clearSelection();
    }

    // ------------------------------------------------------------------ pembukaan form

    /** Membuka form memenuhi area kerja; jika sudah terbuka cukup dibawa ke depan. */
    private void buka(Class<?> kunci, Supplier<? extends JInternalFrame> pembuat) {
        JInternalFrame f = terbuka.get(kunci);
        if (f == null || f.isClosed()) {
            f = pembuat.get();
            siapkan(f);
            terbuka.put(kunci, f);
            desktop.add(f);
        }
        tampilkan(f);
    }

    /** Menghilangkan bilah judul dan bingkai agar form tampil seperti halaman penuh. */
    private void siapkan(JInternalFrame f) {
        f.setBorder(BorderFactory.createEmptyBorder());
        if (f.getUI() instanceof BasicInternalFrameUI) {
            ((BasicInternalFrameUI) f.getUI()).setNorthPane(null);
        }
        f.addInternalFrameListener(new InternalFrameAdapter() {
            @Override
            public void internalFrameClosed(InternalFrameEvent e) {
                saatDitutup(e.getInternalFrame());
            }
        });
    }

    private void tampilkan(JInternalFrame f) {
        dashboard.setVisible(false);
        f.setVisible(true);
        f.setBounds(0, 0, desktop.getWidth(), desktop.getHeight());
        try {
            f.setIcon(false);
            f.setMaximum(true);
            f.setSelected(true);
        } catch (PropertyVetoException ignored) {
            // abaikan
        }
        f.toFront();
        sorot(f.getClass());
    }

    private JInternalFrame formTeratas() {
        for (JInternalFrame f : desktop.getAllFrames()) {
            if (f.isVisible() && !f.isClosed()) return f;
        }
        return null;
    }

    private void saatDitutup(JInternalFrame f) {
        terbuka.values().remove(f);
        desktop.remove(f);
        JInternalFrame atas = formTeratas();
        if (atas != null) tampilkan(atas);
        else tampilkanDashboard();
        desktop.repaint();
    }

    /** Menampilkan Dashboard dengan data terbaru. */
    private void tampilkanDashboard() {
        dashboard.setVisible(true);
        muatDashboard.run();
        sorot(KUNCI_DASHBOARD);
        sesuaikanUkuran();
        desktop.repaint();
    }

    private void keDashboard() {
        for (JInternalFrame f : desktop.getAllFrames()) f.dispose();
        tampilkanDashboard();
    }

    private void bukaLaporan(int jenis) {
        JInternalFrame lama = terbuka.get(FrmLaporan.class);
        if (lama != null && !lama.isClosed()) {
            ((FrmLaporan) lama).pilihJenis(jenis);
            tampilkan(lama);
            return;
        }
        buka(FrmLaporan.class, () -> new FrmLaporan(jenis));
    }

    /** Logout: kembali ke Beranda (sebelum login), aplikasi tetap berjalan. */
    private void logout() {
        if (UiUtil.konfirmasi(this, "Yakin ingin logout?")) {
            Session.akhiri();
            new FrmBeranda().setVisible(true);
            dispose();
        }
    }

    /** Menutup aplikasi (tombol X pada jendela). */
    private void keluar() {
        if (UiUtil.konfirmasi(this, "Yakin ingin menutup aplikasi?")) {
            Session.akhiri();
            System.exit(0);
        }
    }
}
