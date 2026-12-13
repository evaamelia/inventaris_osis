package view;

import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import model.Peminjaman;
import util.TombolBiru;
import util.UiUtil;

/** Admin menyetujui (ACC) atau menolak pengajuan berstatus Pending. */
public class FrmValidasi extends FrmTransaksiBase {

    public FrmValidasi() {
        super("Validasi Pengajuan Peminjaman", Peminjaman.PENDING);
        JButton btnSetujui = new TombolBiru("Setujui");
        JButton btnTolak = new TombolBiru("Tolak");
        panelTombol.add(btnSetujui);
        panelTombol.add(btnTolak);
        btnSetujui.addActionListener(e -> proses(true));
        btnTolak.addActionListener(e -> proses(false));
        setPetunjuk("Pilih satu pengajuan pada daftar di bawah, lalu klik Setujui atau Tolak. "
                + "Penolakan wajib disertai alasan.");
        muat();
    }

    private void proses(boolean setuju) {
        Peminjaman p = terpilih();
        if (p == null) return;
        String aksi = setuju ? "menyetujui" : "menolak";
        if (!UiUtil.konfirmasi(this, "Yakin ingin " + aksi + " pengajuan " + p.getNoPeminjaman()
                + " atas nama " + p.getNamaPeminjam() + "?")) {
            return;
        }
        String alasan = null;
        if (!setuju) {
            alasan = mintaAlasan();
            if (alasan == null) return;
        }
        try {
            boolean berhasil = setuju ? dao.setujui(p.getNoPeminjaman())
                    : dao.tolak(p.getNoPeminjaman(), alasan);
            if (berhasil) {
                UiUtil.info(this, "Pengajuan " + p.getNoPeminjaman() + (setuju ? " disetujui." : " ditolak."));
            } else {
                UiUtil.peringatan(this, "Pengajuan ini sudah diproses sebelumnya.");
            }
            muat();
        } catch (SQLException ex) {
            UiUtil.errorDb(this, ex);
        }
    }

    /** Meminta alasan penolakan (wajib, maks 200 karakter); null jika dibatalkan. */
    private String mintaAlasan() {
        while (true) {
            String in = JOptionPane.showInputDialog(this,
                    "Tuliskan alasan penolakan (akan terlihat oleh peminjam):",
                    "Alasan Penolakan", JOptionPane.QUESTION_MESSAGE);
            if (in == null) return null;
            in = in.trim();
            if (in.isEmpty()) {
                UiUtil.peringatan(this, "Alasan penolakan wajib diisi.");
            } else if (in.length() > 200) {
                UiUtil.peringatan(this, "Alasan penolakan maksimal 200 karakter.");
            } else {
                return in;
            }
        }
    }
}
