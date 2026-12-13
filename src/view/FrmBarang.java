package view;

import dao.BarangDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;
import javax.swing.JInternalFrame;
import javax.swing.table.DefaultTableModel;
import model.Barang;
import util.TombolBiru;
import util.UiUtil;

/** CRUD data barang inventaris + pencarian real-time. */
public class FrmBarang extends JInternalFrame {
    private static final String JENIS_DAPAT = "Dapat Dipinjam";
    private static final String JENIS_ASET = "Aset Tetap";

    private final BarangDAO dao = new BarangDAO();

    private final JTextField txtId = new JTextField(10);
    private final JTextField txtNama = new JTextField(30);
    private final JTextField txtJumlahBaik = new JTextField(7);
    private final JTextField txtJumlahRusak = new JTextField(7);
    private final JComboBox<String> cmbDapat = new JComboBox<>(new String[] {JENIS_DAPAT, JENIS_ASET});
    private final JTextField txtCari = new JTextField(22);

    private final JButton btnSimpan = new TombolBiru("Simpan");
    private final JButton btnUbah = new TombolBiru("Perbarui");
    private final JButton btnHapus = new JButton("Hapus");
    private final JButton btnBaru = new JButton("Batal");
    private final JButton btnTambah = new TombolBiru("+ Tambah Barang");
    private final JButton btnEdit = new JButton("Ubah");
    private final DialogForm modal = new DialogForm();

    private final DefaultTableModel model = UiUtil.modelTabel(
            "ID Barang", "Nama Barang", "Jumlah Baik", "Jumlah Rusak", "Stok Tersedia", "Jenis Barang");
    private final JTable tabel = UiUtil.tabel(model);

    private PanelForm form;
    private final JPanel tombolUtama = new JPanel(new java.awt.GridLayout(1, 1));

    public FrmBarang() {
        super("Data Barang", true, true, true, true);
        setSize(800, 540);

        txtId.setEditable(false);

        JPanel cari = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        cari.add(new JLabel("Cari nama/ID barang:"));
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

        form = new PanelForm("Form Barang", 340);
        form.tambah("ID Barang", txtId)
            .tambah("Nama Barang", txtNama)
            .tambah("Jumlah Baik", txtJumlahBaik)
            .tambah("Jumlah Rusak", txtJumlahRusak)
            .tambah("Jenis Barang", cmbDapat)
            .tambahTombol(tombolUtama, btnBaru)
            .selesai();

        getContentPane().setLayout(new BorderLayout(16, 16));
        UiUtil.halaman(this);
        getContentPane().add(UiUtil.kartu("Daftar Barang", kiri), BorderLayout.CENTER);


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
            List<Barang> data = dao.cari(txtCari.getText().trim());
            model.setRowCount(0);
            for (Barang b : data) {
                model.addRow(new Object[] {b.getIdBarang(), b.getNamaBarang(), b.getJumlahBaik(),
                    b.getJumlahRusak(), b.getStokTersedia(), b.isDapatDipinjam() ? JENIS_DAPAT : JENIS_ASET});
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
        txtNama.setText("");
        txtJumlahBaik.setText("");
        txtJumlahRusak.setText("");
        cmbDapat.setSelectedIndex(0);
        btnSimpan.setEnabled(true);
        btnUbah.setEnabled(false);
        btnEdit.setEnabled(false);
        btnHapus.setEnabled(false);
        txtNama.requestFocus();
    }

    private void pilihBaris() {
        int r = tabel.getSelectedRow();
        btnEdit.setEnabled(r >= 0);
        btnHapus.setEnabled(r >= 0);
        if (r < 0) return;
        txtId.setText(String.valueOf(model.getValueAt(r, 0)));
        txtNama.setText(String.valueOf(model.getValueAt(r, 1)));
        txtJumlahBaik.setText(String.valueOf(model.getValueAt(r, 2)));
        txtJumlahRusak.setText(String.valueOf(model.getValueAt(r, 3)));
        cmbDapat.setSelectedItem(String.valueOf(model.getValueAt(r, 5)));
        btnSimpan.setEnabled(false);
        btnUbah.setEnabled(true);
        btnHapus.setEnabled(true);
    }

    /** Validasi input; mengembalikan Barang atau null bila ada yang tidak valid. */
    private Barang ambilInput() {
        String nama = txtNama.getText().trim();
        if (nama.isEmpty()) {
            UiUtil.peringatan(this, "Nama barang wajib diisi.");
            txtNama.requestFocus();
            return null;
        }
        if (nama.length() > 60) {
            UiUtil.peringatan(this, "Nama barang maksimal 60 karakter.");
            return null;
        }
        String teksBaik = txtJumlahBaik.getText().trim();
        if (teksBaik.isEmpty()) {
            UiUtil.peringatan(this, "Jumlah baik wajib diisi.");
            txtJumlahBaik.requestFocus();
            return null;
        }
        Integer baik = UiUtil.parseInt(teksBaik);
        if (baik == null || baik < 0) {
            UiUtil.peringatan(this, "Jumlah baik harus berupa angka bulat 0 atau lebih.");
            txtJumlahBaik.requestFocus();
            return null;
        }
        String teksRusak = txtJumlahRusak.getText().trim();
        if (teksRusak.isEmpty()) {
            UiUtil.peringatan(this, "Jumlah rusak wajib diisi (isi 0 jika tidak ada).");
            txtJumlahRusak.requestFocus();
            return null;
        }
        Integer rusak = UiUtil.parseInt(teksRusak);
        if (rusak == null || rusak < 0) {
            UiUtil.peringatan(this, "Jumlah rusak harus berupa angka bulat 0 atau lebih.");
            txtJumlahRusak.requestFocus();
            return null;
        }
        if (baik + rusak == 0) {
            UiUtil.peringatan(this, "Jumlah baik dan jumlah rusak tidak boleh sama-sama 0.");
            txtJumlahBaik.requestFocus();
            return null;
        }
        Barang b = new Barang();
        b.setIdBarang(txtId.getText());
        b.setNamaBarang(nama);
        b.setJumlahBaik(baik);
        b.setJumlahRusak(rusak);
        b.setStokTersedia(baik);
        b.setDapatDipinjam(JENIS_DAPAT.equals(cmbDapat.getSelectedItem()));
        return b;
    }

    private void bukaTambah() {
        baru();
        tombolUtama.removeAll();
        tombolUtama.add(btnSimpan);
        modal.buka(this, "Tambah Barang", form);
    }

    private void bukaUbah() {
        if (tabel.getSelectedRow() < 0) return;
        pilihBaris(); // muat ulang isian, membuang perubahan yang tadi dibatalkan
        tombolUtama.removeAll();
        tombolUtama.add(btnUbah);
        modal.buka(this, "Ubah Barang", form);
    }

    private void simpan() {
        Barang b = ambilInput();
        if (b == null) return;
        try {
            dao.tambah(b);
            UiUtil.info(this, "Barang " + b.getIdBarang() + " berhasil disimpan.");
            muat();
            modal.tutup();
            baru();
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
        }
    }

    private void ubah() {
        Barang b = ambilInput();
        if (b == null) return;
        try {
            dao.ubah(b);
            UiUtil.info(this, "Data barang " + b.getIdBarang() + " berhasil diubah.");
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
        if (!UiUtil.konfirmasi(this, "Hapus barang " + id + " - " + txtNama.getText() + "?")) return;
        try {
            dao.hapus(id);
            UiUtil.info(this, "Barang berhasil dihapus.");
            muat();
            baru();
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
        }
    }
}
