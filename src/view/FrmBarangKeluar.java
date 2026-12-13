package view;

import java.sql.SQLException;
import javax.swing.JButton;
import model.Peminjaman;
import util.Session;
import util.TombolBiru;
import util.UiUtil;

/** Petugas Piket menyerahkan barang (menu "Serahkan") untuk transaksi berstatus Disetujui. */
public class FrmBarangKeluar extends FrmTransaksiBase {

    public FrmBarangKeluar() {
        super("Serahkan", Peminjaman.DISETUJUI);
        JButton btnProses = new TombolBiru("Serahkan");
        panelTombol.add(btnProses);
        btnProses.addActionListener(e -> proses());
        setPetunjuk("Pilih transaksi yang sudah disetujui, lalu klik Serahkan saat barang diberikan "
                + "kepada peminjam. Stok barang akan berkurang.");
        muat();
    }

    private void proses() {
        Peminjaman p = terpilih();
        if (p == null) return;
        if (!UiUtil.konfirmasi(this, "Serahkan barang untuk transaksi " + p.getNoPeminjaman()
                + " (" + p.getNamaPeminjam() + ")?\nStok barang akan dikurangi.")) {
            return;
        }
        try {
            dao.prosesBarangKeluar(p.getNoPeminjaman(), Session.getIdPengguna());
            UiUtil.info(this, "Barang untuk transaksi " + p.getNoPeminjaman() + " berhasil diserahkan.\n"
                    + "Status sekarang: Dipinjam.");
            muat();
        } catch (SQLException ex) {
            UiUtil.errorDb(this, ex);
            muat();
        }
    }
}
