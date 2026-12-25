package view;

import api.AuthApiClient;
import model.UserSession;

import javax.swing.*;
import java.awt.*;

public class LoginDialog extends JDialog {

    private final JTextField txtUsername;
    private final JPasswordField txtPassword;
    private final AuthApiClient authClient;
    private UserSession authenticatedSession;

    public LoginDialog(Frame owner, AuthApiClient authClient) {
        super(owner, "Login - Sistem Work Order PT Alexander Cipta Karya", true);
        this.authClient = authClient;

        setSize(380, 225);
        setLocationRelativeTo(owner);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JLabel lblTitle = new JLabel("Masuk ke Sistem Work Order", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(12, 10, 4, 10));
        add(lblTitle, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(6, 20, 6, 20));
        form.add(new JLabel("Username:"));
        txtUsername = new JTextField("admin");
        form.add(txtUsername);

        form.add(new JLabel("Password:"));
        txtPassword = new JPasswordField();
        form.add(txtPassword);
        add(form, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout());
        JLabel lblHint = new JLabel("Akun demo: admin/admin123 (ADMIN) | operator/op123 (OPERATOR)", JLabel.CENTER);
        lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblHint.setForeground(Color.GRAY);
        south.add(lblHint, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        JButton btnLogin = new JButton("Login");
        JButton btnBatal = new JButton("Batal");
        buttons.add(btnLogin);
        buttons.add(btnBatal);
        south.add(buttons, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnLogin);

        btnLogin.addActionListener(e -> handleLogin());
        btnBatal.addActionListener(e -> {
            authenticatedSession = null;
            dispose();
        });
    }

    private void handleLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            authenticatedSession = authClient.login(user, pass);
            dispose();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Gagal", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Tidak dapat terhubung ke Backend Server (localhost:8080).\nPastikan workorder-backend sudah berjalan.",
                    "Koneksi Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    public UserSession showDialog() {
        setVisible(true);
        return authenticatedSession;
    }
}
