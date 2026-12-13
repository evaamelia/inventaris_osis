package view;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.io.File;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JInternalFrame;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;
import util.LaporanUtil;
import util.Session;
import util.UiUtil;

/** Memilih jenis laporan, mengatur periode, menampilkan preview, dan mengekspor ke PDF. */
public class FrmLaporan extends JInternalFrame {
    private static final String[] JENIS = {
        "Rekapitulasi Peminjaman per Periode",
        "Barang Belum Dikembalikan (Jatuh Tempo)",
        "Kondisi dan Frekuensi Penggunaan Barang"
    };
    private static final String[] TEMPLATE = {
        "rekap_peminjaman.jrxml", "belum_kembali.jrxml", "kondisi_barang.jrxml"
    };
    private static final String[] NAMA_PDF = {
        "rekap_peminjaman", "barang_belum_kembali", "kondisi_frekuensi_barang"
    };
    private static final String[] KETERANGAN = {
        "REKAPITULASI PEMINJAMAN PER PERIODE\n\n"
            + "Menampilkan seluruh transaksi peminjaman yang tanggal pinjamnya berada pada rentang "
            + "tanggal yang dipilih: peminjam, kelas, barang, keperluan, tanggal pinjam, rencana dan "
            + "realisasi kembali, hari terlambat, petugas, status, catatan kondisi, denda, dan sanksi. "
            + "Total transaksi, unit rusak, dan denda ditampilkan di akhir laporan.\n\n"
            + "Cara pakai:\n"
            + "1. Pilih tanggal awal dan tanggal akhir pada panel kiri.\n"
            + "2. Klik \"Preview\" untuk melihat laporan, atau \"Ekspor PDF\" untuk menyimpannya.",
        "BARANG BELUM DIKEMBALIKAN (JATUH TEMPO)\n\n"
            + "Menampilkan transaksi berstatus Dipinjam yang sudah melewati tanggal rencana kembali, "
            + "beserta jumlah hari keterlambatan. Laporan ini dihitung berdasarkan tanggal hari ini "
            + "sehingga tidak memerlukan filter tanggal.\n\n"
            + "Cara pakai:\n"
            + "Klik \"Preview\" untuk melihat laporan, atau \"Ekspor PDF\" untuk menyimpannya.",
        "KONDISI DAN FREKUENSI PENGGUNAAN BARANG\n\n"
            + "Merekap setiap jenis barang inventaris: jumlah unit baik, jumlah unit rusak, stok "
            + "tersedia, status dapat dipinjam, serta berapa kali barang tersebut dipinjam. "
            + "Total keseluruhan ditampilkan di akhir laporan.\n\n"
            + "Cara pakai:\n"
            + "Klik \"Preview\" untuk melihat laporan, atau \"Ekspor PDF\" untuk menyimpannya."
    };

    private final JComboBox<String> cmbJenis = new JComboBox<>(JENIS);
    private final JSpinner spAwal = UiUtil.spinnerTanggal(LocalDate.now().withDayOfMonth(1));
    private final JSpinner spAkhir = UiUtil.spinnerTanggal(LocalDate.now());
    private final JButton btnPreview = new util.TombolBiru("Preview");
    private final JButton btnPdf = new JButton("Ekspor PDF");
    private final JTextArea txtKeterangan = new JTextArea();

    public FrmLaporan(int jenisAwal) {
        super("Laporan", true, true, true, true);
        setSize(800, 500);

        spAwal.setPreferredSize(new java.awt.Dimension(140, 30));
        spAkhir.setPreferredSize(new java.awt.Dimension(140, 30));

        PanelForm form = new PanelForm("Parameter laporan", 360);
        form.tambah("Jenis Laporan", cmbJenis)
            .tambah("Dari Tanggal Pinjam", spAwal)
            .tambah("Sampai Tanggal Pinjam", spAkhir)
            .tambahTombol(btnPreview, btnPdf)
            .selesai();

        txtKeterangan.setEditable(false);
        txtKeterangan.setLineWrap(true);
        txtKeterangan.setWrapStyleWord(true);
        txtKeterangan.setFont(new javax.swing.JLabel().getFont().deriveFont(16f));
        JScrollPane sp = new JScrollPane(txtKeterangan);

        getContentPane().setLayout(new BorderLayout(16, 16));
        UiUtil.halaman(this);
        getContentPane().add(form.bungkus(), BorderLayout.WEST);
        javax.swing.JPanel kartu = UiUtil.kartu("Keterangan laporan", sp);
        sp.setBorder(BorderFactory.createEmptyBorder());
        getContentPane().add(kartu, BorderLayout.CENTER);

        cmbJenis.addActionListener(e -> aturFilter());
        btnPreview.addActionListener(e -> preview());
        btnPdf.addActionListener(e -> eksporPdf());

        pilihJenis(jenisAwal);
    }

    /** Dipanggil FrmUtama saat menu laporan yang berbeda dipilih. */
    public void pilihJenis(int indeks) {
        if (indeks >= 0 && indeks < JENIS.length) cmbJenis.setSelectedIndex(indeks);
        aturFilter();
    }

    private void aturFilter() {
        int idx = cmbJenis.getSelectedIndex();
        boolean perluTanggal = idx == 0;
        spAwal.setEnabled(perluTanggal);
        spAkhir.setEnabled(perluTanggal);
        if (idx >= 0) txtKeterangan.setText(KETERANGAN[idx]);
        txtKeterangan.setCaretPosition(0);
    }

    /** Membuat JasperPrint sesuai pilihan; null jika parameter tidak valid. */
    private JasperPrint buatLaporan() throws Exception {
        int idx = cmbJenis.getSelectedIndex();
        Map<String, Object> param = new HashMap<>();
        param.put("DICETAK_OLEH", Session.getNamaPengguna());

        if (idx == 0) {
            LocalDate awal = UiUtil.ambilTanggal(spAwal);
            LocalDate akhir = UiUtil.ambilTanggal(spAkhir);
            if (akhir.isBefore(awal)) {
                UiUtil.peringatan(this, "Tanggal akhir tidak boleh sebelum tanggal awal.");
                return null;
            }
            param.put("TGL_AWAL", java.sql.Date.valueOf(awal));
            param.put("TGL_AKHIR", java.sql.Date.valueOf(akhir));
        }
        return LaporanUtil.isi(TEMPLATE[idx], param);
    }

    private void preview() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            JasperPrint jp = buatLaporan();
            if (jp == null) return;
            JasperViewer viewer = new JasperViewer(jp, false);
            viewer.setTitle("Preview - " + cmbJenis.getSelectedItem());
            viewer.setExtendedState(java.awt.Frame.MAXIMIZED_BOTH);
            viewer.setVisible(true);
        } catch (Exception e) {
            UiUtil.error(this, "Gagal membuat laporan:\n" + e.getMessage());
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void eksporPdf() {
        int idx = cmbJenis.getSelectedIndex();
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Simpan Laporan sebagai PDF");
        fc.setFileFilter(new FileNameExtensionFilter("Dokumen PDF (*.pdf)", "pdf"));
        fc.setSelectedFile(new File(NAMA_PDF[idx] + "_" + LocalDate.now() + ".pdf"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = fc.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getAbsolutePath() + ".pdf");
        }
        if (file.exists() && !UiUtil.konfirmasi(this, "File sudah ada. Timpa file ini?")) return;

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            JasperPrint jp = buatLaporan();
            if (jp == null) return;
            JasperExportManager.exportReportToPdfFile(jp, file.getAbsolutePath());
            UiUtil.info(this, "Laporan berhasil diekspor ke:\n" + file.getAbsolutePath());
        } catch (Exception e) {
            UiUtil.error(this, "Gagal mengekspor laporan:\n" + e.getMessage());
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }
}
