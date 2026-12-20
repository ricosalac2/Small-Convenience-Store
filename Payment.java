import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Payment extends JFrame {
    private final Color DARK = new Color(18, 24, 38);
    private final Color CARD = new Color(30, 41, 59);
    private final Color TEAL = new Color(0, 200, 160);
    private DefaultTableModel model;
    private JTable table;
    private JTextField searchField = new JTextField();
    private JComboBox<String> methodBox = new JComboBox<>(new String[]{"All", "Cash", "GCash", "Card"});
    private JLabel totalLabel = new JLabel("Total Collected: P0.00");

    public Payment() {
        setTitle("Convenience POS - Payment");
        setSize(1000, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(DARK);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(DARK);
        header.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        JLabel title = new JLabel("CONVENIENCE POS - PAYMENT");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        totalLabel.setForeground(TEAL);
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.add(title, BorderLayout.WEST);
        header.add(totalLabel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel filters = new JPanel(new GridLayout(1, 3, 8, 8));
        filters.setBackground(DARK);
        filters.setBorder(BorderFactory.createEmptyBorder(0, 15, 10, 15));
        JButton refreshBtn = createButton("REFRESH", TEAL);
        filters.add(searchField);
        filters.add(methodBox);
        filters.add(refreshBtn);

        model = new DefaultTableModel(new String[]{
            "Payment ID", "Sale ID", "Cashier", "Method", "Amount Paid", "Change"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        styleTable(table);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(DARK);
        center.setBorder(BorderFactory.createEmptyBorder(0, 15, 10, 15));
        center.add(filters, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JButton backBtn = createButton("BACK", CARD);
        JButton deleteBtn = createButton("DELETE SELECTED PAYMENT", Color.RED);
        JPanel bottom = new JPanel(new GridLayout(1, 2, 8, 8));
        bottom.setBackground(DARK);
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));
        bottom.add(backBtn);
        bottom.add(deleteBtn);
        add(bottom, BorderLayout.SOUTH);

        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { loadData(); }
        });
        methodBox.addActionListener(e -> loadData());
        refreshBtn.addActionListener(e -> loadData());
        deleteBtn.addActionListener(e -> deletePayment());
        backBtn.addActionListener(e -> dispose());

        setLocationRelativeTo(null);
        setVisible(true);
        loadData();
    }

    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        return btn;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setBackground(CARD);
        table.setForeground(Color.WHITE);
        table.setSelectionBackground(TEAL);
        table.getTableHeader().setBackground(DARK);
        table.getTableHeader().setForeground(Color.WHITE);
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/convenience_pos", "root", "");
    }

    private void loadData() {
        model.setRowCount(0);
        double total = 0;
        String sql = "SELECT p.payment_id, p.sale_id, s.cashier_name, p.payment_method, "
            + "p.amount_paid, p.change_amount FROM payments p "
            + "JOIN sales s ON p.sale_id = s.sale_id "
            + "WHERE CAST(p.sale_id AS CHAR) LIKE ? AND (? = 'All' OR p.payment_method = ?) "
            + "ORDER BY p.payment_id DESC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String method = (String) methodBox.getSelectedItem();
            ps.setString(1, "%" + searchField.getText().trim() + "%");
            ps.setString(2, method);
            ps.setString(3, method);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                total += rs.getDouble("amount_paid") - rs.getDouble("change_amount");
                model.addRow(new Object[]{rs.getInt("payment_id"), rs.getInt("sale_id"),
                    rs.getString("cashier_name"), rs.getString("payment_method"),
                    rs.getDouble("amount_paid"), rs.getDouble("change_amount")});
            }
            if (model.getRowCount() == 0) total = loadSampleData();
        } catch (Exception e) {
            total = loadSampleData();
            JOptionPane.showMessageDialog(this,
                "Hindi nakakonek sa database, sample payments muna pinakita.\n" + e.getMessage(),
                "Database Error", JOptionPane.WARNING_MESSAGE);
        }
        totalLabel.setText(String.format(Locale.US, "Total Collected: P%.2f", total));
    }

    private double loadSampleData() {
        if (model.getRowCount() > 0) return 0;
        Object[][] data = {
            {1, 1, "Jerico B. Salac", "Cash", 150.00, 20.00},
            {2, 2, "Paul Jame Bari", "Cash", 100.00, 32.00}
        };
        String keyword = searchField.getText().trim();
        String method = (String) methodBox.getSelectedItem();
        double total = 0;
        for (Object[] row : data) {
            if (row[1].toString().contains(keyword)
                && ("All".equals(method) || method.equals(row[3]))) {
                model.addRow(row);
                total += (double) row[4] - (double) row[5];
            }
        }
        return total;
    }

    private void deletePayment() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a payment first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this, "Delete selected payment?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
        int paymentId = (int) model.getValueAt(row, 0);
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM payments WHERE payment_id = ?")) {
            ps.setInt(1, paymentId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Payment deleted.");
            loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Payment::new);
    }
}