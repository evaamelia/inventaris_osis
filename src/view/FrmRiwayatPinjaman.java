package view;

import dao.PeminjamanDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JInternalFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;
import javax.swing.table.DefaultTableModel;
import model.Peminjaman;
import model.PeminjamanDetail;
import util.Session;
import util.UiUtil;

/** Riwayat pengajuan milik Peminjam yang sedang login beserta statusnya. */
public class FrmRiwayatPinjaman extends JInternalFrame {
    private final PeminjamanDAO dao = new PeminjamanDAO();
    private final List<Peminjaman> daftar = new ArrayList<>();

    private final DefaultTableModel modelMaster = UiUtil.modelTabel(
            "No", "Tgl Pengajuan", "Tgl Pinjam", "Rencana Kembali", "Tgl Kembali", "Status");
    private final JTable tabelMaster = UiUtil.tabel(modelMaster);
    private final DefaultTableModel modelDetail = UiUtil.modelTabel(
            "Barang", "Jumlah", "Jml Rusak", "Catatan Kondisi");
    private final JTable tabelDetail = UiUtil.tabel(modelDetail);

    public FrmRiwayatPinjaman() {
        super("Riwayat Pinjaman Saya", true, true, true, true);
        setSize(800, 540);

        JScrollPane spMaster = new JScrollPane(tabelMaster);
        spMaster.setBorder(BorderFactory.createTitledBorder("Daftar Pengajuan Saya"));
        JScrollPane spDetail = new JScrollPane(tabelDetail);
        spDetail.setBorder(BorderFactory.createTitledBorder("Rincian Barang"));
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, spMaster, spDetail);
        split.setResizeWeight(0.55);

        JButton btnMuat = new JButton("Muat Ulang");
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawah.add(btnMuat);

        getContentPane().setLayout(new BorderLayout(5, 5));
        getContentPane().add(split, BorderLayout.CENTER);
        getContentPane().add(bawah, BorderLayout.SOUTH);

        btnMuat.addActionListener(e -> muat());
        tabelMaster.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) muatDetail();
        });
        addInternalFrameListener(new InternalFrameAdapter() {
            @Override
            public void internalFrameActivated(InternalFrameEvent e) {
                muat();
            }
        });
        muat();
    }

    private void muat() {
        try {
            List<Peminjaman> data = dao.getByPeminjam(Session.getIdPengguna());
            daftar.clear();
            daftar.addAll(data);
            modelMaster.setRowCount(0);
            for (Peminjaman p : daftar) {
                modelMaster.addRow(new Object[] {p.getNoPeminjaman(), UiUtil.tgl(p.getTglPengajuan()),
                    UiUtil.tgl(p.getTglPinjam()), UiUtil.tgl(p.getTglRencanaKembali()),
                    UiUtil.tgl(p.getTglKembali()), p.getStatus()});
            }
            muatDetail();
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
        }
    }

    private void muatDetail() {
        modelDetail.setRowCount(0);
        int r = tabelMaster.getSelectedRow();
        if (r < 0 || r >= daftar.size()) return;
        try {
            for (PeminjamanDetail d : dao.getDetail(daftar.get(r).getNoPeminjaman())) {
                modelDetail.addRow(new Object[] {d.getNamaBarang(), d.getJumlah(), d.getJumlahRusak(),
                    d.getCatatanKondisi() == null ? "" : d.getCatatanKondisi()});
            }
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
        }
    }
}
