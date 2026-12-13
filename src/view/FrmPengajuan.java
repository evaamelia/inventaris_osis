package view;

import dao.BarangDAO;
import dao.PeminjamanDAO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;
import javax.swing.table.DefaultTableModel;
import model.Barang;
import model.Peminjaman;
import model.PeminjamanDetail;
import util.Session;
import util.TombolBiru;
import util.UiUtil;

/**
 * Pengajuan peminjaman oleh Peminjam. Kiri: tabel barang tersedia. Kanan: form pengajuan.
 * Pilih barang, isi jumlah dan tanggal, lalu klik Ajukan. Stok belum berkurang saat berstatus Pending.
 */
public class FrmPengajuan extends JInternalFrame {
    private final BarangDAO barangDAO = new BarangDAO();
    private final PeminjamanDAO peminjamanDAO = new PeminjamanDAO();

    private final JTextField txtCari = new JTextField(20);
    private final DefaultTableModel modelBarang = UiUtil.modelTabel("ID Barang", "Nama Barang", "Stok Tersedia");
    private final JTable tabelBarang = UiUtil.tabel(modelBarang);
    private List<Barang> daftarBarang = new ArrayList<>();

    private final JLabel lblBarang = new JLabel("Belum ada barang dipilih");
    private final JTextField txtJumlah = new JTextField(8);
    private final JTextArea txtKeperluan = new JTextArea(4, 20);
    private final JSpinner spTglPinjam = UiUtil.spinnerTanggal(LocalDate.now());
    private final JSpinner spTglKembali = UiUtil.spinnerTanggal(LocalDate.now().plusDays(1));
    private final JButton btnAjukan = new TombolBiru("Ajukan");
    private final JButton btnBuka = new TombolBiru("+ Ajukan Peminjaman");
    private final JButton btnBatal = new JButton("Batal");
    private final DialogForm modal = new DialogForm();
    private PanelForm form;
    private Barang dipilih; // barang yang sedang diisi di modal

    public FrmPengajuan() {
        super("Ajukan Peminjaman", true, true, true, true);
        setSize(1100, 600);

        // --- Kiri: tabel barang tersedia + pencarian
        JPanel cari = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        cari.add(new JLabel("Cari barang:"));
        cari.add(txtCari);
        JPanel panelBarang = new JPanel(new BorderLayout());
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        aksi.add(btnBuka);
        JPanel bilah = new JPanel(new BorderLayout());
        bilah.add(aksi, BorderLayout.WEST);
        bilah.add(cari, BorderLayout.EAST);
        panelBarang.add(bilah, BorderLayout.NORTH);
        panelBarang.add(new JScrollPane(tabelBarang), BorderLayout.CENTER);

        // --- Kanan: form pengajuan
        getContentPane().setLayout(new BorderLayout(16, 16));
        UiUtil.halaman(this);
        getContentPane().add(UiUtil.kartu("Barang tersedia (klik satu baris untuk memilih)", panelBarang), BorderLayout.CENTER);
        buatForm();

        UiUtil.saatBerubah(txtCari, this::muatBarang);
        tabelBarang.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) perbaruiPilihan();
        });
        spTglPinjam.addChangeListener(e -> aturBatasKembali());
        btnAjukan.addActionListener(e -> ajukan());
        btnBatal.addActionListener(e -> modal.tutup());
        btnBuka.addActionListener(e -> bukaForm());
        tabelBarang.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) bukaForm();
            }
        });
        addInternalFrameListener(new InternalFrameAdapter() {
            @Override
            public void internalFrameActivated(InternalFrameEvent e) {
                muatBarang(); // stok bisa berubah karena transaksi lain
            }
        });

        aturBatasKembali();
        muatBarang();
    }

    private void buatForm() {
        spTglPinjam.setPreferredSize(new Dimension(150, 30));
        spTglKembali.setPreferredSize(new Dimension(150, 30));
        txtKeperluan.setLineWrap(true);
        txtKeperluan.setWrapStyleWord(true);

        JPanel tanggal = new JPanel(new GridLayout(1, 2, 12, 0));
        tanggal.add(UiUtil.kolomField("Tanggal Pinjam", spTglPinjam));
        tanggal.add(UiUtil.kolomField("Rencana Kembali", spTglKembali));

        form = new PanelForm("Form Pengajuan", 470);
        form.tambah("Peminjam", new JLabel(Session.getNamaLengkap() + "  (" + Session.getKelas() + ")"))
         .tambah("Barang yang dipilih", lblBarang)
         .tambah("Jumlah", txtJumlah)
         .tambah("Keperluan (wajib diisi)", areaKeperluan())
         .tambahKomponen(tanggal)
         .tambahKomponen(UiUtil.kotakInfo("Masa peminjaman maksimal " + Peminjaman.MAKS_HARI_PINJAM
                 + " hari dari tanggal pinjam.", 330))
         .tambahTombol(btnAjukan, btnBatal)
         .selesai();
    }

    private JScrollPane areaKeperluan() {
        JScrollPane sp = new JScrollPane(txtKeperluan);
        sp.setMinimumSize(new Dimension(100, 100));
        sp.setPreferredSize(new Dimension(100, 100));
        return sp;
    }

    private static Date keDate(LocalDate d) {
        return Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    /** Rencana kembali dibatasi: tidak sebelum tanggal pinjam dan paling lambat MAKS_HARI_PINJAM hari sesudahnya. */
    private void aturBatasKembali() {
        LocalDate pinjam = UiUtil.ambilTanggal(spTglPinjam);
        LocalDate min = pinjam;
        LocalDate max = pinjam.plusDays(Peminjaman.MAKS_HARI_PINJAM);
        SpinnerDateModel m = (SpinnerDateModel) spTglKembali.getModel();
        m.setStart(keDate(min));
        m.setEnd(keDate(max));
        LocalDate sekarang = UiUtil.ambilTanggal(spTglKembali);
        if (sekarang.isBefore(min) || sekarang.isAfter(max)) {
            UiUtil.setTanggal(spTglKembali, pinjam.plusDays(1));
        }
    }

    private void muatBarang() {
        try {
            daftarBarang = barangDAO.getTersedia(txtCari.getText().trim());
            modelBarang.setRowCount(0);
            for (Barang b : daftarBarang) {
                modelBarang.addRow(new Object[] {b.getIdBarang(), b.getNamaBarang(), b.getStokTersedia()});
            }
            perbaruiPilihan();
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
        }
    }

    private Barang barangTerpilih() {
        int r = tabelBarang.getSelectedRow();
        return (r < 0 || r >= daftarBarang.size()) ? null : daftarBarang.get(r);
    }

    private void perbaruiPilihan() {
        Barang b = dipilih != null ? dipilih : barangTerpilih();
        lblBarang.setText(b == null ? "Belum ada barang dipilih"
                : b.getNamaBarang() + "  (stok " + b.getStokTersedia() + ")");
    }

    private void bukaForm() {
        dipilih = barangTerpilih();
        if (dipilih == null) {
            UiUtil.peringatan(this, "Pilih dulu barang pada tabel.");
            return;
        }
        perbaruiPilihan();
        txtJumlah.setText("");
        txtKeperluan.setText("");
        modal.buka(this, "Ajukan Peminjaman", form);
        dipilih = null;
    }

    private void ajukan() {
        Barang b = dipilih;
        if (b == null) return;
        Integer jml = UiUtil.parseInt(txtJumlah.getText());
        if (jml == null || jml <= 0) {
            UiUtil.peringatan(this, "Jumlah harus berupa angka bulat lebih dari 0.");
            txtJumlah.requestFocus();
            return;
        }
        if (jml > b.getStokTersedia()) {
            UiUtil.peringatan(this, "Jumlah melebihi stok tersedia.\nStok " + b.getNamaBarang() + ": "
                    + b.getStokTersedia() + ".");
            txtJumlah.requestFocus();
            return;
        }
        String keperluan = txtKeperluan.getText().trim();
        if (keperluan.isEmpty()) {
            UiUtil.peringatan(this, "Keperluan wajib diisi, mis. \"Lomba 17 Agustus di lapangan\".");
            txtKeperluan.requestFocus();
            return;
        }
        if (keperluan.length() > 200) {
            UiUtil.peringatan(this, "Keperluan maksimal 200 karakter (sekarang " + keperluan.length() + ").");
            txtKeperluan.requestFocus();
            return;
        }
        LocalDate pinjam = UiUtil.ambilTanggal(spTglPinjam);
        LocalDate kembali = UiUtil.ambilTanggal(spTglKembali);
        if (pinjam.isBefore(LocalDate.now())) {
            UiUtil.peringatan(this, "Tanggal pinjam tidak boleh sebelum hari ini.");
            return;
        }
        if (kembali.isBefore(pinjam)) {
            UiUtil.peringatan(this, "Tanggal rencana kembali tidak boleh sebelum tanggal pinjam.");
            return;
        }
        if (ChronoUnit.DAYS.between(pinjam, kembali) > Peminjaman.MAKS_HARI_PINJAM) {
            UiUtil.peringatan(this, "Masa peminjaman maksimal " + Peminjaman.MAKS_HARI_PINJAM + " hari.\n"
                    + "Tanggal rencana kembali paling lambat "
                    + UiUtil.tgl(pinjam.plusDays(Peminjaman.MAKS_HARI_PINJAM)) + ".");
            return;
        }
        if (!UiUtil.konfirmasi(this, "Ajukan peminjaman " + jml + " " + b.getNamaBarang() + "?")) return;

        Peminjaman p = new Peminjaman();
        p.setIdPeminjam(Session.getIdPengguna());
        p.setTglPinjam(pinjam);
        p.setTglRencanaKembali(kembali);
        p.setKeperluan(keperluan);
        List<PeminjamanDetail> detail = new ArrayList<>();
        detail.add(new PeminjamanDetail(b.getIdBarang(), b.getNamaBarang(), jml));
        p.setDaftarDetail(detail);
        try {
            String no = peminjamanDAO.ajukan(p);
            UiUtil.info(this, "Pengajuan berhasil dikirim dengan nomor " + no + ".\n"
                    + "Status: Pending (menunggu validasi Admin). Pantau di menu Peminjaman Saya.");
            txtJumlah.setText("");
            txtKeperluan.setText("");
            modal.tutup();
            muatBarang();
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
            muatBarang();
        }
    }
}
