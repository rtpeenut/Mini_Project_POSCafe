package ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.*;
import repository.OrderRepository;
import service.PaymentService;

public class ModernOrderDialog extends JDialog {
    private static final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color DARK_COLOR = new Color(52, 73, 94);

    private final Map<String, Product> productCatalog;
    private final OrderRepository orderRepository;
    private final PaymentService paymentService;
    private final Order currentOrder;
    
    private DefaultTableModel orderTableModel;
    private JTable orderTable;
    private JLabel totalLabel;

    public ModernOrderDialog(Frame parent, Map<String, Product> productCatalog,
                            OrderRepository orderRepository, PaymentService paymentService) {
        super(parent, "🛒 New Order", true);
        this.productCatalog = productCatalog;
        this.orderRepository = orderRepository;
        this.paymentService = paymentService;
        this.currentOrder = new Order(generateOrderId());
        
        setupDialog();
    }

    private void setupDialog() {
        setSize(1000, 700);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("New Order - " + currentOrder.getOrderId());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);

        headerPanel.add(titleLabel, BorderLayout.WEST);

        // Main content
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(new Color(248, 249, 250));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Left panel - Product selection
        JPanel leftPanel = createProductPanel();
        
        // Right panel - Order details
        JPanel rightPanel = createOrderPanel();

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setResizeWeight(0.6);
        splitPane.setBorder(null);

        mainPanel.add(splitPane, BorderLayout.CENTER);

        // Bottom panel - Actions
        JPanel bottomPanel = createActionPanel();

        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createProductPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 221, 225), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel("🍽️ Available Products");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(DARK_COLOR);

        // Product grid
        JPanel productGrid = new JPanel(new GridLayout(0, 2, 10, 10));
        productGrid.setBackground(Color.WHITE);

        for (Product product : productCatalog.values()) {
            productGrid.add(createProductCard(product));
        }

        JScrollPane scrollPane = new JScrollPane(productGrid);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(Box.createVerticalStrut(15), BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createProductCard(Product product) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 221, 225), 1),
            new EmptyBorder(15, 15, 15, 15)
        ));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Product info
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);

        JLabel nameLabel = new JLabel(product.getName());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLabel.setForeground(DARK_COLOR);

        JLabel codeLabel = new JLabel(product.getCode());
        codeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        codeLabel.setForeground(new Color(127, 140, 141));

        JLabel priceLabel = new JLabel("฿" + String.format("%.2f", product.getPrice()));
        priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        priceLabel.setForeground(SUCCESS_COLOR);

        infoPanel.add(nameLabel);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(codeLabel);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(priceLabel);

        // Category icon
        JLabel iconLabel = new JLabel(getCategoryIcon(product.getCategory()));
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));

        card.add(iconLabel, BorderLayout.WEST);
        card.add(infoPanel, BorderLayout.CENTER);

        // Click handler
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                addProductToOrder(product);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(248, 249, 250));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(Color.WHITE);
            }
        });

        return card;
    }
    private JPanel createOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 221, 225), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel("🧾 Order Summary");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(DARK_COLOR);

        // Order table
        String[] columns = {"Product", "Price", "Qty", "Total"};
        orderTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        orderTable = new JTable(orderTableModel);
        orderTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        orderTable.setRowHeight(35);
        orderTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        orderTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Custom cell renderer
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        orderTable.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        orderTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        orderTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        JScrollPane tableScrollPane = new JScrollPane(orderTable);
        tableScrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 221, 225), 1));

        // Total panel
        JPanel totalPanel = new JPanel(new BorderLayout());
        totalPanel.setOpaque(false);
        totalPanel.setBorder(new EmptyBorder(15, 0, 0, 0));

        totalLabel = new JLabel("Total: ฿0.00");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        totalLabel.setForeground(SUCCESS_COLOR);
        totalLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        JButton removeButton = createModernButton("🗑️ Remove Selected", DANGER_COLOR, Color.WHITE);
        removeButton.addActionListener(e -> removeSelectedItem());

        totalPanel.add(removeButton, BorderLayout.WEST);
        totalPanel.add(totalLabel, BorderLayout.EAST);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(Box.createVerticalStrut(15));
        panel.add(tableScrollPane, BorderLayout.CENTER);
        panel.add(totalPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 221, 225)),
            new EmptyBorder(20, 30, 20, 30)
        ));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        buttonPanel.setOpaque(false);

        JButton cancelButton = createModernButton("❌ Cancel", new Color(149, 165, 166), Color.WHITE);
        JButton checkoutButton = createModernButton("💳 Checkout", SUCCESS_COLOR, Color.WHITE);

        cancelButton.addActionListener(e -> dispose());
        checkoutButton.addActionListener(e -> processCheckout());

        buttonPanel.add(cancelButton);
        buttonPanel.add(checkoutButton);

        panel.add(buttonPanel, BorderLayout.EAST);
        return panel;
    }

    private void addProductToOrder(Product product) {
        String qtyStr = JOptionPane.showInputDialog(this, 
            "Enter quantity for " + product.getName() + ":", "1");
        
        if (qtyStr != null && !qtyStr.trim().isEmpty()) {
            try {
                int quantity = Integer.parseInt(qtyStr.trim());
                if (quantity > 0) {
                    currentOrder.addProduct(product, quantity);
                    refreshOrderTable();
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid quantity!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void removeSelectedItem() {
        int selectedRow = orderTable.getSelectedRow();
        if (selectedRow >= 0) {
            String productCode = (String) orderTableModel.getValueAt(selectedRow, 0);
            // Extract code from "Name (CODE)" format
            String code = productCode.substring(productCode.lastIndexOf("(") + 1, productCode.lastIndexOf(")"));
            currentOrder.removeProduct(code);
            refreshOrderTable();
        } else {
            JOptionPane.showMessageDialog(this, "Please select an item to remove.", "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void refreshOrderTable() {
        orderTableModel.setRowCount(0);
        
        for (OrderItem item : currentOrder.getItems()) {
            orderTableModel.addRow(new Object[]{
                item.getProduct().getName() + " (" + item.getProduct().getCode() + ")",
                "฿" + String.format("%.2f", item.getProduct().getPrice()),
                item.getQuantity(),
                "฿" + String.format("%.2f", item.getLineTotal())
            });
        }

        double subtotal = currentOrder.calculateSubtotal();
        double vat = currentOrder.calculateVat(7.0);
        double total = subtotal + vat;
        
        totalLabel.setText(String.format("Subtotal: ฿%.2f | VAT: ฿%.2f | Total: ฿%.2f", subtotal, vat, total));
    }

    private void processCheckout() {
        if (currentOrder.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Order is empty!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double subtotal = currentOrder.calculateSubtotal();
        double vat = currentOrder.calculateVat(7.0);
        double total = subtotal + vat;

        String cashStr = JOptionPane.showInputDialog(this,
            String.format("Total Amount: ฿%.2f\nEnter cash received:", total),
            String.format("%.2f", total));

        if (cashStr != null && !cashStr.trim().isEmpty()) {
            try {
                double cash = Double.parseDouble(cashStr.trim());
                double change = paymentService.calculateChange(cash, total);
                
                SalesRecord salesRecord = new SalesRecord(
                    currentOrder, subtotal, vat, total, cash, change, LocalDateTime.now()
                );
                
                orderRepository.saveSalesRecord(salesRecord);
                
                JOptionPane.showMessageDialog(this,
                    String.format("✅ Payment Successful!\n\nChange: ฿%.2f", change),
                    "Checkout Complete",
                    JOptionPane.INFORMATION_MESSAGE);
                
                dispose();
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, 
                    "Payment failed: " + e.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JButton createModernButton(String text, Color bgColor, Color textColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(textColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(150, 40));
        return button;
    }

    private String getCategoryIcon(ProductCategory category) {
        switch (category) {
            case COFFEE: return "☕";
            case TEA: return "🍵";
            case BAKERY: return "🥐";
            default: return "🍽️";
        }
    }

    private String generateOrderId() {
        return "ORD" + System.currentTimeMillis();
    }
}