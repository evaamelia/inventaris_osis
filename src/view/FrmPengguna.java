package view;

import dao.KelasDAO;
import dao.PenggunaDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;
import javax.swing.table.DefaultTableModel;
import model.Kelas;
import model.Pengguna;
import util.Session;
import util.TombolBiru;
import util.UiUtil;

/**
 * Data pengguna: akun login sekaligus data siswa untuk peran Peminjam.
 * Kolom: No, Nama Lengkap, Username, Peran, Kelas / Jabatan, Status (Aktif/Nonaktif).
 */
public class FrmPengguna extends JInternalFrame {
    private static final String PILIH = "-- Pilih --";

    private final PenggunaDAO dao = new PenggunaDAO();
    private final KelasDAO kelasDAO = new KelasDAO();
    private final List<Pengguna> daftar = new ArrayList<>();
    private String idTerpilih = null;

    private final JTextField txtNamaLengkap = new JTextField(30);
    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtSandi = new JPasswordField(16);
    private final JComboBox<String> cmbPeran = new JComboBox<>(
            new String[] {Pengguna.ADMIN, Pengguna.PETUGAS, Pengguna.PEMINJAM});
    private final JComboBox<String> cmbKelas = new JComboBox<>(new String[] {PILIH});
    private final JComboBox<String> cmbStatus = new JComboBox<>(
            new String[] {Pengguna.AKTIF, Pengguna.NONAKTIF});
    private final JTextField txtJabatan = new JTextField(20);
    private final JTextField txtCari = new JTextField(22);
    private final JLabel lblCatatan = UiUtil.kotakInfo(" ");

    private final JButton btnSimpan = new TombolBiru("Simpan");
    private final JButton btnUbah = new TombolBiru("Perbarui");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnBaru = new JButton("Batal");
    private final JButton btnTambah = new TombolBiru("+ Tambah Pengguna");
    private final JButton btnEdit = new JButton("Ubah");
    private final DialogForm modal = new DialogForm();

    private final DefaultTableModel model = UiUtil.modelTabel(
            "No", "Nama Lengkap", "Username", "Peran", "Kelas / Jabatan", "Status");
    private final JTable tabel = UiUtil.tabel(model);

    private PanelForm form;
    private final JPanel tombolUtama = new JPanel(new java.awt.GridLayout(1, 1));

    public FrmPengguna() {
        super("Data Pengguna", true, true, true, true);
        setSize(1000, 600);

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        cari.add(new JLabel("Cari:"));
        cari.add(txtCari);
        JPanel kiri = new JPanel(new BorderLayout(0, 4));
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        aksi.add(btnTambah);
        aksi.add(btnEdit);
        aksi.add(btnHapus);
        JPanel bilah = new JPanel(new BorderLayout());
        bilah.add(aksi, BorderLayout.WEST);
        bilah.add(cari, BorderLayout.EAST);
        kiri.add(bilah, BorderLayout.NORTH);
        kiri.add(new JScrollPane(tabel), BorderLayout.CENTER);

        form = new PanelForm("Form Pengguna", 340);
        form.tambah("Nama Lengkap", txtNamaLengkap)
            .tambah("Username", txtUsername)
            .tambah("Kata Sandi", txtSandi)
            .tambah("Peran", cmbPeran)
            .tambah("Kelas (untuk Peminjam)", cmbKelas)
            .tambah("Jabatan (untuk Admin/Petugas)", txtJabatan)
            .tambah("Status", cmbStatus)
            .tambahKomponen(lblCatatan)
            .tambahTombol(tombolUtama, btnBaru)
            .selesai();

        getContentPane().setLayout(new BorderLayout(16, 16));
        UiUtil.halaman(this);
        getContentPane().add(UiUtil.kartu("Daftar Pengguna", kiri), BorderLayout.CENTER);


        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBaru.addActionListener(e -> modal.tutup());
        btnTambah.addActionListener(e -> bukaTambah());
        btnEdit.addActionListener(e -> bukaUbah());
        tabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) bukaUbah();
            }
        });
        cmbPeran.addActionListener(e -> aturKelasAktif());
        UiUtil.saatBerubah(txtCari, this::muat);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) pilihBaris();
        });
        addInternalFrameListener(new InternalFrameAdapter() {
            @Override
            public void internalFrameActivated(InternalFrameEvent e) {
                muatKelas();
                muat();
            }
        });

        muatKelas();
        muat();
        baru();
    }

    // ------------------------------------------------------------------ data

    private void muat() {
        try {
            List<Pengguna> data = dao.cari(txtCari.getText().trim());
            daftar.clear();
            daftar.addAll(data);
            model.setRowCount(0);
            int no = 1;
            for (Pengguna p : daftar) {
                model.addRow(new Object[] {no++, p.getNamaLengkap(), p.getNamaPengguna(), p.getPeran(),
                    kelasAtauJabatan(p), p.getStatus()});
            }
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
        }
    }

    /** Mengisi pilihan kelas dari tabel kelas (master); pilihan yang sedang aktif dipertahankan. */
    private void muatKelas() {
        Object dipilih = cmbKelas.getSelectedItem();
        try {
            List<Kelas> data = kelasDAO.getAll();
            cmbKelas.removeAllItems();
            cmbKelas.addItem(PILIH);
            for (Kelas k : data) cmbKelas.addItem(k.getNamaKelas());
            if (dipilih != null) cmbKelas.setSelectedItem(dipilih);
            if (cmbKelas.getSelectedIndex() < 0) cmbKelas.setSelectedIndex(0);
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
        }
    }

    /** Kelas hanya relevan untuk Peminjam; jabatan hanya untuk Admin dan Petugas Piket. */
    private void aturKelasAktif() {
        boolean peminjam = Pengguna.PEMINJAM.equals(cmbPeran.getSelectedItem());
        cmbKelas.setEnabled(peminjam);
        txtJabatan.setEnabled(!peminjam);
        if (!peminjam) cmbKelas.setSelectedIndex(0);
        else txtJabatan.setText("");
    }

    /** Menampilkan petunjuk di kotak biru (teks turun baris agar tidak terpotong). */
    private void catatan(String teks) {
        lblCatatan.setText("<html><body style='width:270px'>" + teks + "</body></html>");
    }

    private static String kelasAtauJabatan(Pengguna p) {
        if (Pengguna.PEMINJAM.equals(p.getPeran())) return p.getKelas() == null ? "-" : p.getKelas();
        return p.getJabatan() == null || p.getJabatan().trim().isEmpty() ? "-" : p.getJabatan();
    }

    private void aturKelas(String kelas) {
        cmbKelas.setSelectedIndex(0);
        if (kelas == null) return;
        boolean ada = false;
        for (int i = 0; i < cmbKelas.getItemCount(); i++) {
            if (kelas.equals(cmbKelas.getItemAt(i))) ada = true;
        }
        if (!ada) cmbKelas.addItem(kelas); // kelas lama yang belum ada di master tetap bisa tampil
        cmbKelas.setSelectedItem(kelas);
    }

    private void baru() {
        tabel.clearSelection();
        idTerpilih = null;
        txtNamaLengkap.setText("");
        txtUsername.setText("");
        txtSandi.setText("");
        cmbPeran.setSelectedItem(Pengguna.PEMINJAM);
        cmbKelas.setSelectedIndex(0);
        txtJabatan.setText("");
        cmbStatus.setSelectedItem(Pengguna.AKTIF);
        aturKelasAktif();
        catatan("Kata sandi wajib diisi untuk pengguna baru.");
        btnSimpan.setEnabled(true);
        btnUbah.setEnabled(false);
        btnEdit.setEnabled(false);
        btnHapus.setEnabled(false);
        txtNamaLengkap.requestFocus();
    }

    private void pilihBaris() {
        int r = tabel.getSelectedRow();
        btnEdit.setEnabled(r >= 0);
        btnHapus.setEnabled(r >= 0);
        if (r < 0 || r >= daftar.size()) return;
        Pengguna p = daftar.get(r);
        idTerpilih = p.getIdPengguna();
        txtNamaLengkap.setText(p.getNamaLengkap());
        txtUsername.setText(p.getNamaPengguna());
        txtSandi.setText("");
        cmbPeran.setSelectedItem(p.getPeran());
        aturKelasAktif();
        aturKelas(p.getKelas());
        txtJabatan.setText(p.getJabatan() == null ? "" : p.getJabatan());
        cmbStatus.setSelectedItem(p.getStatus());
        catatan("Kosongkan kata sandi jika tidak ingin menggantinya.");
        btnSimpan.setEnabled(false);
        btnUbah.setEnabled(true);
        btnHapus.setEnabled(true);
    }

    /** Validasi seluruh isian; mengembalikan Pengguna atau null bila ada yang tidak valid. */
    private Pengguna ambilInput(boolean baru) {
        String nama = txtNamaLengkap.getText().trim();
        String username = txtUsername.getText().trim();
        String sandi = new String(txtSandi.getPassword());

        if (nama.isEmpty()) {
            UiUtil.peringatan(this, "Nama lengkap wajib diisi.");
            txtNamaLengkap.requestFocus();
            return null;
        }
        if (nama.length() > 60) {
            UiUtil.peringatan(this, "Nama lengkap maksimal 60 karakter.");
            return null;
        }
        if (username.isEmpty()) {
            UiUtil.peringatan(this, "Username wajib diisi.");
            txtUsername.requestFocus();
            return null;
        }
        if (username.length() > 30 || username.contains(" ")) {
            UiUtil.peringatan(this, "Username maksimal 30 karakter dan tidak boleh mengandung spasi.");
            txtUsername.requestFocus();
            return null;
        }
        if (baru && sandi.isEmpty()) {
            UiUtil.peringatan(this, "Kata sandi wajib diisi.");
            txtSandi.requestFocus();
            return null;
        }
        if (!sandi.isEmpty() && sandi.length() < 5) {
            UiUtil.peringatan(this, "Kata sandi minimal 5 karakter.");
            txtSandi.requestFocus();
            return null;
        }

        String peran = String.valueOf(cmbPeran.getSelectedItem());
        String kelas = null;
        if (Pengguna.PEMINJAM.equals(peran)) {
            if (cmbKelas.getSelectedIndex() <= 0) {
                UiUtil.peringatan(this, "Kelas wajib dipilih untuk peran Peminjam.");
                cmbKelas.requestFocus();
                return null;
            }
            kelas = String.valueOf(cmbKelas.getSelectedItem());
        }

        String jabatan = txtJabatan.getText().trim();
        if (!Pengguna.PEMINJAM.equals(peran) && jabatan.length() > 60) {
            UiUtil.peringatan(this, "Jabatan maksimal 60 karakter.");
            txtJabatan.requestFocus();
            return null;
        }

        try {
            if (dao.namaSudahDipakai(username, idTerpilih)) {
                UiUtil.peringatan(this, "Username \"" + username + "\" sudah dipakai pengguna lain.");
                return null;
            }
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
            return null;
        }

        Pengguna p = new Pengguna();
        p.setIdPengguna(idTerpilih);
        p.setNamaLengkap(nama);
        p.setNamaPengguna(username);
        p.setPeran(peran);
        p.setKelas(kelas);
        p.setJabatan(Pengguna.PEMINJAM.equals(peran) || jabatan.isEmpty() ? null : jabatan);
        p.setStatus(String.valueOf(cmbStatus.getSelectedItem()));
        return p;
    }

    private void bukaTambah() {
        baru();
        tombolUtama.removeAll();
        tombolUtama.add(btnSimpan);
        modal.buka(this, "Tambah Pengguna", form);
    }

    private void bukaUbah() {
        if (tabel.getSelectedRow() < 0) return;
        pilihBaris(); // muat ulang isian, membuang perubahan yang tadi dibatalkan
        tombolUtama.removeAll();
        tombolUtama.add(btnUbah);
        modal.buka(this, "Ubah Pengguna", form);
    }

    private void simpan() {
        Pengguna p = ambilInput(true);
        if (p == null) return;
        try {
            p.setIdPengguna(dao.generateId());
            dao.tambah(p, new String(txtSandi.getPassword()));
            UiUtil.info(this, "Pengguna " + p.getNamaLengkap() + " berhasil disimpan.");
            muat();
            modal.tutup();
            baru();
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
        }
    }

    private void ubah() {
        Pengguna p = ambilInput(false);
        if (p == null) return;
        if (p.getIdPengguna().equals(Session.getIdPengguna())
                && (!Pengguna.ADMIN.equals(p.getPeran()) || !p.isAktif())) {
            UiUtil.peringatan(this, "Akun yang sedang Anda pakai harus tetap berperan Admin dan berstatus Aktif.");
            return;
        }
        try {
            dao.ubah(p, new String(txtSandi.getPassword()));
            UiUtil.info(this, "Data pengguna berhasil diubah.");
            muat();
            modal.tutup();
            baru();
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
        }
    }

    private void hapus() {
        if (tabel.getSelectedRow() < 0) return;
        pilihBaris();
        if (idTerpilih == null) return;
        if (idTerpilih.equals(Session.getIdPengguna())) {
            UiUtil.peringatan(this, "Akun yang sedang digunakan tidak dapat dihapus.");
            return;
        }
        if (!UiUtil.konfirmasi(this, "Hapus pengguna " + txtNamaLengkap.getText() + "?")) return;
        try {
            dao.hapus(idTerpilih);
            UiUtil.info(this, "Pengguna berhasil dihapus.");
            muat();
            baru();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                UiUtil.peringatan(this, "Pengguna ini sudah memiliki riwayat transaksi sehingga tidak dapat dihapus.\n"
                        + "Ubah statusnya menjadi Nonaktif agar tidak bisa login.");
            } else {
                UiUtil.errorDb(this, e);
            }
        }
    }
}
