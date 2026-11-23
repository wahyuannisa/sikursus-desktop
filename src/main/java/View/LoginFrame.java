package view;

import dao.UserDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import model.User;
import util.UserSession;

/** Form Login - titik masuk aplikasi SIKURSUS Desktop (Pertemuan 11). */
public class LoginFrame extends JFrame {

    private final UserDAO userDAO = new UserDAO();

    private JLabel lblTitle;
    private JLabel lblInfo;
    private JTextField txtUsername;
    private JPasswordField pwdPassword;
    private JButton btnLogin;
    private JButton btnKeluar;

    public LoginFrame() {
        initComponents();
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(btnLogin);
    }

    private void initComponents() {
        setTitle("Login - SIKURSUS Desktop");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        lblTitle = new JLabel("SIKURSUS Desktop", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(new Color(14, 30, 80));

        JLabel sub = new JLabel(
                "Sistem Informasi Manajemen Kursus & Pelatihan",
                SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(90, 100, 120));

        JPanel head = new JPanel(new BorderLayout(0, 4));
        head.setOpaque(false);
        head.add(lblTitle, BorderLayout.NORTH);
        head.add(sub, BorderLayout.CENTER);
        head.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));
        root.add(head, BorderLayout.NORTH);

        txtUsername = new JTextField(20);
        pwdPassword = new JPasswordField(20);
        txtUsername.setPreferredSize(new Dimension(260, 32));
        pwdPassword.setPreferredSize(new Dimension(260, 32));

        btnLogin = new JButton("Login");
        btnLogin.setBackground(new Color(37, 99, 235));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogin.addActionListener(this::btnLoginActionPerformed);

        btnKeluar = new JButton("Keluar");
        btnKeluar.setFocusPainted(false);
        btnKeluar.addActionListener(this::btnKeluarActionPerformed);

        lblInfo = new JLabel("Masukkan akun SIKURSUS", SwingConstants.CENTER);
        lblInfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblInfo.setForeground(new Color(90, 100, 120));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(4, 0, 4, 0);

        g.gridy = 0;
        form.add(lblInfo, g);
        g.gridy = 1;
        form.add(new JLabel("Username"), g);
        g.gridy = 2;
        form.add(txtUsername, g);
        g.gridy = 3;
        form.add(new JLabel("Password"), g);
        g.gridy = 4;
        form.add(pwdPassword, g);
        g.gridy = 5;
        g.insets = new Insets(14, 0, 4, 0);
        form.add(btnLogin, g);
        g.gridy = 6;
        g.insets = new Insets(4, 0, 4, 0);
        form.add(btnKeluar, g);

        root.add(form, BorderLayout.CENTER);
        setContentPane(root);
        pack();
    }

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {
        String username = txtUsername.getText().trim();
        char[] password = pwdPassword.getPassword();

        if (username.isEmpty() || password.length == 0) {
            JOptionPane.showMessageDialog(this,
                    "Username dan password wajib diisi.");
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        btnLogin.setEnabled(false);
        try {
            User user = userDAO.authenticate(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this,
                        "Login gagal. Periksa username, password, atau status user.",
                        "Login Gagal",
                        JOptionPane.WARNING_MESSAGE);
                pwdPassword.setText("");
                pwdPassword.requestFocus();
                return;
            }
            UserSession.setCurrentUser(user);
            dispose();
            SwingUtilities.invokeLater(
                    () -> new DashboardFrame().setVisible(true));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Tidak dapat mengakses database: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(password, '\0');
            btnLogin.setEnabled(true);
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void btnKeluarActionPerformed(java.awt.event.ActionEvent evt) {
        System.exit(0);
    }
}
