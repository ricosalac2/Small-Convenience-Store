import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginForm extends JFrame {
    private final Color DARK = new Color(18, 24, 38);
    private final Color CARD = new Color(30, 41, 59);
    private final Color TEAL = new Color(0, 200, 160);
    private JTextField userField = new JTextField();
    private JPasswordField passField = new JPasswordField();

    public LoginForm() {
        setTitle("Convenience POS - Login");
        setSize(420, 360);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(DARK);
        JLabel title = new JLabel("CONVENIENCE POS", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(30, 0, 10, 0));
        add(title, BorderLayout.NORTH);
        JPanel panel = new JPanel(new GridLayout(5, 1, 8, 8));
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 35, 20, 35));
        JButton loginBtn = new JButton("LOGIN");
        loginBtn.setBackground(TEAL);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.add(whiteLabel("Username:"));
        panel.add(userField);
        panel.add(whiteLabel("Password:"));
        panel.add(passField);
        panel.add(loginBtn);
        add(panel, BorderLayout.CENTER);
        loginBtn.addActionListener(e -> login());
        passField.addActionListener(e -> login());
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JLabel whiteLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        return label;
    }

    private void login() {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter username and password.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String sql = "SELECT full_name, role FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/convenience_pos", "root", "");
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String name = rs.getString("full_name");
                JOptionPane.showMessageDialog(this, "Welcome, " + name + " (" + rs.getString("role") + ")");
                new Dashboard(name);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            if (username.equals("admin") && password.equals("admin123")) {
                JOptionPane.showMessageDialog(this, "Database not connected. Demo login muna.\n" + e.getMessage(),
                    "Warning", JOptionPane.WARNING_MESSAGE);
                new Dashboard("Jerico B. Salac");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginForm::new);
    }
}
