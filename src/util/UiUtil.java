package util;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/** Kumpulan helper tampilan Swing agar kode form tidak berulang. */
public class UiUtil {
    public static final DateTimeFormatter FORMAT_TGL = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Warna latar abu-abu yang dipakai seragam di seluruh halaman. */
    public static final Color WARNA_LATAR = new Color(0xF3F5F9);

    private UiUtil() {}

    // ------------------------------------------------------------------ dialog

    // ------------------------------------------------------------------ pesan berwarna

    private static final Color TEKS_PESAN = new Color(0x1F2937);

    /** Hasil/berhasil (hijau). */
    public static void info(Component induk, String pesan) {
        tampilPesan(induk, "Berhasil", pesan, new Color(0x1E7B34), new Color(0xE6F4EA));
    }

    /** Informasi netral (biru). */
    public static void informasi(Component induk, String pesan) {
        tampilPesan(induk, "Informasi", pesan, WARNA_JUDUL_KOLOM, new Color(0xDCE6F8));
    }

    /** Peringatan atau isian yang belum benar (kuning). */
    public static void peringatan(Component induk, String pesan) {
        tampilPesan(induk, "Perhatian", pesan, new Color(0x9A6B00), new Color(0xFFF4D6));
    }

    /** Kesalahan (merah). */
    public static void error(Component induk, String pesan) {
        tampilPesan(induk, "Gagal", pesan, new Color(0xB42318), new Color(0xFDE8E8));
    }

    public static boolean konfirmasi(Component induk, String pesan) {
        return JOptionPane.showConfirmDialog(teratas(induk),
                kotakPesan("Konfirmasi", pesan, WARNA_JUDUL_KOLOM, new Color(0xDCE6F8)),
                "Konfirmasi", JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Bila ada modal aktif, pesan harus menempel pada modal itu agar tidak tertutup olehnya. */
    private static Component teratas(Component induk) {
        java.awt.Window aktif = java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
        return aktif instanceof javax.swing.JDialog ? aktif : induk;
    }

    private static void tampilPesan(Component induk, String judul, String pesan, Color aksen, Color latar) {
        JOptionPane.showMessageDialog(teratas(induk), kotakPesan(judul, pesan, aksen, latar), judul,
                JOptionPane.PLAIN_MESSAGE);
    }

    /** Kotak pesan: latar berwarna, garis aksen di kiri, judul berwarna, isi pesan terbungkus rapi. */
    private static JComponent kotakPesan(String judul, String pesan, Color aksen, Color latar) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(latar);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 6, 0, 0, aksen),
                BorderFactory.createEmptyBorder(12, 14, 12, 20)));
        JLabel lblJudul = new JLabel(judul);
        lblJudul.setForeground(aksen);
        lblJudul.setFont(lblJudul.getFont().deriveFont(Font.BOLD, lblJudul.getFont().getSize2D() + 2f));
        JLabel lblIsi = new JLabel("<html><body style='width:340px'>" + keHtml(pesan) + "</body></html>");
        lblIsi.setForeground(TEKS_PESAN);
        p.add(lblJudul, BorderLayout.NORTH);
        p.add(lblIsi, BorderLayout.CENTER);
        return p;
    }

    private static String keHtml(String teks) {
        if (teks == null) return "";
        return teks.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }

    /** Label petunjuk berlatar biru muda dengan garis aksen, agar mudah terbaca di dalam form. */
    public static JLabel kotakInfo(String teks) {
        return kotakInfo(teks, 0);
    }

    /** Sama seperti kotakInfo, tetapi teks turun baris pada lebar tertentu (piksel); 0 = satu baris. */
    public static JLabel kotakInfo(String teks, int lebarTeks) {
        JLabel l = new JLabel(lebarTeks > 0
                ? "<html><body style='width:" + lebarTeks + "px'>" + keHtml(teks) + "</body></html>" : teks);
        l.setOpaque(true);
        l.setBackground(new Color(0xDCE6F8));
        l.setForeground(TEKS_PESAN);
        l.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, WARNA_JUDUL_KOLOM),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return l;
    }

    public static void errorDb(Component induk, SQLException e) {
        error(induk, pesanDb(e));
    }

    /** Mengubah SQLException menjadi pesan yang ramah dibaca. */
    public static String pesanDb(SQLException e) {
        int kode = e.getErrorCode();
        String state = e.getSQLState() == null ? "" : e.getSQLState();
        if (kode == 1451) {
            return "Data tidak dapat dihapus atau diubah karena sedang dipakai pada data lain.";
        }
        if (kode == 1062) {
            return "Data duplikat: nilai yang sama sudah ada di database.";
        }
        if (kode == 1452) {
            return "Data rujukan tidak valid (data induk tidak ditemukan).";
        }
        if (state.startsWith("08") || (e.getMessage() != null && e.getMessage().contains("Communications link failure"))) {
            return "Tidak dapat terhubung ke database.\nPastikan MySQL (XAMPP) sudah berjalan dan db.properties benar.";
        }
        return e.getMessage();
    }

    // ------------------------------------------------------------------ tabel

    /** Model tabel yang seluruh selnya tidak bisa diedit. */
    public static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kol) {
                return false;
            }
        };
    }

    /**
     * Tabel standar aplikasi. Lebar setiap kolom dihitung dari judul dan isinya sehingga tidak ada
     * tulisan yang terpotong: bila jendela cukup lebar kolom diregangkan, bila tidak muncul
     * scroll horizontal.
     */
    public static JTable tabel(DefaultTableModel model) {
        return siapkan(new TabelPas(model));
    }

    /** Sama dengan tabel(); dipertahankan untuk tabel berkolom banyak. */
    public static JTable tabelLebar(DefaultTableModel model) {
        return tabel(model);
    }

    private static class TabelPas extends JTable {
        private boolean dijadwalkan;

        TabelPas(DefaultTableModel model) {
            super(model);
        }

        @Override
        public void tableChanged(javax.swing.event.TableModelEvent e) {
            super.tableChanged(e);
            jadwalkan();
        }

        @Override
        public void addNotify() {
            super.addNotify();
            jadwalkan();
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return getParent() instanceof javax.swing.JViewport
                    && getPreferredSize().width < getParent().getWidth();
        }

        /** Dihitung sesudah semua perubahan selesai, sekali saja. */
        private void jadwalkan() {
            if (dijadwalkan) return;
            dijadwalkan = true;
            javax.swing.SwingUtilities.invokeLater(() -> {
                dijadwalkan = false;
                paskanKolom();
            });
        }

        private void paskanKolom() {
            for (int k = 0; k < getColumnCount(); k++) {
                javax.swing.table.TableColumn kolom = getColumnModel().getColumn(k);
                javax.swing.table.TableCellRenderer judul = kolom.getHeaderRenderer() != null
                        ? kolom.getHeaderRenderer() : getTableHeader().getDefaultRenderer();
                int lebar = judul.getTableCellRendererComponent(this, kolom.getHeaderValue(), false, false, -1, k)
                        .getPreferredSize().width;
                for (int r = 0; r < getRowCount(); r++) {
                    lebar = Math.max(lebar, prepareRenderer(getCellRenderer(r, k), r, k).getPreferredSize().width);
                }
                lebar += 24;
                kolom.setMinWidth(lebar);
                kolom.setPreferredWidth(lebar);
            }
            revalidate();
            repaint();
        }
    }

    private static JTable siapkan(JTable t) {
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowHeight(36);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(new Color(0xE9EDF3));
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(new Color(0xDCE6F8));
        t.setSelectionForeground(new Color(0x111827));
        t.setDefaultRenderer(Object.class, new RendererSel());
        t.setFillsViewportHeight(true);
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setDefaultRenderer(new RendererJudulKolom());
        h.setPreferredSize(new Dimension(h.getPreferredSize().width, 40));
        return t;
    }

    /** Warna latar judul kolom tabel (tulisan putih). */
    public static final Color WARNA_JUDUL_KOLOM = new Color(0x1F3A5F);

    /** Judul kolom: latar biru tua, tulisan putih tebal. */
    private static class RendererJudulKolom extends DefaultTableCellRenderer {
        @Override
        public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setOpaque(true);
            setBackground(WARNA_JUDUL_KOLOM);
            setForeground(Color.WHITE);
            setFont(getFont().deriveFont(java.awt.Font.BOLD));
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(0x3C5A85)),
                    BorderFactory.createEmptyBorder(4, 8, 4, 8)));
            return this;
        }
    }

    /** Sel tabel: berjarak, baris selang-seling, status dan keterlambatan diberi warna. */
    private static class RendererSel extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean pilih,
                boolean fokus, int baris, int kolom) {
            super.getTableCellRendererComponent(t, v, pilih, false, baris, kolom);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setBackground(pilih ? t.getSelectionBackground()
                    : baris % 2 == 0 ? Color.WHITE : new Color(0xF8FAFC));
            String s = v == null ? "" : v.toString();
            Color w = warnaStatus(s);
            setForeground(w == null ? TEKS_PESAN : w);
            setFont(t.getFont().deriveFont(w == null ? Font.PLAIN : Font.BOLD));
            setToolTipText(s.length() > 18 ? s : null);
            return this;
        }
    }

    private static Color warnaStatus(String s) {
        if (s.startsWith("Terlambat") || s.equals("Ditolak") || s.startsWith("Rusak")) return new Color(0xB42318);
        if (s.equals("Pending")) return new Color(0x9A6B00);
        if (s.equals("Disetujui") || s.equals("Dipinjam")) return new Color(0x1D4ED8);
        if (s.equals("Selesai") || s.equals("Baik")) return new Color(0x15803D);
        return null;
    }

    public static String rupiah(long n) {
        return "Rp" + String.format(java.util.Locale.forLanguageTag("id-ID"), "%,d", n);
    }

    // ------------------------------------------------------------------ susunan halaman

    /** Memberi jarak tepi halaman yang seragam. */
    public static void halaman(javax.swing.JInternalFrame f) {
        ((JComponent) f.getContentPane()).setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));
    }

    /** Membungkus isi dalam kartu putih, dengan judul bila diberikan. */
    public static JPanel kartu(String judul, JComponent isi) {
        Kartu k = new Kartu(new BorderLayout(0, 12));
        k.setBorder(BorderFactory.createEmptyBorder(16, 18, 18, 18));
        if (judul != null) {
            JLabel l = new JLabel(judul);
            l.setFont(l.getFont().deriveFont(Font.BOLD, l.getFont().getSize2D() + 3f));
            l.setForeground(WARNA_JUDUL_KOLOM);
            k.add(l, BorderLayout.NORTH);
        }
        tembus(isi);
        k.add(isi, BorderLayout.CENTER);
        return k;
    }

    /** Membuat panel di dalam kartu tidak menggambar latar abu-abu sendiri. */
    public static void tembus(java.awt.Component c) {
        if (c instanceof JPanel || c instanceof javax.swing.JCheckBox) ((JComponent) c).setOpaque(false);
        if (c instanceof javax.swing.JScrollPane) {
            javax.swing.JScrollPane sp = (javax.swing.JScrollPane) c;
            sp.getViewport().setBackground(Color.WHITE);
            sp.setBorder(BorderFactory.createLineBorder(new Color(0xE2E7EF)));
            return;
        }
        if (c instanceof java.awt.Container) {
            for (java.awt.Component anak : ((java.awt.Container) c).getComponents()) tembus(anak);
        }
    }

    // ------------------------------------------------------------------ form

    /** Menambah satu baris "label : komponen" pada panel ber-GridBagLayout. */
    public static void tambahBaris(JPanel panel, int baris, String label, JComponent komponen) {
        if (!(panel.getLayout() instanceof GridBagLayout)) {
            panel.setLayout(new GridBagLayout());
        }
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 8, 4, 8);
        g.gridy = baris;
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0;
        g.weightx = 0;
        panel.add(new JLabel(label), g);

        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        panel.add(komponen, g);
    }

    /** Satu kolom isian: label tebal di atas, komponen input di bawahnya (untuk form yang ringkas). */
    public static JPanel kolomField(String label, JComponent komponen) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        JLabel l = new JLabel(label);
        l.setFont(l.getFont().deriveFont(Font.BOLD));
        p.add(l, BorderLayout.NORTH);
        p.add(komponen, BorderLayout.CENTER);
        return p;
    }

    /** Menjalankan aksi setiap isi field berubah (pencarian real-time). */
    public static void saatBerubah(JTextField field, Runnable aksi) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { aksi.run(); }
            @Override
            public void removeUpdate(DocumentEvent e) { aksi.run(); }
            @Override
            public void changedUpdate(DocumentEvent e) { aksi.run(); }
        });
    }

    /** Mengubah teks menjadi bilangan bulat; null jika bukan angka valid. */
    public static Integer parseInt(String teks) {
        if (teks == null) return null;
        try {
            return Integer.valueOf(teks.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // ------------------------------------------------------------------ tanggal

    public static JSpinner spinnerTanggal(LocalDate awal) {
        JSpinner sp = new JSpinner(new SpinnerDateModel());
        sp.setEditor(new JSpinner.DateEditor(sp, "dd/MM/yyyy"));
        setTanggal(sp, awal);
        return sp;
    }

    public static void setTanggal(JSpinner sp, LocalDate tgl) {
        sp.setValue(Date.from(tgl.atStartOfDay(ZoneId.systemDefault()).toInstant()));
    }

    public static LocalDate ambilTanggal(JSpinner sp) {
        try {
            sp.commitEdit();
        } catch (ParseException ignored) {
            // nilai terakhir yang valid tetap dipakai
        }
        Date d = (Date) sp.getValue();
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public static String tgl(LocalDate d) {
        return d == null ? "-" : d.format(FORMAT_TGL);
    }

    /** Memilih item combo berdasarkan teks toString(); dipakai saat memuat data ke form. */
    public static <T> void pilihItem(JComboBox<T> combo, java.util.function.Predicate<T> cocok) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (cocok.test(combo.getItemAt(i))) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        if (combo.getItemCount() > 0) combo.setSelectedIndex(0);
    }
}
