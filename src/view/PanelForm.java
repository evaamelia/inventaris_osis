package view;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import util.UiUtil;

/**
 * Panel form bergaya vertikal untuk diletakkan di sebelah kanan tabel:
 * setiap isian berupa label di atas kolom, lalu deretan tombol di bagian bawah isian.
 */
public class PanelForm extends JPanel {
    private int baris = 0;
    private final int lebar;

    public PanelForm(String judul, int lebar) {
        super(new GridBagLayout());
        this.lebar = lebar;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 18, 18));
        javax.swing.JLabel l = new javax.swing.JLabel(judul);
        l.setFont(l.getFont().deriveFont(java.awt.Font.BOLD, l.getFont().getSize2D() + 3f));
        l.setForeground(UiUtil.WARNA_JUDUL_KOLOM);
        add(l, batas(0));
    }

    /** Selebar pengaturan, atau lebih bila isinya (mis. tombol) memerlukannya. */
    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(Math.max(lebar, d.width), d.height);
    }

    /** Membungkus form dengan scroll vertikal (muncul hanya bila jendela kurang tinggi). */
    public JPanel bungkus() {
        JScrollPane sp = new JScrollPane(this, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(BorderFactory.createEmptyBorder());
        UiUtil.tembus(this);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        util.Kartu k = new util.Kartu(new java.awt.BorderLayout());
        k.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
        k.add(sp);
        k.setPreferredSize(new Dimension(getPreferredSize().width + 18, 100));
        return k;
    }

    private GridBagConstraints batas(int atas) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = baris++;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(atas, 0, 4, 0);
        return g;
    }

    /** Menambah satu isian: label di atas, komponen di bawahnya (selebar form). */
    public PanelForm tambah(String label, JComponent isi) {
        add(UiUtil.kolomField(label, isi), batas(5));
        return this;
    }

    /** Menambah komponen bebas selebar form (mis. kotak petunjuk). */
    public PanelForm tambahKomponen(JComponent c) {
        add(c, batas(8));
        return this;
    }

    /** Menambah deretan tombol dalam dua kolom. */
    public PanelForm tambahTombol(JComponent... tombol) {
        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        for (JComponent b : tombol) p.add(b);
        add(p, batas(14));
        return this;
    }

    /** Menambah satu tombol lebar penuh. */
    public PanelForm tambahTombolPenuh(JButton tombol) {
        add(tombol, batas(14));
        return this;
    }

    /** Wajib dipanggil terakhir agar seluruh isian menempel di bagian atas form. */
    public PanelForm selesai() {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = baris;
        g.weighty = 1;
        add(new JPanel(), g);
        return this;
    }
}
