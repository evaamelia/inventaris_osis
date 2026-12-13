package view;

import dao.RiwayatDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JCheckBox;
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
import model.RiwayatBaris;
import util.UiUtil;

/** Riwayat peminjaman lengkap untuk Admin dan Petugas Piket: peminjam, barang, petugas, hingga catatan akhir. */
public class FrmRiwayatAdmin extends JInternalFrame {
    private static final String SEMUA = "Semua Status";

    private final RiwayatDAO dao = new RiwayatDAO();
    private final JTextField txtCari = new JTextField(24);
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[] {
        SEMUA, "Pending", "Disetujui", "Ditolak", "Dibatalkan", "Dipinjam", "Selesai"});
    private final JCheckBox chkSanksi = new JCheckBox("Hanya yang kena denda, sanksi, atau barang rusak");
    private final JLabel lblJumlah = new JLabel(" ");

    private final DefaultTableModel model = UiUtil.modelTabel("No", "Kode", "Peminjam", "Kelas",
            "Barang", "Jumlah", "Keperluan", "Tgl Pengajuan", "Tgl Pinjam", "Rencana Kembali", "Tgl Kembali",
            "Petugas Piket", "Status", "Kondisi", "Catatan", "Denda", "Sanksi", "Alasan Penolakan");
    private final JTable tabel = UiUtil.tabelLebar(model);

    public FrmRiwayatAdmin() {
        super("Riwayat Peminjaman", true, true, true, true);
        setSize(1200, 520);

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        baris1.add(new JLabel("Cari (no. peminjaman / peminjam / kelas / barang):"));
        baris1.add(txtCari);
        baris1.add(cmbStatus);
        JPanel baris2 = new JPanel(new BorderLayout());
        baris2.add(chkSanksi, BorderLayout.WEST);
        baris2.add(lblJumlah, BorderLayout.EAST);
        atas.setLayout(new java.awt.GridLayout(2, 1, 0, 4));
        atas.removeAll();
        atas.add(baris1);
        atas.add(baris2);
        JPanel isi = new JPanel(new BorderLayout(0, 10));
        isi.add(atas, BorderLayout.NORTH);
        isi.add(new JScrollPane(tabel), BorderLayout.CENTER);
        UiUtil.halaman(this);
        getContentPane().add(UiUtil.kartu(null, isi), BorderLayout.CENTER);

        UiUtil.saatBerubah(txtCari, this::muat);
        cmbStatus.addActionListener(e -> muat());
        chkSanksi.addActionListener(e -> muat());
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
        String status = SEMUA.equals(cmbStatus.getSelectedItem()) ? null : String.valueOf(cmbStatus.getSelectedItem());
        try {
            List<RiwayatBaris> data = dao.cariSemua(txtCari.getText().trim(), status, chkSanksi.isSelected());
            model.setRowCount(0);
            int no = 1;
            long totalDenda = 0;
            String noSebelum = null;
            for (RiwayatBaris r : data) {
                // Denda berlaku per transaksi: tampilkan sekali saja agar tidak terhitung ganda.
                boolean barisPertama = !r.getNoPeminjaman().equals(noSebelum);
                noSebelum = r.getNoPeminjaman();
                if (barisPertama) totalDenda += r.getDenda();
                String denda = barisPertama && r.getDenda() > 0 ? UiUtil.rupiah(r.getDenda()) : "-";
                model.addRow(new Object[] {no++, r.getNoPeminjaman(), r.getNamaPeminjam(), teks(r.getKelas()),
                    r.getNamaBarang(), r.getJumlah(), teks(r.getKeperluan()), UiUtil.tgl(r.getTglPengajuan()), UiUtil.tgl(r.getTglPinjam()),
                    UiUtil.tgl(r.getTglRencanaKembali()), UiUtil.tgl(r.getTglKembali()), teks(r.getNamaPetugas()),
                    r.getStatus(), r.getKondisi(), teks(r.getCatatanKondisi()), denda, teks(r.getSanksi()),
                    teks(r.getAlasanPenolakan())});
            }
            lblJumlah.setText(data.size() + " baris  |  Total denda: " + UiUtil.rupiah(totalDenda));
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
        }
    }
}
