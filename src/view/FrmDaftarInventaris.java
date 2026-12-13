package view;

import dao.BarangDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;
import javax.swing.table.DefaultTableModel;
import model.Barang;
import util.UiUtil;

/** Daftar barang yang dapat dipinjam dan stoknya masih ada. */
public class FrmDaftarInventaris extends JInternalFrame {
    private final BarangDAO dao = new BarangDAO();
    private final JTextField txtCari = new JTextField(22);
    private final JLabel lblJumlah = new JLabel(" ");
    private final DefaultTableModel model = UiUtil.modelTabel("ID Barang", "Nama Barang", "Stok Tersedia");
    private final JTable tabel = UiUtil.tabel(model);

    public FrmDaftarInventaris() {
        super("Daftar Inventaris Tersedia", true, true, true, true);
        setSize(640, 480);

        JButton btnMuat = new JButton("Muat Ulang");
        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cari.add(new JLabel("Cari nama barang:"));
        cari.add(txtCari);
        cari.add(btnMuat);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawah.add(lblJumlah);

        JPanel isi = new JPanel(new BorderLayout(0, 10));
        isi.add(cari, BorderLayout.NORTH);
        isi.add(new JScrollPane(tabel), BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);
        UiUtil.halaman(this);
        getContentPane().add(UiUtil.kartu("Barang siap dipinjam", isi), BorderLayout.CENTER);

        btnMuat.addActionListener(e -> muat());
        UiUtil.saatBerubah(txtCari, this::muat);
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
            List<Barang> data = dao.getTersedia(txtCari.getText().trim());
            model.setRowCount(0);
            for (Barang b : data) {
                model.addRow(new Object[] {b.getIdBarang(), b.getNamaBarang(), b.getStokTersedia()});
            }
            lblJumlah.setText("Jumlah jenis barang tersedia: " + data.size());
        } catch (SQLException e) {
            UiUtil.errorDb(this, e);
        }
    }
}
