import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class SalesReports extends JFrame {
    private DefaultTableModel model;
    private JTextField searchField;
    private JLabel totalLabel;

    private final Color BG = new Color(7, 28, 45);
    private final Color TABLE_BG = new Color(54, 105, 143);
    private final Color HEADER_BG = new Color(6, 24, 40);
    private final Color TEAL = new Color(0, 180, 170);
    private final Color BLUE = new Color(30, 130, 180);

    public SalesReports() {
        setTitle("Small Convenience Store POS - Sales Reports");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(BG);

        JLabel title = new JLabel("CONVENIENCE POS - SALES REPORTS");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(18, 20, 5, 20));
        add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBackground(BG);
        center.setBorder(BorderFactory.createEmptyBorder(10, 20, 15, 20));

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setBackground(BG);
        searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 15));
        top.add(searchField, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setBackground(BG);
        JButton searchBtn = styledButton("SEARCH", TEAL);
        JButton refreshBtn = styledButton("REFRESH", BLUE);
        buttons.add(searchBtn);
        buttons.add(refreshBtn);
        top.add(buttons, BorderLayout.EAST);
        center.add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{
                "Sale ID", "Date", "Total", "Payment Method", "Amount Paid", "Change"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setRowHeight(30);
        table.setBackground(TABLE_BG);
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(140, 180, 205));
        table.setSelectionBackground(new Color(35, 80, 115));
        table.setSelectionForeground(Color.WHITE);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 14));
        header.setBackground(HEADER_BG);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 36));

        int[] widths = {80, 230, 120, 180, 160, 140};
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(JLabel.LEFT);
        renderer.setBackground(TABLE_BG);
        renderer.setForeground(Color.WHITE);
        renderer.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(TABLE_BG);
        scroll.setBorder(BorderFactory.createLineBorder(TABLE_BG));
        center.add(scroll, BorderLayout.CENTER);

        totalLabel = new JLabel("Total Sales: 0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 18));
        totalLabel.setForeground(Color.WHITE);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(BG);
        bottom.add(totalLabel, BorderLayout.WEST);
        JButton backBtn = styledButton("BACK", new Color(200, 60, 60));
        backBtn.addActionListener(e -> dispose());
        bottom.add(backBtn, BorderLayout.EAST);
        center.add(bottom, BorderLayout.SOUTH);

        add(center, BorderLayout.CENTER);

        searchBtn.addActionListener(e -> loadSales(searchField.getText().trim()));
        refreshBtn.addActionListener(e -> {
            searchField.setText("");
            loadSales("");
        });

        loadSales("");
    }

    private JButton styledButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(120, 36));
        return btn;
    }

    private void loadSales(String keyword) {
        model.setRowCount(0);
        double grandTotal = 0;
        String sql = "SELECT s.sale_id, s.sale_date, s.total_amount, "
                + "p.payment_method, p.amount_paid, p.change_amount "
                + "FROM sales s LEFT JOIN payments p ON p.sale_id = s.sale_id "
                + "WHERE CAST(s.sale_id AS CHAR) LIKE ? OR p.payment_method LIKE ? "
                + "ORDER BY s.sale_id DESC";

        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/convenience_pos", "root", "");
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                double total = rs.getDouble("total_amount");
                grandTotal += total;
                model.addRow(new Object[]{
                        rs.getInt("sale_id"),
                        rs.getTimestamp("sale_date"),
                        String.format("%.2f", total),
                        rs.getString("payment_method"),
                        String.format("%.2f", rs.getDouble("amount_paid")),
                        String.format("%.2f", rs.getDouble("change_amount"))
                });
            }
            totalLabel.setText("Total Sales: " + String.format("%.2f", grandTotal));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SalesReports().setVisible(true));
    }
}