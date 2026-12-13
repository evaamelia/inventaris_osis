package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import model.Peminjaman;
import model.PeminjamanDetail;
import util.TombolBiru;
import util.UiUtil;

/**
 * Petugas Piket menerima barang kembali. Modal pengembalian berisi catatan kondisi bila ada yang rusak,
 * sanksi kerusakan, dan denda keterlambatan yang dihitung otomatis.
 */
public class FrmPengembalian extends FrmTransaksiBase {

    private static final String SANKSI_BAWAAN = "Wajib mengganti atau memperbaiki barang yang rusak";

    /** Isian kondisi untuk satu barang. */
    private static class Isian {
        PeminjamanDetail detail;
        JSpinner rusak;
        JTextField catatan;
    }

    private final List<Isian> isian = new ArrayList<>();
    private final JPanel formulir = new JPanel(new GridBagLayout());
    private final JTextArea txtSanksi = new JTextArea(3, 20);
    private final JButton btnKonfirmasi = new TombolBiru("Konfirmasi Pengembalian");
    private String noTampil;
    private final JButton btnProses = new TombolBiru("Proses Pengembalian");
    private final DialogForm modal = new DialogForm();
    private final JPanel isiModal = new JPanel(new BorderLayout(0, 14));
    private int baris;

    public FrmPengembalian() {
        super("Pengembalian Barang", Peminjaman.DIPINJAM);
        setPetunjuk("Pilih transaksi, lalu klik Proses Pengembalian.");
        txtSanksi.setLineWrap(true);
        txtSanksi.setWrapStyleWord(true);

        JPanel bawah = new JPanel(new java.awt.GridLayout(1, 2, 8, 0));
        JButton btnBatal = new JButton("Batal");
        btnBatal.addActionListener(e -> modal.tutup());
        btnKonfirmasi.addActionListener(e -> konfirmasi());
        bawah.add(btnKonfirmasi);
        bawah.add(btnBatal);
        isiModal.setBorder(BorderFactory.createEmptyBorder(16, 18, 18, 12));
        isiModal.add(formulir, BorderLayout.CENTER);
        isiModal.add(bawah, BorderLayout.SOUTH);
        btnProses.addActionListener(e -> bukaForm());
        panelTombol.add(btnProses);
        tabelMaster.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) bukaForm();
            }
        });

        saatPilihanBerubah(null);
        muat();
    }

    @Override
    protected void saatPilihanBerubah(Peminjaman p) {
        if (formulir == null) return; // dipanggil sebelum panel siap
        String no = p == null ? null : p.getNoPeminjaman();
        if (no != null && no.equals(noTampil)) return; // pertahankan isian petugas
        noTampil = no;
        isian.clear();
        formulir.removeAll();
        txtSanksi.setText("");
        baris = 0;
        btnKonfirmasi.setEnabled(p != null);
        btnProses.setEnabled(p != null);

        if (p == null) {
            tambah(label("Belum ada transaksi dipilih.", Font.PLAIN, PanelBeranda.ABU), 0);
        } else {
            tambah(label(p.getNamaPeminjam() + " (" + p.getKelas() + ")", Font.BOLD, PanelBeranda.GELAP), 0);
            tambah(label(p.getNoPeminjaman() + ", rencana kembali " + UiUtil.tgl(p.getTglRencanaKembali()),
                    Font.PLAIN, PanelBeranda.ABU), 2);
            tambah(kotakDenda(p), 12);
            for (PeminjamanDetail d : p.getDaftarDetail()) tambahBarang(d);
            tambah(UiUtil.kolomField("Sanksi kerusakan", new JScrollPane(txtSanksi)), 16);
            aturSanksi();
        }
        GridBagConstraints g = PanelBeranda.baris(baris);
        g.weighty = 1;
        formulir.add(new JLabel(), g);
        UiUtil.tembus(formulir);
        formulir.revalidate();
        formulir.repaint();
    }

    private JLabel label(String teks, int gaya, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(l.getFont().deriveFont(gaya));
        l.setForeground(warna);
        return l;
    }

    private void tambah(JComponent c, int jarakAtas) {
        GridBagConstraints g = PanelBeranda.baris(baris++);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(jarakAtas, 0, 0, 6);
        formulir.add(c, g);
    }

    private JComponent kotakDenda(Peminjaman p) {
        long hari = Peminjaman.hariTerlambat(p.getTglRencanaKembali(), LocalDate.now());
        String teks = hari == 0 ? "Tepat waktu. Denda " + UiUtil.rupiah(0)
                : "<html><b>Denda " + UiUtil.rupiah(hari * Peminjaman.DENDA_PER_HARI) + "</b><br>Terlambat "
                        + hari + " hari x " + UiUtil.rupiah(Peminjaman.DENDA_PER_HARI) + "</html>";
        JLabel l = new JLabel(teks);
        l.setOpaque(true);
        l.setBackground(new Color(hari == 0 ? 0xE6F4EA : 0xFDECEC));
        l.setForeground(new Color(hari == 0 ? 0x15803D : 0xB42318));
        l.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        return l;
    }

    private void tambahBarang(PeminjamanDetail d) {
        Isian i = new Isian();
        i.detail = d;
        i.rusak = new JSpinner(new SpinnerNumberModel(0, 0, d.getJumlah(), 1));
        i.catatan = new JTextField();
        i.catatan.setEnabled(false);
        i.rusak.addChangeListener(e -> {
            i.catatan.setEnabled((Integer) i.rusak.getValue() > 0);
            aturSanksi();
        });
        isian.add(i);
        tambah(label(d.getNamaBarang() + " (dipinjam " + d.getJumlah() + ")", Font.BOLD, UiUtil.WARNA_JUDUL_KOLOM), 16);
        tambah(UiUtil.kolomField("Jumlah rusak", i.rusak), 4);
        tambah(UiUtil.kolomField("Catatan kondisi (wajib jika rusak)", i.catatan), 6);
    }

    private boolean adaRusak() {
        for (Isian i : isian) if ((Integer) i.rusak.getValue() > 0) return true;
        return false;
    }

    /** Sanksi hanya aktif bila ada kerusakan, dan terisi kalimat bawaan yang bisa diubah. */
    private void aturSanksi() {
        boolean rusak = adaRusak();
        txtSanksi.setEnabled(rusak);
        if (rusak && txtSanksi.getText().trim().isEmpty()) txtSanksi.setText(SANKSI_BAWAAN);
        if (!rusak) txtSanksi.setText("");
    }

    private void bukaForm() {
        Peminjaman p = terpilih();
        if (p == null) return;
        noTampil = null; // selalu mulai dengan isian kosong
        saatPilihanBerubah(p);
        isiModal.setPreferredSize(null);
        Dimension d = isiModal.getPreferredSize();
        isiModal.setPreferredSize(new Dimension(Math.max(420, d.width), d.height));
        modal.buka(this, "Pengembalian " + p.getNoPeminjaman(), isiModal);
    }

    private void konfirmasi() {
        Peminjaman p = terpilih();
        if (p == null) return;

        for (Isian i : isian) {
            try {
                i.rusak.commitEdit();
            } catch (java.text.ParseException e) {
                UiUtil.peringatan(this, "Jumlah rusak untuk \"" + i.detail.getNamaBarang()
                        + "\" harus berupa angka 0 sampai " + i.detail.getJumlah() + ".");
                return;
            }
            int rusak = (Integer) i.rusak.getValue();
            String catatan = rusak > 0 ? i.catatan.getText().trim() : "";
            if (rusak > 0 && catatan.isEmpty()) {
                UiUtil.peringatan(this, "Isi catatan kondisi untuk \"" + i.detail.getNamaBarang()
                        + "\" karena ada unit yang rusak.");
                return;
            }
            if (catatan.length() > 200) {
                UiUtil.peringatan(this, "Catatan kondisi maksimal 200 karakter.");
                return;
            }
            i.detail.setJumlahRusak(rusak);
            i.detail.setCatatanKondisi(catatan);
        }

        boolean rusak = adaRusak();
        String sanksi = txtSanksi.getText().trim();
        if (rusak && sanksi.isEmpty()) {
            UiUtil.peringatan(this, "Isi sanksi karena ada barang yang rusak.");
            return;
        }
        if (sanksi.length() > 200) {
            UiUtil.peringatan(this, "Sanksi maksimal 200 karakter.");
            return;
        }
        if (!UiUtil.konfirmasi(this, "Konfirmasi pengembalian transaksi " + p.getNoPeminjaman()
                + " (" + p.getNamaPeminjam() + ")?")) {
            return;
        }
        try {
            int denda = dao.konfirmasiPengembalian(p.getNoPeminjaman(), p.getDaftarDetail(), sanksi);
            UiUtil.info(this, "Pengembalian transaksi " + p.getNoPeminjaman() + " berhasil dikonfirmasi.");
            if (rusak || denda > 0) {
                StringBuilder sb = new StringBuilder(p.getNamaPeminjam() + " (" + p.getKelas()
                        + ") wajib menghadap Pembina OSIS / Admin.");
                if (denda > 0) sb.append("\nDenda keterlambatan: ").append(UiUtil.rupiah(denda));
                if (rusak) sb.append("\nSanksi kerusakan: ").append(sanksi);
                UiUtil.peringatan(this, sb.toString());
            }
        } catch (SQLException ex) {
            UiUtil.errorDb(this, ex);
        }
        modal.tutup();
        noTampil = null;
        muat();
    }
}
