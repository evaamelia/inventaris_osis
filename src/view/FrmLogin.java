package view;

import dao.PenggunaDAO;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import model.Pengguna;
import util.Session;
import util.UiUtil;

/** Jendela login layar penuh. */
public class FrmLogin extends JFrame {
    private static final Color BIRU = new Color(0x1F3A5F);

    private final JTextField txtNamaPengguna = new JTextField();
    private final JPasswordField txtKataSandi = new JPasswordField();
    private final JCheckBox chkTampilkan = new JCheckBox("Tampilkan kata sandi");
    private final JButton btnMasuk = new JButton("Masuk");
    private final JButton btnKeluar = new JButton("Keluar");
    private final JButton btnKembali = new JButton("\u2190 Kembali ke Beranda");
    private final PenggunaDAO penggunaDAO = new PenggunaDAO();
    private final char karakterSandi = txtKataSandi.getEchoChar();

    public FrmLogin() {
        super("Login - Inventaris OSIS SMK Pertiwi Kuningan");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setExtendedState(MAXIMIZED_BOTH);

        JPanel akar = new JPanel(new GridLayout(1, 2));
        akar.add(buatPanelKiri());
        akar.add(buatPanelKanan());
        setContentPane(akar);

        btnMasuk.addActionListener(e -> masuk());
        btnKeluar.addActionListener(e -> System.exit(0));
        btnKembali.addActionListener(e -> {
            new FrmBeranda().setVisible(true);
            dispose();
        });
        chkTampilkan.addActionListener(e ->
                txtKataSandi.setEchoChar(chkTampilkan.isSelected() ? (char) 0 : karakterSandi));
        getRootPane().setDefaultButton(btnMasuk);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                txtNamaPengguna.requestFocusInWindow();
            }
        });
    }

    /** Sisi kiri: identitas aplikasi. */
    private JPanel buatPanelKiri() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(BIRU);

        JLabel logo = new JLabel("OSIS", SwingConstants.CENTER);
        logo.setFont(logo.getFont().deriveFont(Font.BOLD, 90f));
        logo.setForeground(Color.WHITE);

        JLabel judul = new JLabel("<html><div style='text-align:center;width:460px'>"
                + "SISTEM PEMINJAMAN BARANG<br>INVENTARIS OSIS</div></html>", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 28f));
        judul.setForeground(Color.WHITE);

        JLabel sekolah = new JLabel("Sekretariat OSIS SMK Pertiwi Kuningan", SwingConstants.CENTER);
        sekolah.setFont(sekolah.getFont().deriveFont(18f));
        sekolah.setForeground(new Color(0xC9D8EE));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.insets = new Insets(8, 20, 8, 20);
        g.gridy = 0;
        p.add(logo, g);
        g.gridy = 1;
        p.add(judul, g);
        g.gridy = 2;
        p.add(sekolah, g);
        return p;
    }

    /** Sisi kanan: formulir login. */
    private JPanel buatPanelKanan() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UiUtil.WARNA_LATAR);

        Font besar = txtNamaPengguna.getFont().deriveFont(16f);
        txtNamaPengguna.setFont(besar);
        txtKataSandi.setFont(besar);
        txtNamaPengguna.setPreferredSize(new Dimension(380, 42));
        txtKataSandi.setPreferredSize(new Dimension(380, 42));
        chkTampilkan.setBackground(UiUtil.WARNA_LATAR);
        btnMasuk.setFont(besar.deriveFont(Font.BOLD));
        btnKeluar.setFont(besar);

        JLabel judul = new JLabel("Masuk");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 34f));
        judul.setForeground(BIRU);
        JLabel sub = new JLabel("Silakan masuk menggunakan akun Anda");
        sub.setForeground(Color.GRAY);
        sub.setFont(sub.getFont().deriveFont(15f));

        JPanel tombol = new JPanel(new GridLayout(1, 2, 12, 0));
        tombol.setBackground(UiUtil.WARNA_LATAR);
        tombol.add(btnMasuk);
        tombol.add(btnKeluar);
        tombol.setPreferredSize(new Dimension(380, 46));

        JPanel kartu = new JPanel(new GridBagLayout());
        kartu.setBackground(UiUtil.WARNA_LATAR);
        kartu.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 0, 4, 0);

        g.gridy = 0;
        kartu.add(judul, g);
        g.gridy = 1;
        g.insets = new Insets(0, 0, 24, 0);
        kartu.add(sub, g);
        g.insets = new Insets(10, 0, 4, 0);
        g.gridy = 2;
        kartu.add(etiket("Nama Pengguna"), g);
        g.insets = new Insets(4, 0, 4, 0);
        g.gridy = 3;
        kartu.add(txtNamaPengguna, g);
        g.insets = new Insets(10, 0, 4, 0);
        g.gridy = 4;
        kartu.add(etiket("Kata Sandi"), g);
        g.insets = new Insets(4, 0, 4, 0);
        g.gridy = 5;
        kartu.add(txtKataSandi, g);
        g.gridy = 6;
        kartu.add(chkTampilkan, g);
        g.insets = new Insets(18, 0, 4, 0);
        g.gridy = 7;
        kartu.add(tombol, g);

        btnKembali.setBorderPainted(false);
        btnKembali.setContentAreaFilled(false);
        btnKembali.setFocusPainted(false);
        btnKembali.setForeground(BIRU);
        btnKembali.setFont(besar.deriveFont(14f));
        btnKembali.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        g.insets = new Insets(8, 0, 4, 0);
        g.gridy = 8;
        kartu.add(btnKembali, g);

        p.add(kartu);
        return p;
    }

    private JLabel etiket(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 14f));
        return l;
    }

    private void masuk() {
        String nama = txtNamaPengguna.getText().trim();
        String sandi = new String(txtKataSandi.getPassword());

        if (nama.isEmpty()) {
            UiUtil.peringatan(this, "Nama pengguna wajib diisi.");
            txtNamaPengguna.requestFocus();
            return;
        }
        if (sandi.isEmpty()) {
            UiUtil.peringatan(this, "Kata sandi wajib diisi.");
            txtKataSandi.requestFocus();
            return;
        }

        try {
            Pengguna p = penggunaDAO.login(nama, sandi);
            if (p == null) {
                UiUtil.error(this, "Nama pengguna atau kata sandi salah.");
                txtKataSandi.setText("");
                txtKataSandi.requestFocus();
                return;
            }

            if (!p.isAktif()) {
                UiUtil.peringatan(this, "Akun Anda berstatus Nonaktif.\nHubungi Admin untuk mengaktifkannya.");
                txtKataSandi.setText("");
                return;
            }
            Session.mulai(p);
            new FrmUtama().setVisible(true);
            dispose();
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
        }
    }
}
