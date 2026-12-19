import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Locale;

public class Sales extends JFrame {
    private final Color DARK = new Color(18, 24, 38);
    private final Color CARD = new Color(30, 41, 59);
    private final Color TEAL = new Color(0, 200, 160);
    private DefaultTableModel productModel, cartModel;
    private JTable productTable, cartTable;
    private JTextField searchField, paidField;
    private JComboBox<String> categoryBox, paymentBox;
    private JLabel totalLabel, changeLabel;
    private double total = 0;
    private String cashier;

    public Sales(String cashierName) {
        cashier = cashierName;
        setTitle("Convenience POS - Sales | " + cashier);
        setSize(1100, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(DARK);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(DARK);
        header.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        JLabel title = new JLabel("CONVENIENCE POS - SALES");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        JLabel cashierLabel = new JLabel("Cashier: " + cashier);
        cashierLabel.setForeground(TEAL);
        header.add(title, BorderLayout.WEST);
        header.add(cashierLabel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel left = new JPanel(new BorderLayout(8, 8));
        left.setBackground(DARK);
        left.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 5));
        searchField = new JTextField();
        categoryBox = new JComboBox<>(new String[]{"All", "Drinks", "Snacks", "Noodles", "Essentials"});
        JPanel filters = new JPanel(new GridLayout(1, 2, 8, 8));
        filters.setBackground(DARK);
        filters.add(searchField);
        filters.add(categoryBox);
        left.add(filters, BorderLayout.NORTH);
        productModel = new DefaultTableModel(new String[]{"ID", "Product", "Category", "Price", "Stock"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        productTable = new JTable(productModel);
        styleTable(productTable);
        left.add(new JScrollPane(productTable), BorderLayout.CENTER);
        JButton addBtn = createButton("ADD TO CART", TEAL);
        left.add(addBtn, BorderLayout.SOUTH);

        JPanel right = new JPanel(new BorderLayout(8, 8));
        right.setBackground(DARK);
        right.setBorder(BorderFactory.createEmptyBorder(12, 5, 12, 15));
        right.setPreferredSize(new Dimension(450, 0));
        JLabel cartTitle = new JLabel("ORDER ITEMS");
        cartTitle.setForeground(Color.WHITE);
        cartTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        right.add(cartTitle, BorderLayout.NORTH);
        cartModel = new DefaultTableModel(new String[]{"ID", "Product", "Qty", "Price", "Subtotal"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new JTable(cartModel);
        styleTable(cartTable);
        right.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel payment = new JPanel(new GridLayout(5, 2, 8, 8));
        payment.setBackground(CARD);
        payment.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        totalLabel = new JLabel("P0.00");
        totalLabel.setForeground(TEAL);
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        changeLabel = new JLabel("P0.00");
        changeLabel.setForeground(Color.WHITE);
        paidField = new JTextField("0.00");
        paymentBox = new JComboBox<>(new String[]{"Cash", "GCash", "Card"});
        JButton checkoutBtn = createButton("CHECKOUT", TEAL);
        JButton removeBtn = createButton("REMOVE ITEM", Color.RED);
        JButton clearBtn = createButton("CLEAR CART", Color.GRAY);
        payment.add(whiteLabel("TOTAL:"));
        payment.add(totalLabel);
        payment.add(whiteLabel("Payment Method:"));
        payment.add(paymentBox);
        payment.add(whiteLabel("Amount Paid:"));
        payment.add(paidField);
        payment.add(whiteLabel("CHANGE:"));
        payment.add(changeLabel);
        payment.add(checkoutBtn);
        payment.add(clearBtn);
        right.add(payment, BorderLayout.SOUTH);

        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBackground(DARK);
        rightPanel.add(right, BorderLayout.CENTER);
        rightPanel.add(removeBtn, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, rightPanel);
        split.setDividerLocation(620);
        add(split, BorderLayout.CENTER);

        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { loadData(); }
        });
        categoryBox.addActionListener(e -> loadData());
        addBtn.addActionListener(e -> addToCart());
        removeBtn.addActionListener(e -> removeItem());
        clearBtn.addActionListener(e -> clearCart());
        checkoutBtn.addActionListener(e -> checkout());
        paidField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { calculateChange(); }
        });

        setLocationRelativeTo(null);
        setVisible(true);
        loadData();
    }

    private JLabel whiteLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        return label;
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
        productModel.setRowCount(0);
        String sql = "SELECT product_id, product_name, category, price, stock_quantity "
            + "FROM products WHERE stock_quantity > 0 AND product_name LIKE ? "
            + "AND (? = 'All' OR category = ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String category = (String) categoryBox.getSelectedItem();
            ps.setString(1, "%" + searchField.getText().trim() + "%");
            ps.setString(2, category);
            ps.setString(3, category);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                productModel.addRow(new Object[]{
                    rs.getInt("product_id"), rs.getString("product_name"),
                    rs.getString("category"), rs.getDouble("price"),
                    rs.getInt("stock_quantity")});
            }
            if (productModel.getRowCount() == 0) loadSampleData();
        } catch (Exception e) {
            loadSampleData();
            JOptionPane.showMessageDialog(this,
                "Hindi nakakonek sa database, sample products muna pinakita.\n" + e.getMessage(),
                "Database Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void loadSampleData() {
        if (productModel.getRowCount() > 0) return;
        Object[][] data = {
            {1, "Coke 1.5L", "Drinks", 65.00, 50},
            {2, "Sprite 500ml", "Drinks", 35.00, 40},
            {3, "Mineral Water 500ml", "Drinks", 20.00, 60},
            {4, "Chippy", "Snacks", 15.00, 100},
            {5, "Piattos Cheese", "Snacks", 28.00, 80},
            {6, "Kopiko Brown Coffee", "Drinks", 12.00, 120},
            {7, "Pancit Canton Calamansi", "Noodles", 18.00, 90},
            {8, "Lucky Me Beef", "Noodles", 16.00, 70},
            {9, "Bioderm Soap", "Essentials", 45.00, 30},
            {10, "Colgate Toothpaste", "Essentials", 75.00, 25}
        };
        String keyword = searchField.getText().trim().toLowerCase();
        String category = (String) categoryBox.getSelectedItem();
        for (Object[] row : data) {
            if (row[1].toString().toLowerCase().contains(keyword)
                    && ("All".equals(category) || category.equals(row[2]))) {
                productModel.addRow(row);
            }
        }
    }

    private void addToCart() {
        int row = productTable.getSelectedRow();
        if (row < 0) {
            showError("Please select a product.");
            return;
        }
        int id = (int) productModel.getValueAt(row, 0);
        String name = (String) productModel.getValueAt(row, 1);
        double price = ((Number) productModel.getValueAt(row, 3)).doubleValue();
        int stock = (int) productModel.getValueAt(row, 4);
        String input = JOptionPane.showInputDialog(this, "Enter quantity:", "1");
        if (input == null) return;
        try {
            int qty = Integer.parseInt(input.trim());
            if (qty <= 0) {
                showError("Quantity must be greater than zero.");
                return;
            }
            int cartRow = findCartItem(id);
            int oldQty = cartRow >= 0 ? (int) cartModel.getValueAt(cartRow, 2) : 0;
            if (oldQty + qty > stock) {
                showError("Insufficient stock! Available: " + stock);
                return;
            }
            if (cartRow >= 0) {
                int newQty = oldQty + qty;
                cartModel.setValueAt(newQty, cartRow, 2);
                cartModel.setValueAt(price * newQty, cartRow, 4);
            } else {
                cartModel.addRow(new Object[]{id, name, qty, price, price * qty});
            }
            updateTotal();
        } catch (NumberFormatException e) {
            showError("Please enter a valid whole number.");
        }
    }

    private int findCartItem(int id) {
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            if ((int) cartModel.getValueAt(i, 0) == id) return i;
        }
        return -1;
    }

    private void removeItem() {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            showError("Select an item from the cart.");
            return;
        }
        if (confirm("Remove selected item?")) {
            cartModel.removeRow(row);
            updateTotal();
        }
    }

    private void clearCart() {
        if (confirm("Clear all cart items?")) {
            cartModel.setRowCount(0);
            paidField.setText("0.00");
            updateTotal();
        }
    }

    private void updateTotal() {
        total = 0;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            total += ((Number) cartModel.getValueAt(i, 4)).doubleValue();
        }
        totalLabel.setText(String.format(Locale.US, "P%.2f", total));
        calculateChange();
    }

    private void calculateChange() {
        try {
            double paid = Double.parseDouble(paidField.getText().trim());
            if (!Double.isFinite(paid) || paid < 0) changeLabel.setText("Invalid amount");
            else if (paid < total) changeLabel.setText("Insufficient payment");
            else changeLabel.setText(String.format(Locale.US, "P%.2f", paid - total));
        } catch (NumberFormatException e) {
            changeLabel.setText("Invalid amount");
        }
    }

    private void checkout() {
        if (cartModel.getRowCount() == 0) {
            showError("Cart is empty.");
            return;
        }
        double paid;
        try {
            paid = Double.parseDouble(paidField.getText().trim());
            if (!Double.isFinite(paid) || paid <= 0 || paid < total) {
                showError("Invalid or insufficient payment.");
                return;
            }
        } catch (NumberFormatException e) {
            showError("Enter a valid payment amount.");
            return;
        }
        double change = paid - total;
        String method = (String) paymentBox.getSelectedItem();
        if (!confirm("Confirm checkout?\nTotal: P" + total + "\nPaid: P" + paid + "\nChange: P" + change)) return;
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                int saleId;
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO sales (total_amount, cashier_name) VALUES (?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setDouble(1, total);
                    ps.setString(2, cashier);
                    ps.executeUpdate();
                    ResultSet keys = ps.getGeneratedKeys();
                    if (!keys.next()) throw new SQLException("Sale ID not generated.");
                    saleId = keys.getInt(1);
                }
                try (PreparedStatement item = conn.prepareStatement(
                        "INSERT INTO sale_items (sale_id, product_id, quantity, subtotal) VALUES (?, ?, ?, ?)");
                     PreparedStatement stock = conn.prepareStatement(
                        "UPDATE products SET stock_quantity = stock_quantity - ? WHERE product_id = ? AND stock_quantity >= ?")) {
                    for (int i = 0; i < cartModel.getRowCount(); i++) {
                        int id = (int) cartModel.getValueAt(i, 0);
                        int qty = (int) cartModel.getValueAt(i, 2);
                        double subtotal = ((Number) cartModel.getValueAt(i, 4)).doubleValue();
                        stock.setInt(1, qty);
                        stock.setInt(2, id);
                        stock.setInt(3, qty);
                        if (stock.executeUpdate() != 1)
                            throw new SQLException("Insufficient stock for product ID: " + id);
                        item.setInt(1, saleId);
                        item.setInt(2, id);
                        item.setInt(3, qty);
                        item.setDouble(4, subtotal);
                        item.executeUpdate();
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO payments (sale_id, payment_method, amount_paid, change_amount) VALUES (?, ?, ?, ?)")) {
                    ps.setInt(1, saleId);
                    ps.setString(2, method);
                    ps.setDouble(3, paid);
                    ps.setDouble(4, change);
                    ps.executeUpdate();
                }
                conn.commit();
                JOptionPane.showMessageDialog(this,
                    "SALE SUCCESSFUL!\nSale ID: " + saleId + "\nTotal: P" + total
                    + "\nPaid: P" + paid + "\nChange: P" + change + "\nPayment: " + method);
                cartModel.setRowCount(0);
                paidField.setText("0.00");
                updateTotal();
                loadData();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        } catch (Exception e) {
            showError("Checkout Error: " + e.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Confirm",
            JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Sales("Jerico B. Salac"));
    }
}