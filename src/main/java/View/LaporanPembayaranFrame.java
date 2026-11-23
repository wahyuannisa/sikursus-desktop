package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.sql.Date;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import report.ReportService;

/**
 * Form laporan pembayaran berdasarkan rentang tanggal (Panduan P13, Tahap 8).
 * Validasi: tidak kosong, format yyyy-MM-dd, tanggal awal <= tanggal akhir.
 */
public class LaporanPembayaranFrame extends JFrame {

    private static final Color LATAR = new Color(245, 247, 252);
    private static final Color HEADER = new Color(14, 30, 80);
    private static final Color PROSES = new Color(37, 99, 235);

    private final JTextField txtTanggalAwal = new JTextField(12);
    private final JTextField txtTanggalAkhir = new JTextField(12);

    public LaporanPembayaranFrame() {
        setTitle("SIKURSUS Desktop - Laporan Pembayaran");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel judul = new JLabel("Laporan Pembayaran per Periode", SwingConstants.CENTER);
        judul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        judul.setForeground(Color.WHITE);
        judul.setPreferredSize(new Dimension(100, 56));
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER);
        header.add(judul, BorderLayout.CENTER);

        LocalDate hariIni = LocalDate.now();
        txtTanggalAwal.setText(hariIni.withDayOfMonth(1).toString());
        txtTanggalAkhir.setText(hariIni.toString());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(LATAR);
        form.setBorder(BorderFactory.createEmptyBorder(16, 28, 8, 28));
        baris(form, 0, "Tanggal Awal (yyyy-MM-dd)", txtTanggalAwal);
        baris(form, 1, "Tanggal Akhir (yyyy-MM-dd)", txtTanggalAkhir);

        JButton btnCetak = tombol("Tampilkan", PROSES);
        JButton btnPdf = tombol("Export PDF", new Color(22, 130, 90));
        JButton btnTutup = tombol("Tutup", HEADER);
        btnCetak.addActionListener(e -> btnCetakActionPerformed());
        btnPdf.addActionListener(e -> btnPdfActionPerformed());
        btnTutup.addActionListener(e -> dispose());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 12));
        tombol.setBackground(LATAR);
        tombol.add(btnCetak);
        tombol.add(btnPdf);
        tombol.add(btnTutup);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(LATAR);
        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(tombol, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(btnCetak);
        pack();
        setMinimumSize(new Dimension(520, getHeight()));
        setLocationRelativeTo(null);
    }

    private static void baris(JPanel panel, int y, String teks, JTextField isi) {
        JLabel label = new JLabel(teks);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(HEADER);
        GridBagConstraints cl = new GridBagConstraints();
        cl.gridx = 0;
        cl.gridy = y;
        cl.anchor = GridBagConstraints.WEST;
        cl.insets = new Insets(8, 0, 8, 18);
        panel.add(label, cl);
        GridBagConstraints cf = new GridBagConstraints();
        cf.gridx = 1;
        cf.gridy = y;
        cf.weightx = 1.0;
        cf.fill = GridBagConstraints.HORIZONTAL;
        cf.insets = new Insets(6, 0, 6, 0);
        isi.setPreferredSize(new Dimension(180, 30));
        panel.add(isi, cf);
    }

    private static JButton tombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(120, 34));
        return b;
    }

    /** Validasi 8F; mengembalikan {awal, akhir} atau null bila tidak valid. */
    private Date[] bacaTanggal() {
        String a = txtTanggalAwal.getText().trim();
        String b = txtTanggalAkhir.getText().trim();
        if (a.isEmpty()) {
            peringatan("Tanggal awal tidak boleh kosong.");
            return null;
        }
        if (b.isEmpty()) {
            peringatan("Tanggal akhir tidak boleh kosong.");
            return null;
        }
        Date awal;
        Date akhir;
        try {
            awal = Date.valueOf(a);
            akhir = Date.valueOf(b);
        } catch (IllegalArgumentException ex) {
            peringatan("Format tanggal harus yyyy-MM-dd, contoh 2026-11-01.");
            return null;
        }
        if (awal.after(akhir)) {
            peringatan("Tanggal awal tidak boleh setelah tanggal akhir.");
            return null;
        }
        return new Date[]{awal, akhir};
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Validasi", JOptionPane.WARNING_MESSAGE);
    }

    private void btnCetakActionPerformed() {
        Date[] t = bacaTanggal();
        if (t != null) {
            ReportService.cetakPembayaran(t[0], t[1]);
        }
    }

    private void btnPdfActionPerformed() {
        Date[] t = bacaTanggal();
        if (t == null) {
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("Laporan_Pembayaran_" + t[0] + "_" + t[1] + ".pdf"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File tujuan = fc.getSelectedFile();
        if (!tujuan.getName().toLowerCase().endsWith(".pdf")) {
            tujuan = new File(tujuan.getAbsolutePath() + ".pdf");
        }
        if (ReportService.eksporPembayaranPdf(t[0], t[1], tujuan)) {
            JOptionPane.showMessageDialog(this, "PDF tersimpan:\n" + tujuan.getAbsolutePath());
        }
    }
}
