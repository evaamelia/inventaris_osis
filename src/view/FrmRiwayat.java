package view;

import dao.RiwayatDAO;
import java.awt.BorderLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JInternalFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;
import javax.swing.table.DefaultTableModel;
import model.RiwayatBaris;
import util.Session;
import util.UiUtil;

/** Riwayat peminjaman milik peminjam yang sudah berakhir (Selesai, Ditolak, Dibatalkan). */
public class FrmRiwayat extends JInternalFrame {
    private final RiwayatDAO dao = new RiwayatDAO();
    private final DefaultTableModel model = UiUtil.modelTabel("No", "Barang", "Jumlah", "Tgl Pinjam", "Kembali",
            "Kondisi", "Catatan", "Denda", "Sanksi", "Alasan Penolakan", "Status");
    private final JTable tabel = UiUtil.tabelLebar(model);

    public FrmRiwayat() {
        super("Riwayat", true, true, true, true);
        setSize(1100, 460);
        UiUtil.halaman(this);
        getContentPane().add(UiUtil.kartu("Riwayat peminjaman saya", new JScrollPane(tabel)), BorderLayout.CENTER);
        addInternalFrameListener(new InternalFrameAdapter() {
            @Override
            public void internalFrameActivated(InternalFrameEvent e) {
                muat();
            }
        });
        muat();
    }

    private static String teks(String s) {
        return (s == null || s.trim().isEmpty()) ? "-" : s;
    }

    private void muat() {
        try {
            List<RiwayatBaris> data = dao.riwayatPeminjam(Session.getIdPengguna());
            model.setRowCount(0);
            int no = 1;
            for (RiwayatBaris r : data) {
                model.addRow(new Object[] {no++, r.getNamaBarang(), r.getJumlah(), UiUtil.tgl(r.getTglPinjam()),
                    UiUtil.tgl(r.getTglKembali()), r.getKondisi(), teks(r.getCatatanKondisi()),
                    r.getDenda() > 0 ? UiUtil.rupiah(r.getDenda()) : "-", teks(r.getSanksi()), teks(r.getAlasanPenolakan()), r.getStatus()});
            }
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
        }
    }
}
