import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class OrderItem extends JFrame {
    private DefaultTableModel model;
    private JTable table;
    private JTextField searchField;

    public OrderItem() {
        setTitle("Order Items");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(20);
        JButton searchBtn = new JButton("Search");
        JButton refreshBtn = new JButton("Refresh");
        JButton deleteBtn = new JButton("Delete");
        top.add(new JLabel("Search product / Sale ID:"));
        top.add(searchField);
        top.add(searchBtn);
        top.add(refreshBtn);
        top.add(deleteBtn);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Item ID", "Sale ID", "Product ID",
                             "Product Name", "Quantity", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        searchBtn.addActionListener(e -> loadItems(searchField.getText().trim()));
        refreshBtn.addActionListener(e -> {
            searchField.setText("");
            loadItems("");
        });
        deleteBtn.addActionListener(e -> deleteItem());

        loadItems("");
        setVisible(true);
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/convenience_pos", "root", "");
    }

    private void loadItems(String keyword) {
        model.setRowCount(0);
        String sql = "SELECT si.item_id, si.sale_id, si.product_id, p.product_name, "
                + "si.quantity, si.subtotal FROM sale_items si "
                + "JOIN products p ON p.product_id = si.product_id "
                + "WHERE p.product_name LIKE ? OR CAST(si.sale_id AS CHAR) LIKE ? "
                + "ORDER BY si.item_id DESC";
        try (Connection conn = getConnection();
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
                        rs.getDouble("subtotal")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteItem() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pumili muna ng item sa table.");
            return;
        }
        int itemId = (int) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete item ID " + itemId + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "DELETE FROM sale_items WHERE item_id = ?")) {
            ps.setInt(1, itemId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Item deleted successfully.");
            loadItems(searchField.getText().trim());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}