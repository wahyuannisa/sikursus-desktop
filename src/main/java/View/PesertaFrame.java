package view;

import dao.PesertaDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import model.Peserta;

/**
 * Form Master Peserta - Pertemuan 10 (CRUD + JTable + Search + Refresh + Reset).
 * Semua SQL berada di PesertaDAO; form hanya membaca input dan menampilkan hasil.
 */
public class PesertaFrame extends JFrame {

    private final Color warnaLatar = new Color(252, 240, 242);
    private final Color warnaHeader = new Color(74, 16, 26);
    private final Color warnaProses = new Color(188, 80, 114);
    private final Color warnaReset = new Color(214, 40, 40);
    private final Color warnaTeksLabel = new Color(74, 16, 26);

    private final PesertaDAO dao = new PesertaDAO();
    private int selectedId = -1;

    private JTextField txtNim, txtNama, txtProdi, txtNoHp, txtEmail, txtCari;
    private JRadioButton rbLaki, rbPerempuan;
    private ButtonGroup bgJenisKelamin;
    private JButton btnSimpan, btnUbah, btnHapus, btnReset, btnCari, btnCetak;
    private JTable tblPeserta;

    public PesertaFrame() {
        initComponents();
        configureTable();
        loadTable();
        clearForm();
        setSize(new Dimension(920, 760));
        setMinimumSize(new Dimension(860, 700));
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------
    // Susunan tampilan (dibuat manual, sama gaya dengan FormPeserta)
    // ------------------------------------------------------------------
    private void initComponents() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setTitle("SIKURSUS Desktop - Master Peserta");

        JPanel panelUtama = new JPanel(new BorderLayout());
        panelUtama.setBackground(warnaLatar);

        // Header
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(warnaHeader);
        JLabel lblJudul = new JLabel("Master Data Peserta", SwingConstants.CENTER);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblJudul.setForeground(Color.WHITE);
        lblJudul.setPreferredSize(new Dimension(100, 60));
        panelHeader.add(lblJudul, BorderLayout.CENTER);

        // Komponen input
        txtNim = new JTextField();
        txtNama = new JTextField();
        txtProdi = new JTextField();
        txtNoHp = new JTextField();
        txtEmail = new JTextField();
        rbLaki = new JRadioButton("Laki-Laki");
        rbPerempuan = new JRadioButton("Perempuan");
        bgJenisKelamin = new ButtonGroup();
        bgJenisKelamin.add(rbLaki);
        bgJenisKelamin.add(rbPerempuan);
        rbLaki.setBackground(warnaLatar);
        rbPerempuan.setBackground(warnaLatar);

        JPanel panelJenis = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        panelJenis.setBackground(warnaLatar);
        panelJenis.add(rbLaki);
        panelJenis.add(rbPerempuan);

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(warnaLatar);
        panelForm.setBorder(BorderFactory.createEmptyBorder(12, 24, 4, 24));
        addRow(panelForm, 0, "NIM", txtNim);
        addRow(panelForm, 1, "Nama Peserta", txtNama);
        addRow(panelForm, 2, "Jenis Kelamin", panelJenis);
        addRow(panelForm, 3, "Program Studi", txtProdi);
        addRow(panelForm, 4, "Nomor HP", txtNoHp);
        addRow(panelForm, 5, "Email", txtEmail);

        // Tombol aksi
        btnSimpan = buatTombol("Simpan", warnaProses, 110);
        btnUbah = buatTombol("Ubah", warnaProses, 110);
        btnHapus = buatTombol("Hapus", warnaReset, 110);
        btnReset = buatTombol("Reset", warnaHeader, 110);
        btnCetak = buatTombol("Cetak", new Color(22, 130, 90), 110);
        btnCetak.addActionListener(evt -> btnCetakActionPerformed());
        btnSimpan.addActionListener(evt -> btnSimpanActionPerformed());
        btnUbah.addActionListener(evt -> btnUbahActionPerformed());
        btnHapus.addActionListener(evt -> btnHapusActionPerformed());
        btnReset.addActionListener(evt -> btnResetActionPerformed());

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 8));
        panelTombol.setBackground(warnaLatar);
        panelTombol.add(btnSimpan);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnReset);
        panelTombol.add(btnCetak);

        JPanel panelAtas = new JPanel(new BorderLayout());
        panelAtas.setBackground(warnaLatar);
        panelAtas.add(panelForm, BorderLayout.CENTER);
        panelAtas.add(panelTombol, BorderLayout.SOUTH);

        // Pencarian
        JLabel lblCari = new JLabel("Cari Nama / NIM");
        lblCari.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblCari.setForeground(warnaTeksLabel);
        txtCari = new JTextField(26);
        btnCari = buatTombol("Cari", warnaProses, 90);
        btnCari.addActionListener(evt -> btnCariActionPerformed());
        txtCari.addActionListener(evt -> btnCariActionPerformed());

        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        panelCari.setBackground(warnaLatar);
        panelCari.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        panelCari.add(lblCari);
        panelCari.add(txtCari);
        panelCari.add(btnCari);

        // Tabel
        tblPeserta = new JTable();
        tblPeserta.setRowHeight(24);
        tblPeserta.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPesertaMouseClicked(evt);
            }
        });
        JScrollPane scrollTabel = new JScrollPane(tblPeserta);
        scrollTabel.setPreferredSize(new Dimension(800, 260));

        JPanel panelTabel = new JPanel(new BorderLayout());
        panelTabel.setBackground(warnaLatar);
        panelTabel.setBorder(BorderFactory.createEmptyBorder(0, 24, 18, 24));
        panelTabel.add(panelCari, BorderLayout.NORTH);
        panelTabel.add(scrollTabel, BorderLayout.CENTER);

        panelUtama.add(panelHeader, BorderLayout.NORTH);
        panelUtama.add(panelAtas, BorderLayout.CENTER);
        panelUtama.add(panelTabel, BorderLayout.SOUTH);
        setContentPane(panelUtama);

        getRootPane().setDefaultButton(btnSimpan);
    }

    private JButton buatTombol(String teks, Color warna, int lebar) {
        JButton b = new JButton(teks);
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(lebar, 34));
        return b;
    }

    private void addRow(JPanel panel, int row, String teks, java.awt.Component isi) {
        JLabel label = new JLabel(teks);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(warnaTeksLabel);

        GridBagConstraints cLabel = new GridBagConstraints();
        cLabel.gridx = 0;
        cLabel.gridy = row;
        cLabel.anchor = GridBagConstraints.WEST;
        cLabel.insets = new Insets(6, 0, 6, 20);
        panel.add(label, cLabel);

        GridBagConstraints cField = new GridBagConstraints();
        cField.gridx = 1;
        cField.gridy = row;
        cField.weightx = 1.0;
        cField.fill = GridBagConstraints.HORIZONTAL;
        cField.anchor = GridBagConstraints.WEST;
        cField.insets = new Insets(4, 0, 4, 0);
        if (isi instanceof JTextField) {
            isi.setPreferredSize(new Dimension(540, 30));
        }
        panel.add(isi, cField);
    }

    // ------------------------------------------------------------------
    // LANGKAH 2 : JTable
    // ------------------------------------------------------------------
    private void configureTable() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID", "NIM", "Nama", "JK", "Prodi", "No. HP", "Email"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblPeserta.setModel(model);
        tblPeserta.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPeserta.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblPeserta.getColumnModel().getColumn(3).setPreferredWidth(40);
    }

    private void fillTable(List<Peserta> data) {
        DefaultTableModel model = (DefaultTableModel) tblPeserta.getModel();
        model.setRowCount(0); // wajib, agar data lama tidak dobel
        for (Peserta p : data) {
            model.addRow(new Object[]{
                p.getId(),
                p.getNim(),
                p.getNama(),
                p.getJenisKelamin(),
                p.getProdi(),
                p.getNoHp(),
                p.getEmail()
            });
        }
    }

    private void loadTable() {
        try {
            fillTable(dao.findAll());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat data: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Klik baris -> data masuk ke form. ID diambil dari kolom 0, bukan nomor baris.
    private void tblPesertaMouseClicked(java.awt.event.MouseEvent evt) {
        int row = tblPeserta.getSelectedRow();
        if (row == -1) {
            return;
        }
        selectedId = Integer.parseInt(tblPeserta.getValueAt(row, 0).toString());
        txtNim.setText(nilaiSel(row, 1));
        txtNama.setText(nilaiSel(row, 2));
        String jk = nilaiSel(row, 3);
        rbLaki.setSelected("L".equals(jk));
        rbPerempuan.setSelected("P".equals(jk));
        txtProdi.setText(nilaiSel(row, 4));
        txtNoHp.setText(nilaiSel(row, 5));
        txtEmail.setText(nilaiSel(row, 6));

        btnUbah.setEnabled(true);
        btnHapus.setEnabled(true);
        btnSimpan.setEnabled(false); // data lama sedang dipilih; tekan Reset untuk input baru
    }

    private String nilaiSel(int row, int col) {
        Object v = tblPeserta.getValueAt(row, col);
        return v == null ? "" : v.toString();
    }

    // ------------------------------------------------------------------
    // Helper form
    // ------------------------------------------------------------------
    private String getJenisKelamin() {
        if (rbLaki.isSelected()) {
            return "L";
        }
        if (rbPerempuan.isSelected()) {
            return "P";
        }
        return null;
    }

    // Untuk UPDATE: object membawa selectedId (primary key).
    // Constructor/setter Peserta memvalidasi input dan melempar IllegalArgumentException.
    private Peserta getFormData() {
        Peserta p = new Peserta(
                selectedId,
                txtNama.getText().trim(),
                txtNoHp.getText().trim(),
                txtNim.getText().trim(),
                txtProdi.getText().trim());
        p.setJenisKelamin(getJenisKelamin());
        p.setEmail(txtEmail.getText().trim());
        return p;
    }

    private boolean validateForm() {
        if (txtNim.getText().trim().isEmpty()
                || txtNama.getText().trim().isEmpty()
                || txtProdi.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "NIM, Nama, dan Prodi wajib diisi.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (getJenisKelamin() == null) {
            JOptionPane.showMessageDialog(this, "Pilih jenis kelamin.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    // ------------------------------------------------------------------
    // LANGKAH 7 + 6 : clear / refresh
    // ------------------------------------------------------------------
    private void clearForm() {
        selectedId = -1;
        txtNim.setText("");
        txtNama.setText("");
        bgJenisKelamin.clearSelection();
        txtProdi.setText("");
        txtNoHp.setText("");
        txtEmail.setText("");
        tblPeserta.clearSelection();
        btnSimpan.setEnabled(true);
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
        txtNim.requestFocus();
    }

    private void refreshData() {
        loadTable();
        clearForm();
        txtCari.setText("");
    }

    // Pesan error database yang mudah dipahami pengguna.
    private void tampilkanErrorDb(String aksi, SQLException ex) {
        String pesan;
        if (ex.getErrorCode() == 1062) {
            pesan = "NIM sudah dipakai peserta lain. Gunakan NIM yang berbeda.";
        } else if (ex.getErrorCode() == 1451) {
            pesan = "Peserta ini sudah memiliki data pendaftaran sehingga tidak dapat dihapus.";
        } else {
            pesan = "Gagal " + aksi + ": " + ex.getMessage();
        }
        JOptionPane.showMessageDialog(this, pesan, "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    // ------------------------------------------------------------------
    // Event tombol
    // ------------------------------------------------------------------
    // CREATE (Pertemuan 9) + refresh (Pertemuan 10)
    private void btnSimpanActionPerformed() {
        if (!validateForm()) {
            return;
        }
        try {
            Peserta p = new Peserta(
                    txtNim.getText().trim(),
                    txtNama.getText().trim(),
                    getJenisKelamin(),
                    txtProdi.getText().trim(),
                    txtNoHp.getText().trim(),
                    txtEmail.getText().trim());
            if (dao.insert(p)) {
                JOptionPane.showMessageDialog(this, "Data peserta berhasil disimpan.");
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Data tidak tersimpan.");
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanErrorDb("menyimpan data", ex);
        }
    }

    // UPDATE berdasarkan selectedId
    private void btnUbahActionPerformed() {
        if (selectedId <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Pilih data peserta pada tabel terlebih dahulu.");
            return;
        }
        if (!validateForm()) {
            return;
        }
        try {
            Peserta p = getFormData();
            if (dao.update(p)) {
                JOptionPane.showMessageDialog(this, "Data peserta berhasil diubah.");
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Data tidak ditemukan atau tidak berubah.");
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            tampilkanErrorDb("mengubah data", ex);
        }
    }

    // DELETE dengan dialog konfirmasi
    private void btnHapusActionPerformed() {
        if (selectedId <= 0) {
            JOptionPane.showMessageDialog(this, "Pilih data peserta yang akan dihapus.");
            return;
        }
        String nama = txtNama.getText().trim();
        int jawab = JOptionPane.showConfirmDialog(this,
                "Yakin menghapus peserta: " + nama + "?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (dao.delete(selectedId)) {
                JOptionPane.showMessageDialog(this, "Data peserta berhasil dihapus.");
                refreshData();
            }
        } catch (SQLException ex) {
            tampilkanErrorDb("menghapus data", ex);
        }
    }

    // SEARCH nama / NIM
    private void btnCariActionPerformed() {
        String keyword = txtCari.getText().trim();
        try {
            if (keyword.isEmpty()) {
                loadTable();
            } else {
                fillTable(dao.search(keyword));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Pencarian gagal: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // CETAK laporan peserta (Pertemuan 12) - Jaspersoft + JasperViewer
    private void btnCetakActionPerformed() {
        report.ReportService.tampilkanLaporanPeserta();
    }

    // RESET
    private void btnResetActionPerformed() {
        txtCari.setText("");
        loadTable();
        clearForm();
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(PesertaFrame.class.getName())
                    .log(java.util.logging.Level.SEVERE, null, ex);
        }
        java.awt.EventQueue.invokeLater(() -> new PesertaFrame().setVisible(true));
    }
}
