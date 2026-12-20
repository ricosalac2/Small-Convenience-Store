import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class OrderItem extends JFrame {
    private DefaultTableModel model;
    private JTextField searchField;
    private JTable table;

    private final Color BG = new Color(7, 28, 45);
    private final Color TABLE_BG = new Color(54, 105, 143);
    private final Color HEADER_BG = new Color(6, 24, 40);
    private final Color TEAL = new Color(0, 180, 170);
    private final Color BLUE = new Color(30, 130, 180);

    public OrderItem() {
        setTitle("Order Items");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(BG);

        JLabel title = new JLabel("CONVENIENCE POS - ORDER ITEMS");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(18, 20, 5, 20));
        add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBackground(BG);
        center.setBorder(BorderFactory.createEmptyBorder(10, 20, 15, 20));

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setBackground(BG);
        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setBackground(BG);
        JLabel searchLabel = new JLabel("Search product / Sale ID:");
        searchLabel.setFont(new Font("Arial", Font.BOLD, 14));
        searchLabel.setForeground(Color.WHITE);
        searchField = new JTextField();
        searchField.setFont(new Font("Arial", Font.PLAIN, 15));
        searchPanel.add(searchLabel, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        top.add(searchPanel, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setBackground(BG);
        JButton searchBtn = styledButton("SEARCH", TEAL);
        JButton refreshBtn = styledButton("REFRESH", BLUE);
        JButton deleteBtn = styledButton("DELETE", new Color(200, 60, 60));
        buttons.add(searchBtn);
        buttons.add(refreshBtn);
        buttons.add(deleteBtn);
        top.add(buttons, BorderLayout.EAST);
        center.add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{
                "Item ID", "Sale ID", "Product ID", "Product Name", "Quantity", "Subtotal"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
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

        int[] widths = {90, 100, 110, 280, 110, 140};
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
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

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(BG);
        JButton backBtn = styledButton("BACK", new Color(200, 60, 60));
        backBtn.addActionListener(e -> dispose());
        bottom.add(backBtn, BorderLayout.EAST);
        center.add(bottom, BorderLayout.SOUTH);

        add(center, BorderLayout.CENTER);

        searchBtn.addActionListener(e -> loadItems(searchField.getText().trim()));
        refreshBtn.addActionListener(e -> {
            searchField.setText("");
            loadItems("");
        });
        deleteBtn.addActionListener(e -> deleteSelected());

        loadItems("");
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

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/convenience_pos", "root", "");
    }

    private void loadItems(String keyword) {
        model.setRowCount(0);
        String sql = "SELECT oi.item_id, oi.sale_id, oi.product_id, p.product_name, "
                + "oi.quantity, oi.subtotal "
                + "FROM order_items oi "
                + "LEFT JOIN products p ON p.product_id = oi.product_id "
                + "WHERE p.product_name LIKE ? OR CAST(oi.sale_id AS CHAR) LIKE ? "
                + "ORDER BY oi.item_id DESC";

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("item_id"),
                        rs.getInt("sale_id"),
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getInt("quantity"),
                        String.format("%.2f", rs.getDouble("subtotal"))
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an item first.");
            return;
        }
        int itemId = Integer.parseInt(model.getValueAt(row, 0).toString());
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete item ID " + itemId + "?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(
                     "DELETE FROM order_items WHERE item_id = ?")) {
            ps.setInt(1, itemId);
            ps.executeUpdate();
            loadItems(searchField.getText().trim());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new OrderItem().setVisible(true));
    }
}