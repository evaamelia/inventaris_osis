package view;

import dao.PeminjamanDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JInternalFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;
import javax.swing.table.DefaultTableModel;
import model.Peminjaman;
import model.PeminjamanDetail;
import util.UiUtil;

/**
 * Kerangka bersama form transaksi berdasarkan status: satu tabel transaksi (barang diringkas
 * dalam kolom "Barang") dan panel tombol. Dipakai oleh FrmValidasi, FrmBarangKeluar, dan
 * FrmPengembalian.
 */
public class FrmTransaksiBase extends JInternalFrame {
    protected final PeminjamanDAO dao = new PeminjamanDAO();
    protected final List<Peminjaman> daftar = new ArrayList<>();

    protected final DefaultTableModel modelMaster = UiUtil.modelTabel(
            "No", "Peminjam", "Kelas", "Barang", "Keperluan", "Tgl Pengajuan", "Tgl Pinjam",
            "Rencana Kembali");
    protected final JTable tabelMaster = UiUtil.tabelLebar(modelMaster);
    protected final JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private final JPanel panelAtas = new JPanel(new BorderLayout(0, 10));
    private boolean sedangMemuat;

    protected FrmTransaksiBase(String judul, String status) {
        super(judul, true, true, true, true);

        JButton btnMuat = new JButton("Muat Ulang");
        btnMuat.addActionListener(e -> muat());
        JPanel deret = new JPanel(new BorderLayout());
        deret.add(panelTombol, BorderLayout.CENTER);
        deret.add(btnMuat, BorderLayout.EAST);
        panelAtas.add(deret, BorderLayout.CENTER);

        JPanel isi = new JPanel(new BorderLayout(0, 12));
        isi.add(panelAtas, BorderLayout.NORTH);
        isi.add(new JScrollPane(tabelMaster), BorderLayout.CENTER);

        getContentPane().setLayout(new BorderLayout(16, 16));
        UiUtil.halaman(this);
        getContentPane().add(UiUtil.kartu("Transaksi berstatus " + status, isi), BorderLayout.CENTER);
        setSize(820, 560);
        this.statusDicari = status;


        tabelMaster.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !sedangMemuat) saatPilihanBerubah(pilihanSaatIni());
        });
        addInternalFrameListener(new InternalFrameAdapter() {
            @Override
            public void internalFrameActivated(InternalFrameEvent e) {
                muat();
            }
        });
    }

    private final String statusDicari;

    /** Menampilkan petunjuk singkat di bawah deretan tombol. */
    protected void setPetunjuk(String teks) {
        panelAtas.add(UiUtil.kotakInfo(teks), BorderLayout.SOUTH);
        panelAtas.revalidate();
    }

    /** Memuat ulang daftar transaksi; pilihan sebelumnya dipertahankan bila masih ada. */
    public void muat() {
        Peminjaman lama = pilihanSaatIni();
        sedangMemuat = true;
        try {
            List<Peminjaman> data = dao.getByStatus(statusDicari);
            daftar.clear();
            modelMaster.setRowCount(0);
            int pilih = -1;
            for (Peminjaman p : data) {
                p.setDaftarDetail(dao.getDetail(p.getNoPeminjaman()));
                StringBuilder barang = new StringBuilder();
                for (PeminjamanDetail d : p.getDaftarDetail()) {
                    if (barang.length() > 0) barang.append(", ");
                    barang.append(d.getNamaBarang()).append(" (").append(d.getJumlah()).append(")");
                }
                if (lama != null && p.getNoPeminjaman().equals(lama.getNoPeminjaman())) pilih = daftar.size();
                daftar.add(p);
                modelMaster.addRow(new Object[] {p.getNoPeminjaman(), p.getNamaPeminjam(), p.getKelas(),
                    barang.toString(), p.getKeperluan(), UiUtil.tgl(p.getTglPengajuan()),
                    UiUtil.tgl(p.getTglPinjam()), UiUtil.tgl(p.getTglRencanaKembali())});
            }
            if (pilih >= 0) tabelMaster.setRowSelectionInterval(pilih, pilih);
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
        } finally {
            sedangMemuat = false;
        }
        saatPilihanBerubah(pilihanSaatIni());
    }

    private Peminjaman pilihanSaatIni() {
        int r = tabelMaster.getSelectedRow();
        return (r < 0 || r >= daftar.size()) ? null : daftar.get(r);
    }

    /** Dipanggil setiap kali transaksi yang dipilih berubah (null = tidak ada pilihan). */
    protected void saatPilihanBerubah(Peminjaman p) { }

    /** Transaksi yang dipilih; menampilkan peringatan dan mengembalikan null jika belum memilih. */
    protected Peminjaman terpilih() {
        Peminjaman p = pilihanSaatIni();
        if (p == null) UiUtil.peringatan(this, "Pilih salah satu transaksi pada daftar terlebih dahulu.");
        return p;
    }
}
