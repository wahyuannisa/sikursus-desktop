package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Kerangka form master (CRUD + JTable + Cari + Reset) untuk Instruktur,
 * Kursus, dan Kelas. Pola sama dengan PesertaFrame: form hanya membaca input
 * dan menampilkan hasil; SQL berada di DAO.
 */
public abstract class MasterFrame extends JFrame {

    protected static final Color LATAR = new Color(245, 247, 252);
    protected static final Color HEADER = new Color(14, 30, 80);
    protected static final Color PROSES = new Color(37, 99, 235);
    protected static final Color HAPUS = new Color(214, 40, 40);

    /** Pasangan nilai-tampilan untuk JComboBox. */
    protected static final class Item {

        final Object key;
        final String label;

        Item(Object key, String label) {
            this.key = key;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    protected final JPanel panelForm = new JPanel(new GridBagLayout());
    protected final JTable tabel = new JTable();
    protected final DefaultTableModel modelTabel;
    protected final JTextField txtCari = new JTextField(26);
    /** Tombol tambahan (mis. Cetak Terpilih); isi sebelum memanggil finishLayout(). */
    protected final List<JButton> tombolTambahan = new ArrayList<>();
    protected final JButton btnSimpan = tombol("Simpan", PROSES);
    protected final JButton btnUbah = tombol("Ubah", PROSES);
    protected final JButton btnHapus = tombol("Hapus", HAPUS);
    protected final JButton btnReset = tombol("Reset", HEADER);
    private final JButton btnCari = tombol("Cari", PROSES);
    private final String judul;
    private int baris = 0;

    protected MasterFrame(String judul, String[] kolom) {
        this.judul = judul;
        setTitle("SIKURSUS Desktop - " + judul);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        modelTabel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabel.setModel(modelTabel);
        tabel.setRowHeight(24);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panelForm.setBackground(LATAR);
        panelForm.setBorder(BorderFactory.createEmptyBorder(12, 24, 4, 24));
    }

    // ---------------- dipanggil subclass ----------------
    protected final void addRow(String teks, Component isi) {
        JLabel label = new JLabel(teks);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(HEADER);
        GridBagConstraints cl = new GridBagConstraints();
        cl.gridx = 0;
        cl.gridy = baris;
        cl.anchor = GridBagConstraints.WEST;
        cl.insets = new Insets(6, 0, 6, 20);
        panelForm.add(label, cl);

        GridBagConstraints cf = new GridBagConstraints();
        cf.gridx = 1;
        cf.gridy = baris;
        cf.weightx = 1.0;
        cf.fill = GridBagConstraints.HORIZONTAL;
        cf.insets = new Insets(4, 0, 4, 0);
        isi.setPreferredSize(new Dimension(480, 30));
        panelForm.add(isi, cf);
        baris++;
    }

    /** Dipanggil subclass setelah semua addRow selesai. */
    protected final void finishLayout(String labelCari) {
        JPanel pHeader = new JPanel(new BorderLayout());
        pHeader.setBackground(HEADER);
        JLabel lblJudul = new JLabel(judul, SwingConstants.CENTER);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblJudul.setForeground(Color.WHITE);
        lblJudul.setPreferredSize(new Dimension(100, 60));
        pHeader.add(lblJudul, BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> aksiSimpan());
        btnUbah.addActionListener(e -> aksiUbah());
        btnHapus.addActionListener(e -> aksiHapus());
        btnReset.addActionListener(e -> aksiReset());
        btnCari.addActionListener(e -> aksiCari());
        txtCari.addActionListener(e -> aksiCari());

        JPanel pTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 8));
        pTombol.setBackground(LATAR);
        pTombol.add(btnSimpan);
        pTombol.add(btnUbah);
        pTombol.add(btnHapus);
        pTombol.add(btnReset);
        for (JButton extra : tombolTambahan) {
            pTombol.add(extra);
        }

        JPanel pAtas = new JPanel(new BorderLayout());
        pAtas.setBackground(LATAR);
        pAtas.add(panelForm, BorderLayout.CENTER);
        pAtas.add(pTombol, BorderLayout.SOUTH);

        JLabel lblCari = new JLabel(labelCari);
        lblCari.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblCari.setForeground(HEADER);
        JPanel pCari = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        pCari.setBackground(LATAR);
        pCari.add(lblCari);
        pCari.add(txtCari);
        pCari.add(btnCari);

        tabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = tabel.getSelectedRow();
                if (row != -1) {
                    onSelect(row);
                    btnUbah.setEnabled(true);
                    btnHapus.setEnabled(true);
                    btnSimpan.setEnabled(false);
                }
            }
        });
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setPreferredSize(new Dimension(800, 240));

        JPanel pTabel = new JPanel(new BorderLayout());
        pTabel.setBackground(LATAR);
        pTabel.setBorder(BorderFactory.createEmptyBorder(0, 24, 18, 24));
        pTabel.add(pCari, BorderLayout.NORTH);
        pTabel.add(scroll, BorderLayout.CENTER);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(LATAR);
        root.add(pHeader, BorderLayout.NORTH);
        root.add(pAtas, BorderLayout.CENTER);
        root.add(pTabel, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(btnSimpan);

        setSize(new Dimension(900, 700));
        setMinimumSize(new Dimension(820, 640));
        setLocationRelativeTo(null);

        aksiReset();
    }

    protected final void setRows(List<Object[]> rows) {
        modelTabel.setRowCount(0); // wajib, agar data lama tidak dobel
        for (Object[] r : rows) {
            modelTabel.addRow(r);
        }
    }

    // ---------------- ditulis oleh subclass ----------------
    protected abstract void onLoad() throws SQLException;

    protected abstract void onCari(String keyword) throws SQLException;

    protected abstract void onSimpan() throws SQLException;

    protected abstract void onUbah() throws SQLException;

    protected abstract void onHapus() throws SQLException;

    protected abstract void onSelect(int row);

    protected abstract void onClear();

    // ---------------- aksi tombol ----------------
    private void muat() {
        try {
            onLoad();
        } catch (SQLException ex) {
            tampilSql("Gagal memuat data", ex);
        }
    }

    private void aksiSimpan() {
        try {
            onSimpan();
            info("Data berhasil disimpan.");
            aksiReset();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilSql("Gagal menyimpan", ex);
        }
    }

    private void aksiUbah() {
        try {
            onUbah();
            info("Data berhasil diubah.");
            aksiReset();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilSql("Gagal mengubah", ex);
        }
    }

    private void aksiHapus() {
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Hapus data yang dipilih?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            onHapus();
            info("Data berhasil dihapus.");
            aksiReset();
        } catch (SQLException ex) {
            tampilSql("Gagal menghapus", ex);
        }
    }

    private void aksiCari() {
        String kw = txtCari.getText().trim();
        if (kw.isEmpty()) {
            muat();
            return;
        }
        try {
            onCari(kw);
        } catch (SQLException ex) {
            tampilSql("Gagal mencari", ex);
        }
    }

    private void aksiReset() {
        onClear();
        txtCari.setText("");
        tabel.clearSelection();
        btnSimpan.setEnabled(true);
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
        muat();
    }

    // ---------------- helper ----------------
    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan);
    }

    private void tampilSql(String awal, SQLException ex) {
        String pesan;
        switch (ex.getErrorCode()) {
            case 1062:
                pesan = "Data sudah ada (duplikat).";
                break;
            case 1451:
                pesan = "Data tidak bisa dihapus karena masih dipakai data lain.";
                break;
            case 1452:
                pesan = "Data induk (peserta/kelas/kursus/instruktur/pendaftaran) tidak ditemukan.";
                break;
            case 1146:
                pesan = "Tabel belum ada. Import db_sikursus.sql "
                        + "melalui phpMyAdmin.";
                break;
            default:
                pesan = ex.getMessage();
        }
        JOptionPane.showMessageDialog(this, awal + ": " + pesan,
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    protected static JButton tombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(110, 34));
        return b;
    }
}
