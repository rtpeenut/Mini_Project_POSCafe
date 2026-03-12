package ui;

import java.awt.*;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Product;
import model.ProductCategory;
import repository.ProductRepository;

public class ModernMenuDialog extends JDialog {
    private static final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private static final Color WARNING_COLOR = new Color(241, 196, 15);
    private static final Color DANGER_COLOR = new Color(231, 76, 60);
    private static final Color DARK_COLOR = new Color(52, 73, 94);

    private final ProductRepository productRepository;
    private Map<String, Product> productCatalog;
    private DefaultTableModel tableModel;
    private JTable productTable;

    public ModernMenuDialog(Frame parent, ProductRepository productRepository, 
                           Map<String, Product> productCatalog) {
        super(parent, "📋 Manage Menu", true);
        this.productRepository = productRepository;
        this.productCatalog = productCatalog;
        
        setupDialog();
        refreshTable();
    }

    private void setupDialog() {
        setSize(900, 600);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(WARNING_COLOR);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("📋 Menu Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);

        headerPanel.add(titleLabel, BorderLayout.WEST);

        // Main content
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(248, 249, 250));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Table panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 221, 225), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));

        // Create table
        String[] columns = {"Code", "Name", "Price", "Category", "Actions"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(tableModel);
        productTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        productTable.setRowHeight(40);
        productTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Custom cell renderer for price column
        DefaultTableCellRenderer priceRenderer = new DefaultTableCellRenderer();
        priceRenderer.setHorizontalAlignment(JLabel.RIGHT);
        productTable.getColumnModel().getColumn(2).setCellRenderer(priceRenderer);

        // Custom cell renderer for category column
        DefaultTableCellRenderer categoryRenderer = new DefaultTableCellRenderer();
        categoryRenderer.setHorizontalAlignment(JLabel.CENTER);
        productTable.getColumnModel().getColumn(3).setCellRenderer(categoryRenderer);

        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 221, 225), 1));

        tablePanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(tablePanel, BorderLayout.CENTER);

        // Action buttons panel
        JPanel actionPanel = createActionPanel();

        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
        add(actionPanel, BorderLayout.SOUTH);
    }

    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 221, 225)),
            new EmptyBorder(20, 30, 20, 30)
        ));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftPanel.setOpaque(false);

        JButton addButton = createModernButton("➕ Add Product", SUCCESS_COLOR, Color.WHITE);
        JButton editButton = createModernButton("✏️ Edit Selected", PRIMARY_COLOR, Color.WHITE);
        JButton deleteButton = createModernButton("🗑️ Delete Selected", DANGER_COLOR, Color.WHITE);

        addButton.addActionListener(e -> addProduct());
        editButton.addActionListener(e -> editSelectedProduct());
        deleteButton.addActionListener(e -> deleteSelectedProduct());

        leftPanel.add(addButton);
        leftPanel.add(editButton);
        leftPanel.add(deleteButton);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightPanel.setOpaque(false);

        JButton refreshButton = createModernButton("🔄 Refresh", new Color(149, 165, 166), Color.WHITE);
        JButton closeButton = createModernButton("❌ Close", DARK_COLOR, Color.WHITE);

        refreshButton.addActionListener(e -> refreshTable());
        closeButton.addActionListener(e -> dispose());

        rightPanel.add(refreshButton);
        rightPanel.add(closeButton);

        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.EAST);

        return panel;
    }

    private void addProduct() {
        ProductEditorDialog dialog = new ProductEditorDialog(this, null);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            Product newProduct = dialog.getProduct();
            if (productCatalog.containsKey(newProduct.getCode())) {
                JOptionPane.showMessageDialog(this, 
                    "Product code already exists!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (productRepository.save(newProduct)) {
                productCatalog.put(newProduct.getCode(), newProduct);
                refreshTable();
                JOptionPane.showMessageDialog(this, 
                    "Product added successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Failed to save product!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editSelectedProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, 
                "Please select a product to edit.", 
                "Info", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String code = (String) tableModel.getValueAt(selectedRow, 0);
        Product currentProduct = productCatalog.get(code);

        ProductEditorDialog dialog = new ProductEditorDialog(this, currentProduct);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            Product updatedProduct = dialog.getProduct();
            if (productRepository.update(updatedProduct)) {
                productCatalog.put(updatedProduct.getCode(), updatedProduct);
                refreshTable();
                JOptionPane.showMessageDialog(this, 
                    "Product updated successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Failed to update product!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelectedProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, 
                "Please select a product to delete.", 
                "Info", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String code = (String) tableModel.getValueAt(selectedRow, 0);
        String name = (String) tableModel.getValueAt(selectedRow, 1);

        int result = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete '" + name + "' (" + code + ")?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            if (productRepository.deleteByCode(code)) {
                productCatalog.remove(code);
                refreshTable();
                JOptionPane.showMessageDialog(this, 
                    "Product deleted successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Failed to delete product!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        productCatalog = productRepository.findAllAsMap();

        for (Product product : productCatalog.values()) {
            tableModel.addRow(new Object[]{
                product.getCode(),
                product.getName(),
                "฿" + String.format("%.2f", product.getPrice()),
                getCategoryDisplay(product.getCategory()),
                "Edit | Delete"
            });
        }
    }

    private String getCategoryDisplay(ProductCategory category) {
        String icon = getCategoryIcon(category);
        return icon + " " + category.getDisplayName();
    }

    private String getCategoryIcon(ProductCategory category) {
        switch (category) {
            case COFFEE: return "☕";
            case TEA: return "🍵";
            case BAKERY: return "🥐";
            default: return "🍽️";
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
}