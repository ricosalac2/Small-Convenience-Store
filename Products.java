import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Products extends JFrame {
    private final Color DARK = new Color(18, 24, 38);
    private final Color CARD = new Color(30, 41, 59);
    private final Color TEAL = new Color(0, 200, 160);
    private DefaultTableModel model;
    private JTable table;
    private JTextField searchField = new JTextField();
    private JTextField nameField = new JTextField();
    private JComboBox<String> categoryBox = new JComboBox<>(new String[]{"Drinks", "Snacks", "Noodles", "Essentials"});
    private JTextField priceField = new JTextField();
    private JTextField stockField = new JTextField();
    private int selectedId = -1;

    public Products() {
        setTitle("Small Convenience Store POS - Products");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(DARK);

        JLabel title = new JLabel("  CONVENIENCE POS - PRODUCTS");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(18, 10, 18, 10));
        add(title, BorderLayout.NORTH);

        JPanel left = new JPanel(new BorderLayout(8, 8));
        left.setBackground(DARK);
        left.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 5));
        left.add(searchField, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"ID", "Product", "Category", "Price", "Stock"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        styleTable(table);
        left.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new BorderLayout(6, 10));
        form.setBackground(CARD);
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        form.setPreferredSize(new Dimension(320, 0));

        JPanel fields = new JPanel(new GridLayout(8, 1, 6, 6));
        fields.setBackground(CARD);
        fields.setPreferredSize(new Dimension(290, 270));
        fields.add(whiteLabel("Product Name:"));
        fields.add(nameField);
        fields.add(whiteLabel("Category:"));
        fields.add(categoryBox);
        fields.add(whiteLabel("Price:"));
        fields.add(priceField);
        fields.add(whiteLabel("Stock:"));
        fields.add(stockField);

        JButton addBtn = createButton("ADD PRODUCT", TEAL);
        JButton updateBtn = createButton("UPDATE PRODUCT", new Color(59, 130, 246));
        JButton deleteBtn = createButton("DELETE PRODUCT", Color.RED);
        JButton clearBtn = createButton("CLEAR", Color.GRAY);

        JPanel buttons = new JPanel(new GridLayout(4, 1, 6, 8));
        buttons.setBackground(CARD);
        buttons.setPreferredSize(new Dimension(290, 235));
        buttons.add(addBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);
        buttons.add(clearBtn);

        form.add(fields, BorderLayout.NORTH);
        form.add(buttons, BorderLayout.SOUTH);
        add(left, BorderLayout.CENTER);
        add(form, BorderLayout.EAST);

        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { loadData(); }
        });
        table.getSelectionModel().addListSelectionListener(e -> selectRow());
        addBtn.addActionListener(e -> saveProduct(false));
        updateBtn.addActionListener(e -> saveProduct(true));
        deleteBtn.addActionListener(e -> deleteProduct());
        clearBtn.addActionListener(e -> clearForm());

        setLocationRelativeTo(null);
        setVisible(true);
        loadData();
    }

    private JLabel whiteLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return label;
    }

    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(290, 55));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 17));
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
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/convenience_pos", "root", "");
    }

    private void loadData() {
        model.setRowCount(0);
        String sql = "SELECT * FROM products WHERE product_name LIKE ? OR category LIKE ? ORDER BY product_id";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            String keyword = "%" + searchField.getText().trim() + "%";
            ps.setString(1, keyword);
            ps.setString(2, keyword);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt("product_id"), rs.getString("product_name"),
                        rs.getString("category"), rs.getDouble("price"), rs.getInt("stock_quantity")});
            }
            if (model.getRowCount() == 0) loadSampleData();
        } catch (Exception e) {
            loadSampleData();
            JOptionPane.showMessageDialog(this, "Not Connected to Database, sample products.\n" + e.getMessage(),
                    "Database Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void loadSampleData() {
        if (model.getRowCount() > 0) return;
        Object[][] data = {
            {1, "Coke 1.5L", "Drinks", 65.00, 50}, {2, "Sprite 500ml", "Drinks", 35.00, 40},
            {3, "Mineral Water 500ml", "Drinks", 20.00, 60}, {4, "Chippy", "Snacks", 15.00, 100},
            {5, "Piattos Cheese", "Snacks", 28.00, 80}, {6, "Kopiko Brown Coffee", "Drinks", 12.00, 120},
            {7, "Pancit Canton Calamansi", "Noodles", 18.00, 90}, {8, "Lucky Me Beef", "Noodles", 16.00, 70},
            {9, "Bioderm Soap", "Essentials", 45.00, 30}, {10, "Colgate Toothpaste", "Essentials", 75.00, 25}
        };
        String keyword = searchField.getText().trim().toLowerCase();
        for (Object[] row : data) {
            if (row[1].toString().toLowerCase().contains(keyword)
                    || row[2].toString().toLowerCase().contains(keyword)) model.addRow(row);
        }
    }

    private void selectRow() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selectedId = (int) model.getValueAt(row, 0);
        nameField.setText(model.getValueAt(row, 1).toString());
        categoryBox.setSelectedItem(model.getValueAt(row, 2).toString());
        priceField.setText(model.getValueAt(row, 3).toString());
        stockField.setText(model.getValueAt(row, 4).toString());
    }

    private void saveProduct(boolean update) {
        try {
            String name = nameField.getText().trim();
            String category = (String) categoryBox.getSelectedItem();
            double price = Double.parseDouble(priceField.getText().trim());
            int stock = Integer.parseInt(stockField.getText().trim());
            if (name.isEmpty() || price <= 0 || stock < 0) throw new IllegalArgumentException("Invalid product details.");
            if (update && selectedId < 0) throw new IllegalArgumentException("Select a product first.");
            String sql = update
                ? "UPDATE products SET product_name = ?, category = ?, price = ?, stock_quantity = ? WHERE product_id = ?"
                : "INSERT INTO products (product_name, category, price, stock_quantity) VALUES (?, ?, ?, ?)";
            try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, name); ps.setString(2, category);
                ps.setDouble(3, price); ps.setInt(4, stock);
                if (update) ps.setInt(5, selectedId);
                ps.executeUpdate();
            }
            JOptionPane.showMessageDialog(this, update ? "Product updated." : "Product added.");
            clearForm(); loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteProduct() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Select a product first.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Delete this product?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE product_id = ?")) {
            ps.setInt(1, selectedId);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Product deleted.");
            clearForm(); loadData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        selectedId = -1;
        nameField.setText(""); priceField.setText(""); stockField.setText("");
        categoryBox.setSelectedIndex(0);
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Products::new);
    }
}
