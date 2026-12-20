import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {
    private final Color DARK = new Color(18, 24, 38);
    private final Color CARD = new Color(30, 41, 59);
    private final Color TEAL = new Color(0, 200, 160);
    private String cashier;

    public Dashboard(String cashierName) {
        cashier = cashierName;
        setTitle("Convenience POS - Dashboard | " + cashier);
        setSize(900, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(DARK);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(DARK);
        header.setBorder(BorderFactory.createEmptyBorder(22, 25, 22, 25));
        JLabel title = new JLabel("CONVENIENCE POS - DASHBOARD");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        JLabel user = new JLabel("Cashier: " + cashier);
        user.setForeground(TEAL);
        header.add(title, BorderLayout.WEST);
        header.add(user, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
        JPanel panel = new JPanel(new GridLayout(3, 2, 18, 18));
        panel.setBackground(DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));
        JButton productsBtn = menuButton("PRODUCTS");
        JButton salesBtn = menuButton("SALES");
        JButton paymentBtn = menuButton("PAYMENT");
        JButton reportsBtn = menuButton("SALES REPORTS");
        JButton orderItemBtn = menuButton("ORDER ITEM");
        JButton logoutBtn = menuButton("LOGOUT");

        productsBtn.addActionListener(e -> new Products());
        salesBtn.addActionListener(e -> new Sales(cashier));
        paymentBtn.addActionListener(e -> new Payment());
        reportsBtn.addActionListener(e -> new SalesReports().setVisible(true));
        orderItemBtn.addActionListener(e -> new OrderItem().setVisible(true));
        logoutBtn.addActionListener(e -> {
            new LoginForm();
            dispose();
        });
        panel.add(productsBtn);
        panel.add(salesBtn);
        panel.add(paymentBtn);
        panel.add(reportsBtn);
        panel.add(orderItemBtn);
        panel.add(logoutBtn);
        
        add(panel, BorderLayout.CENTER);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JButton menuButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(CARD);
        btn.setForeground(TEAL);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 20));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(TEAL, 2));
        return btn;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Dashboard("Jerico B. Salac"));
    }
}
