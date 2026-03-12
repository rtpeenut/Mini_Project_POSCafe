package ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.Product;
import model.ProductCategory;

public class ProductEditorDialog extends JDialog {
    private static final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private static final Color DARK_COLOR = new Color(52, 73, 94);

    private JTextField codeField;
    private JTextField nameField;
    private JTextField priceField;
    private JComboBox<ProductCategory> categoryCombo;
    private boolean confirmed = false;
    private Product originalProduct;

    public ProductEditorDialog(Dialog parent, Product product) {
        super(parent, product == null ? "Add New Product" : "Edit Product", true);
        this.originalProduct = product;
        setupDialog();
    }

    private void setupDialog() {
        setSize(500, 400);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(originalProduct == null ? SUCCESS_COLOR : PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel(originalProduct == null ? "➕ Add New Product" : "✏️ Edit Product");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(30, 40, 20, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.anchor = GridBagConstraints.WEST;

        // Product Code
        JLabel codeLabel = new JLabel("Product Code *");
        codeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        codeLabel.setForeground(DARK_COLOR);

        codeField = new JTextField(20);
        codeField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        codeField.setPreferredSize(new Dimension(300, 35));
        styleTextField(codeField);

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(codeLabel, gbc);
        gbc.gridy = 1;
        formPanel.add(codeField, gbc);

        // Product Name
        JLabel nameLabel = new JLabel("Product Name *");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLabel.setForeground(DARK_COLOR);

        nameField = new JTextField(20);
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        nameField.setPreferredSize(new Dimension(300, 35));
        styleTextField(nameField);

        gbc.gridy = 2;
        formPanel.add(nameLabel, gbc);
        gbc.gridy = 3;
        formPanel.add(nameField, gbc);

        // Price
        JLabel priceLabel = new JLabel("Price (฿) *");
        priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        priceLabel.setForeground(DARK_COLOR);

        priceField = new JTextField(20);
        priceField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        priceField.setPreferredSize(new Dimension(300, 35));
        styleTextField(priceField);

        gbc.gridy = 4;
        formPanel.add(priceLabel, gbc);
        gbc.gridy = 5;
        formPanel.add(priceField, gbc);

        // Category
        JLabel categoryLabel = new JLabel("Category *");
        categoryLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        categoryLabel.setForeground(DARK_COLOR);

        categoryCombo = new JComboBox<>(ProductCategory.values());
        categoryCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        categoryCombo.setPreferredSize(new Dimension(300, 35));
        categoryCombo.setRenderer(new CategoryComboRenderer());

        gbc.gridy = 6;
        formPanel.add(categoryLabel, gbc);
        gbc.gridy = 7;
        formPanel.add(categoryCombo, gbc);

        // Fill existing data if editing
        if (originalProduct != null) {
            codeField.setText(originalProduct.getCode());
            codeField.setEditable(false);
            codeField.setBackground(new Color(248, 249, 250));
            nameField.setText(originalProduct.getName());
            priceField.setText(String.format("%.2f", originalProduct.getPrice()));
            categoryCombo.setSelectedItem(originalProduct.getCategory());
        }

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 20));
        buttonPanel.setBackground(Color.WHITE);

        JButton cancelButton = createModernButton("Cancel", new Color(149, 165, 166), Color.WHITE);
        JButton saveButton = createModernButton(originalProduct == null ? "Add Product" : "Update Product", 
                                              originalProduct == null ? SUCCESS_COLOR : PRIMARY_COLOR, Color.WHITE);

        cancelButton.addActionListener(e -> dispose());
        saveButton.addActionListener(e -> {
            if (validateAndSave()) {
                confirmed = true;
                dispose();
            }
        });

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Focus on first editable field
        SwingUtilities.invokeLater(() -> {
            if (originalProduct == null) {
                codeField.requestFocus();
            } else {
                nameField.requestFocus();
            }
        });
    }

    private void styleTextField(JTextField field) {
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 221, 225), 1),
            new EmptyBorder(8, 12, 8, 12)
        ));
    }

    private boolean validateAndSave() {
        String code = codeField.getText().trim().toUpperCase();
        String name = nameField.getText().trim();
        String priceText = priceField.getText().trim();
        ProductCategory category = (ProductCategory) categoryCombo.getSelectedItem();

        // Validation
        if (code.isEmpty()) {
            showError("Product code is required.");
            codeField.requestFocus();
            return false;
        }

        if (name.isEmpty()) {
            showError("Product name is required.");
            nameField.requestFocus();
            return false;
        }

        if (priceText.isEmpty()) {
            showError("Price is required.");
            priceField.requestFocus();
            return false;
        }

        double price;
        try {
            price = Double.parseDouble(priceText);
            if (price <= 0) {
                showError("Price must be greater than 0.");
                priceField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Invalid price format.");
            priceField.requestFocus();
            return false;
        }

        if (category == null) {
            showError("Please select a category.");
            return false;
        }

        return true;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public Product getProduct() {
        if (!confirmed) return null;

        String code = codeField.getText().trim().toUpperCase();
        String name = nameField.getText().trim();
        double price = Double.parseDouble(priceField.getText().trim());
        ProductCategory category = (ProductCategory) categoryCombo.getSelectedItem();

        return new Product(code, name, price, category);
    }

    private JButton createModernButton(String text, Color bgColor, Color textColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(textColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(130, 35));
        return button;
    }

    private class CategoryComboRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value instanceof ProductCategory) {
                ProductCategory category = (ProductCategory) value;
                String icon = getCategoryIcon(category);
                setText(icon + " " + category.getDisplayName());
            }
            
            return this;
        }
    }

    private String getCategoryIcon(ProductCategory category) {
        switch (category) {
            case COFFEE: return "☕";
            case TEA: return "🍵";
            case BAKERY: return "🥐";
            default: return "🍽️";
        }
    }
}