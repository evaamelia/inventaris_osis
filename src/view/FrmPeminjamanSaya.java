package view;

import dao.PeminjamanDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JInternalFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Peminjaman;
import model.PeminjamanDetail;
import util.Session;
import util.UiUtil;

/** Peminjaman milik peminjam yang masih berjalan (Pending, Disetujui, Dipinjam); Pending bisa dibatalkan. */
public class FrmPeminjamanSaya extends JInternalFrame {
    private static final int KOL_AKSI = 6;
    private static final String BATALKAN = "Batalkan";

    private final PeminjamanDAO dao = new PeminjamanDAO();
    private List<Peminjaman> daftar = new ArrayList<>();

    private final DefaultTableModel model = UiUtil.modelTabel(
            "No", "Barang", "Jumlah", "Pinjam", "Rencana Kembali", "Status", "Aksi");
    private final JTable tabel = UiUtil.tabelLebar(model);

    public FrmPeminjamanSaya() {
        super("Peminjaman Saya", true, true, true, true);
        setSize(900, 460);

        JPanel catatan = new JPanel(new BorderLayout());
        catatan.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 6, 6, 6));
        catatan.add(UiUtil.kotakInfo(
                "Pengajuan berstatus Pending dapat dibatalkan dengan mengklik \"Batalkan\" pada kolom Aksi."),
                BorderLayout.CENTER);

        JPanel isi = new JPanel(new BorderLayout(0, 10));
        isi.add(new JScrollPane(tabel), BorderLayout.CENTER);
        isi.add(catatan, BorderLayout.SOUTH);
        UiUtil.halaman(this);
        getContentPane().add(UiUtil.kartu("Peminjaman yang sedang berjalan", isi), BorderLayout.CENTER);
        tabel.getColumnModel().getColumn(KOL_AKSI).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable t, Object value, boolean sel,
                    boolean fokus, int baris, int kolom) {
                super.getTableCellRendererComponent(t, value, sel, fokus, baris, kolom);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (BATALKAN.equals(value)) {
                    setText("<html><u>" + BATALKAN + "</u></html>");
                    setForeground(sel ? Color.WHITE : new Color(0xB42318));
                }
                return this;
            }
        });
        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int r = tabel.rowAtPoint(e.getPoint());
                int c = tabel.columnAtPoint(e.getPoint());
                if (r >= 0 && c == KOL_AKSI && BATALKAN.equals(model.getValueAt(r, c))) batalkan(r);
            }
        });
        tabel.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int r = tabel.rowAtPoint(e.getPoint());
                int c = tabel.columnAtPoint(e.getPoint());
                boolean link = r >= 0 && c == KOL_AKSI && BATALKAN.equals(model.getValueAt(r, c));
                tabel.setCursor(Cursor.getPredefinedCursor(link ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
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
            daftar = dao.getAktifByPeminjam(Session.getIdPengguna());
            model.setRowCount(0);
            int no = 1;
            for (Peminjaman p : daftar) {
                StringBuilder barang = new StringBuilder();
                int total = 0;
                for (PeminjamanDetail d : p.getDaftarDetail()) {
                    if (barang.length() > 0) barang.append(", ");
                    barang.append(d.getNamaBarang()).append(" (").append(d.getJumlah()).append(")");
                    total += d.getJumlah();
                }
                model.addRow(new Object[] {no++, barang.toString(), total, UiUtil.tgl(p.getTglPinjam()),
                    UiUtil.tgl(p.getTglRencanaKembali()), p.getStatus(),
                    Peminjaman.PENDING.equals(p.getStatus()) ? BATALKAN : "-"});
            }
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
        }
    }

    private void batalkan(int baris) {
        if (baris >= daftar.size()) return;
        Peminjaman p = daftar.get(baris);
        if (!UiUtil.konfirmasi(this, "Batalkan pengajuan " + p.getNoPeminjaman() + "?")) return;
        try {
            if (dao.batalkan(p.getNoPeminjaman(), Session.getIdPengguna())) {
                UiUtil.info(this, "Pengajuan " + p.getNoPeminjaman() + " dibatalkan.");
            } else {
                UiUtil.peringatan(this, "Pengajuan ini sudah diproses Admin sehingga tidak dapat dibatalkan.");
            }
            muat();
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
        }
    }
}
