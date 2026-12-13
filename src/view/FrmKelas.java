package view;

import dao.KelasDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;
import javax.swing.table.DefaultTableModel;
import model.Kelas;
import util.TombolBiru;
import util.UiUtil;

/** CRUD data kelas (tingkat + jurusan) dengan pencarian real-time. */
public class FrmKelas extends JInternalFrame {
    private final KelasDAO dao = new KelasDAO();

    private final JTextField txtId = new JTextField(10);
    private final JComboBox<String> cmbTingkat = new JComboBox<>(new String[] {"X", "XI", "XII"});
    private final JTextField txtJurusan = new JTextField(14);
    private final JTextField txtCari = new JTextField(22);

    private final JButton btnSimpan = new TombolBiru("Simpan");
    private final JButton btnUbah = new TombolBiru("Perbarui");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnBaru = new JButton("Batal");
    private final JButton btnTambah = new TombolBiru("+ Tambah Kelas");
    private final JButton btnEdit = new JButton("Ubah");
    private final DialogForm modal = new DialogForm();

    private final DefaultTableModel model = UiUtil.modelTabel(
            "ID Kelas", "Tingkat", "Jurusan", "Nama Kelas", "Jumlah Pengguna");
    private final JTable tabel = UiUtil.tabel(model);

    private PanelForm form;
    private final JPanel tombolUtama = new JPanel(new java.awt.GridLayout(1, 1));

    public FrmKelas() {
        super("Data Kelas", true, true, true, true);
        setSize(800, 520);

        txtId.setEditable(false);

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        cari.add(new JLabel("Cari kelas:"));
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

        form = new PanelForm("Form Kelas", 320);
        form.tambah("ID Kelas", txtId)
            .tambah("Tingkat", cmbTingkat)
            .tambah("Jurusan", txtJurusan)
            .tambahTombol(tombolUtama, btnBaru)
            .selesai();

        getContentPane().setLayout(new BorderLayout(16, 16));
        UiUtil.halaman(this);
        getContentPane().add(UiUtil.kartu("Daftar Kelas", kiri), BorderLayout.CENTER);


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
        UiUtil.saatBerubah(txtCari, this::muat);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) pilihBaris();
        });
        addInternalFrameListener(new InternalFrameAdapter() {
            @Override
            public void internalFrameActivated(InternalFrameEvent e) {
                muat();
            }
        });

        muat();
        baru();
    }

    private void muat() {
        try {
            List<Kelas> data = dao.cari(txtCari.getText().trim());
            model.setRowCount(0);
            for (Kelas k : data) {
                model.addRow(new Object[] {k.getIdKelas(), k.getTingkat(), k.getJurusan(),
                    k.getNamaKelas(), k.getJumlahPengguna()});
            }
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
        }
    }

    private void baru() {
        tabel.clearSelection();
        try {
            txtId.setText(dao.generateId());
        } catch (SQLException e) {
            txtId.setText("");
            UiUtil.errorDb(this, e);
        }
        cmbTingkat.setSelectedIndex(0);
        txtJurusan.setText("");
        btnSimpan.setEnabled(true);
        btnUbah.setEnabled(false);
        btnEdit.setEnabled(false);
        btnHapus.setEnabled(false);
        txtJurusan.requestFocus();
    }

    private void pilihBaris() {
        int r = tabel.getSelectedRow();
        btnEdit.setEnabled(r >= 0);
        btnHapus.setEnabled(r >= 0);
        if (r < 0) return;
        txtId.setText(String.valueOf(model.getValueAt(r, 0)));
        cmbTingkat.setSelectedItem(String.valueOf(model.getValueAt(r, 1)));
        txtJurusan.setText(String.valueOf(model.getValueAt(r, 2)));
        btnSimpan.setEnabled(false);
        btnUbah.setEnabled(true);
        btnHapus.setEnabled(true);
    }

    /** Validasi input; mengembalikan Kelas atau null bila ada yang tidak valid. */
    private Kelas ambilInput() {
        String jurusan = txtJurusan.getText().trim().toUpperCase();
        if (jurusan.isEmpty()) {
            UiUtil.peringatan(this, "Jurusan wajib diisi.");
            txtJurusan.requestFocus();
            return null;
        }
        if (jurusan.length() > 10 || jurusan.contains(" ")) {
            UiUtil.peringatan(this, "Jurusan maksimal 10 karakter dan tidak boleh mengandung spasi.");
            txtJurusan.requestFocus();
            return null;
        }
        String tingkat = String.valueOf(cmbTingkat.getSelectedItem());
        try {
            if (dao.sudahAda(tingkat, jurusan, txtId.getText())) {
                UiUtil.peringatan(this, "Kelas " + tingkat + " " + jurusan + " sudah terdaftar.");
                return null;
            }
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
            return null;
        }
        return new Kelas(txtId.getText(), tingkat, jurusan);
    }

    private void bukaTambah() {
        baru();
        tombolUtama.removeAll();
        tombolUtama.add(btnSimpan);
        modal.buka(this, "Tambah Kelas", form);
    }

    private void bukaUbah() {
        if (tabel.getSelectedRow() < 0) return;
        pilihBaris(); // muat ulang isian, membuang perubahan yang tadi dibatalkan
        tombolUtama.removeAll();
        tombolUtama.add(btnUbah);
        modal.buka(this, "Ubah Kelas", form);
    }

    private void simpan() {
        Kelas k = ambilInput();
        if (k == null) return;
        try {
            dao.tambah(k);
            UiUtil.info(this, "Kelas " + k.getNamaKelas() + " berhasil disimpan.");
            muat();
            modal.tutup();
            baru();
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
        }
    }

    private void ubah() {
        Kelas k = ambilInput();
        if (k == null) return;
        try {
            dao.ubah(k);
            UiUtil.info(this, "Kelas berhasil diubah menjadi " + k.getNamaKelas()
                    + ".\nNama kelas pada data pengguna ikut diperbarui.");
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
        String id = txtId.getText();
        if (!UiUtil.konfirmasi(this, "Hapus kelas " + cmbTingkat.getSelectedItem() + " "
                + txtJurusan.getText() + "?")) return;
        try {
            dao.hapus(id);
            UiUtil.info(this, "Kelas berhasil dihapus.");
            muat();
            baru();
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
        }
    }
}
