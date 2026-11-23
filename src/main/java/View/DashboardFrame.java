package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.net.URL;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import model.User;
import util.UserSession;
import util.WindowManager;

/** Dashboard utama: menu, navigasi, role, popup menu (Pertemuan 11). */
public class DashboardFrame extends JFrame {

    private JLabel lblUser;
    private JLabel lblRole;
    private JPanel panelDashboard;

    private JMenu menuMaster, menuTransaksi, menuLaporan, menuKeluar;
    private JMenuItem miPeserta, miInstruktur, miKursus, miKelas;
    private JMenuItem miPendaftaran, miPembayaran;
    private JMenuItem miLaporanPeserta, miLaporanPendaftaran, miLaporanPembayaran;
    private JMenuItem miLogout, miTutup;

    private JPopupMenu popupDashboard;
    private JMenuItem miTentang, miRefresh;

    public DashboardFrame() {
        initComponents();
        setLocationRelativeTo(null);
        loadMenuIcons();
        applySession();
    }

    private void initComponents() {
        setTitle("Dashboard - SIKURSUS Desktop");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(new Dimension(900, 560));
        setMinimumSize(new Dimension(720, 440));

        // ---- Menu bar ----
        JMenuBar menuBar = new JMenuBar();

        menuMaster = new JMenu("Master");
        miPeserta = new JMenuItem("Peserta");
        miInstruktur = new JMenuItem("Instruktur");
        miKursus = new JMenuItem("Kursus");
        miKelas = new JMenuItem("Kelas");
        menuMaster.add(miPeserta);
        menuMaster.add(miInstruktur);
        menuMaster.add(miKursus);
        menuMaster.add(miKelas);

        menuTransaksi = new JMenu("Transaksi");
        miPendaftaran = new JMenuItem("Pendaftaran");
        miPembayaran = new JMenuItem("Pembayaran");
        menuTransaksi.add(miPendaftaran);
        menuTransaksi.add(miPembayaran);

        menuLaporan = new JMenu("Laporan");
        miLaporanPeserta = new JMenuItem("Laporan Peserta");
        miLaporanPendaftaran = new JMenuItem("Laporan Pendaftaran");
        miLaporanPembayaran = new JMenuItem("Laporan Pembayaran");
        menuLaporan.add(miLaporanPeserta);
        menuLaporan.add(miLaporanPendaftaran);
        menuLaporan.add(miLaporanPembayaran);

        menuKeluar = new JMenu("Keluar");
        miLogout = new JMenuItem("Logout");
        miTutup = new JMenuItem("Tutup Aplikasi");
        menuKeluar.add(miLogout);
        menuKeluar.addSeparator();
        menuKeluar.add(miTutup);

        menuBar.add(menuMaster);
        menuBar.add(menuTransaksi);
        menuBar.add(menuLaporan);
        menuBar.add(menuKeluar);
        setJMenuBar(menuBar);

        // ---- Header ----
        JLabel lblJudul = new JLabel("SIKURSUS Desktop");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblJudul.setForeground(Color.WHITE);

        lblUser = new JLabel("-");
        lblUser.setForeground(Color.WHITE);
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblRole = new JLabel("-");
        lblRole.setForeground(new Color(190, 205, 240));
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JPanel info = new JPanel(new BorderLayout());
        info.setOpaque(false);
        JPanel infoText = new JPanel(new java.awt.GridLayout(2, 1));
        infoText.setOpaque(false);
        JLabel capU = new JLabel("User", SwingConstants.RIGHT);
        capU.setVisible(false);
        infoText.add(lblUser);
        infoText.add(lblRole);
        info.add(infoText, BorderLayout.EAST);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(14, 30, 80));
        header.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        header.add(lblJudul, BorderLayout.WEST);
        header.add(info, BorderLayout.EAST);

        // ---- Area dashboard + popup menu ----
        panelDashboard = new JPanel(new BorderLayout());
        panelDashboard.setBackground(new Color(245, 247, 252));
        panelDashboard.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel lblSambutan = new JLabel(
                "<html><div style='text-align:center'>"
                + "<h1 style='color:#0e1e50'>Kelola Kursus Lebih Mudah!</h1>"
                + "<p style='color:#556'>Sistem Informasi Manajemen Kursus &amp; Pelatihan</p>"
                + "<p style='color:#556'>Gunakan menu <b>Master</b>, <b>Transaksi</b>, "
                + "dan <b>Laporan</b> di bagian atas.</p>"
                + "<p style='color:#889;font-size:10px'>Tips: klik kanan pada area ini "
                + "untuk menu cepat.</p>"
                + "</div></html>",
                SwingConstants.CENTER);
        panelDashboard.add(lblSambutan, BorderLayout.CENTER);

        popupDashboard = new JPopupMenu();
        miTentang = new JMenuItem("Tentang Aplikasi");
        miRefresh = new JMenuItem("Refresh");
        popupDashboard.add(miTentang);
        popupDashboard.add(miRefresh);
        panelDashboard.setComponentPopupMenu(popupDashboard);

        JPanel root = new JPanel(new BorderLayout());
        root.add(header, BorderLayout.NORTH);
        root.add(panelDashboard, BorderLayout.CENTER);
        setContentPane(root);

        // ---- Event ----
        miPeserta.addActionListener(this::miPesertaActionPerformed);
        miInstruktur.addActionListener(this::miInstrukturActionPerformed);
        miKursus.addActionListener(this::miKursusActionPerformed);
        miKelas.addActionListener(this::miKelasActionPerformed);
        miPendaftaran.addActionListener(this::miPendaftaranActionPerformed);
        miPembayaran.addActionListener(this::miPembayaranActionPerformed);
        miLaporanPeserta.addActionListener(this::miLaporanPesertaActionPerformed);
        miLaporanPendaftaran.addActionListener(this::miLaporanPendaftaranActionPerformed);
        miLaporanPembayaran.addActionListener(this::miLaporanPembayaranActionPerformed);
        miLogout.addActionListener(this::miLogoutActionPerformed);
        miTutup.addActionListener(this::miTutupActionPerformed);
        miTentang.addActionListener(this::miTentangActionPerformed);
        miRefresh.addActionListener(this::miRefreshActionPerformed);
    }

    // ================= SESSION & ROLE =================
    private void applySession() {
        User user = UserSession.getCurrentUser();
        if (user == null) {
            JOptionPane.showMessageDialog(this,
                    "Session tidak ditemukan. Silakan login ulang.");
            dispose();
            SwingUtilities.invokeLater(
                    () -> new LoginFrame().setVisible(true));
            return;
        }

        lblUser.setText("Pengguna: " + user.getUsername());
        lblRole.setText("Role: " + user.getRole());

        boolean admin = user.isAdmin();
        miInstruktur.setEnabled(admin);
        miKursus.setEnabled(admin);
        miKelas.setEnabled(admin);
        miPeserta.setEnabled(true);
        menuTransaksi.setEnabled(true);
        menuLaporan.setEnabled(true);
    }

    // ================= ICON (dari resource project) =================
    private ImageIcon loadIcon(String path) {
        URL url = getClass().getResource(path);
        return url == null ? null : new ImageIcon(url);
    }

    private void loadMenuIcons() {
        miPeserta.setIcon(loadIcon("/icons/peserta.png"));
        miInstruktur.setIcon(loadIcon("/icons/instruktur.png"));
        miKursus.setIcon(loadIcon("/icons/kursus.png"));
        miKelas.setIcon(loadIcon("/icons/kelas.png"));
    }

    // ================= MASTER =================
    private void miPesertaActionPerformed(java.awt.event.ActionEvent evt) {
        WindowManager.open(PesertaFrame.class, PesertaFrame::new);
    }

    private void miInstrukturActionPerformed(java.awt.event.ActionEvent evt) {
        WindowManager.open(InstrukturFrame.class, InstrukturFrame::new);
    }

    private void miKursusActionPerformed(java.awt.event.ActionEvent evt) {
        WindowManager.open(KursusFrame.class, KursusFrame::new);
    }

    private void miKelasActionPerformed(java.awt.event.ActionEvent evt) {
        WindowManager.open(KelasFrame.class, KelasFrame::new);
    }

    // ================= TRANSAKSI & LAPORAN (Pertemuan 12-13) =================
    private void miPendaftaranActionPerformed(java.awt.event.ActionEvent evt) {
        WindowManager.open(PendaftaranFrame.class, PendaftaranFrame::new);
    }

    private void miPembayaranActionPerformed(java.awt.event.ActionEvent evt) {
        WindowManager.open(PembayaranFrame.class, PembayaranFrame::new);
    }

    /** Pertemuan 12: laporan peserta dibuka dari Jasper (tanpa parameter). */
    private void miLaporanPesertaActionPerformed(java.awt.event.ActionEvent evt) {
        report.ReportService.tampilkanLaporanPeserta();
    }

    /** Pertemuan 13: laporan pendaftaran dicetak per baris terpilih. */
    private void miLaporanPendaftaranActionPerformed(java.awt.event.ActionEvent evt) {
        WindowManager.open(PendaftaranFrame.class, PendaftaranFrame::new);
        JOptionPane.showMessageDialog(this,
                "Pilih satu baris pendaftaran, lalu klik tombol \"Cetak Terpilih\".",
                "Laporan Pendaftaran", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Pertemuan 13: laporan pembayaran berdasarkan rentang tanggal. */
    private void miLaporanPembayaranActionPerformed(java.awt.event.ActionEvent evt) {
        WindowManager.open(LaporanPembayaranFrame.class, LaporanPembayaranFrame::new);
    }

    // ================= LOGOUT & TUTUP =================
    private void miLogoutActionPerformed(java.awt.event.ActionEvent evt) {
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Logout dari aplikasi?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION);
        if (pilihan == JOptionPane.YES_OPTION) {
            WindowManager.closeAll();
            UserSession.clear();
            dispose();
            SwingUtilities.invokeLater(
                    () -> new LoginFrame().setVisible(true));
        }
    }

    private void miTutupActionPerformed(java.awt.event.ActionEvent evt) {
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Tutup aplikasi SIKURSUS?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);
        if (pilihan == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    // ================= POPUP MENU =================
    private void miTentangActionPerformed(java.awt.event.ActionEvent evt) {
        JOptionPane.showMessageDialog(this,
                "SIKURSUS Desktop\nProject PBO - Program Studi Informatika");
    }

    private void miRefreshActionPerformed(java.awt.event.ActionEvent evt) {
        applySession();
        panelDashboard.revalidate();
        panelDashboard.repaint();
    }
}
