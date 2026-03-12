package ui;

import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.SalesRecord;
import repository.OrderRepository;
import service.DailySalesReport;
import service.ReportService;

public class ModernReportDialog extends JDialog {
    private static final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private static final Color DARK_COLOR = new Color(52, 73, 94);

    private final OrderRepository orderRepository;
    private final ReportService reportService;
    private JTextArea reportArea;

    public ModernReportDialog(Frame parent, OrderRepository orderRepository, ReportService reportService) {
        super(parent, "📊 Daily Sales Report", true);
        this.orderRepository = orderRepository;
        this.reportService = reportService;
        
        setupDialog();
        loadTodayReport();
    }

    private void setupDialog() {
        setSize(800, 600);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel titleLabel = new JLabel("📊 Daily Sales Report");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);

        JLabel dateLabel = new JLabel("Date: " + LocalDate.now().toString());
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dateLabel.setForeground(Color.WHITE);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(dateLabel, BorderLayout.EAST);

        // Main content
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(248, 249, 250));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Report panel
        JPanel reportPanel = new JPanel(new BorderLayout());
        reportPanel.setBackground(Color.WHITE);
        reportPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 221, 225), 1),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel reportTitleLabel = new JLabel("📈 Sales Summary");
        reportTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        reportTitleLabel.setForeground(DARK_COLOR);

        reportArea = new JTextArea();
        reportArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        reportArea.setEditable(false);
        reportArea.setBackground(new Color(248, 249, 250));
        reportArea.setBorder(new EmptyBorder(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(reportArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 221, 225), 1));

        reportPanel.add(reportTitleLabel, BorderLayout.NORTH);
        reportPanel.add(Box.createVerticalStrut(15));
        reportPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(reportPanel, BorderLayout.CENTER);

        // Action panel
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

        JButton refreshButton = createModernButton("🔄 Refresh", SUCCESS_COLOR, Color.WHITE);
        refreshButton.addActionListener(e -> loadTodayReport());

        leftPanel.add(refreshButton);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightPanel.setOpaque(false);

        JButton closeButton = createModernButton("❌ Close", DARK_COLOR, Color.WHITE);
        closeButton.addActionListener(e -> dispose());

        rightPanel.add(closeButton);

        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.EAST);

        return panel;
    }

    private void loadTodayReport() {
        List<SalesRecord> todayRecords = orderRepository.findSalesRecordsByDate(LocalDate.now());
        DailySalesReport report = reportService.generateDailyReport(todayRecords, LocalDate.now());
        
        StringBuilder reportText = new StringBuilder();
        
        // Header
        reportText.append("═══════════════════════════════════════════════════════════\n");
        reportText.append("                    DAILY SALES REPORT\n");
        reportText.append("═══════════════════════════════════════════════════════════\n\n");
        
        // Date and basic info
        reportText.append("📅 Report Date: ").append(report.getDate()).append("\n");
        reportText.append("🕐 Generated At: ").append(java.time.LocalDateTime.now().format(
            java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"))).append("\n\n");
        
        // Sales summary
        reportText.append("💰 SALES SUMMARY\n");
        reportText.append("───────────────────────────────────────────────────────────\n");
        reportText.append(String.format("Total Sales Amount: ฿%.2f\n", report.getTotalSales()));
        reportText.append(String.format("Number of Orders: %d\n", todayRecords.size()));
        
        if (!todayRecords.isEmpty()) {
            double avgOrderValue = report.getTotalSales() / todayRecords.size();
            reportText.append(String.format("Average Order Value: ฿%.2f\n", avgOrderValue));
        }
        
        reportText.append("\n");
        
        // Product sales breakdown
        reportText.append("📦 PRODUCT SALES BREAKDOWN\n");
        reportText.append("───────────────────────────────────────────────────────────\n");
        
        if (report.getSoldProductCounts().isEmpty()) {
            reportText.append("No sales recorded for today.\n");
        } else {
            report.getSoldProductCounts().forEach((productName, quantity) -> {
                reportText.append(String.format("• %-30s: %3d units\n", productName, quantity));
            });
        }
        
        reportText.append("\n");
        
        // Order details
        if (!todayRecords.isEmpty()) {
            reportText.append("🧾 ORDER DETAILS\n");
            reportText.append("───────────────────────────────────────────────────────────\n");
            
            for (int i = 0; i < Math.min(todayRecords.size(), 10); i++) {
                SalesRecord record = todayRecords.get(i);
                reportText.append(String.format("Order #%s - ฿%.2f (%s)\n", 
                    record.getOrder().getOrderId(),
                    record.getTotalAmount(),
                    record.getPaidAt().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
                ));
            }
            
            if (todayRecords.size() > 10) {
                reportText.append(String.format("... and %d more orders\n", todayRecords.size() - 10));
            }
        }
        
        reportText.append("\n═══════════════════════════════════════════════════════════\n");
        reportText.append("                    END OF REPORT\n");
        reportText.append("═══════════════════════════════════════════════════════════");
        
        reportArea.setText(reportText.toString());
        reportArea.setCaretPosition(0);
    }

    private JButton createModernButton(String text, Color bgColor, Color textColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(textColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(120, 40));
        return button;
    }
}