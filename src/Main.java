import db.DatabaseManager;
import model.Order;
import model.OrderItem;
import model.Product;
import model.ProductCategory;
import model.SalesRecord;
import model.User;
import repository.OrderRepository;
import repository.ProductRepository;
import repository.UserRepository;
import service.AuthService;
import service.DailySalesReport;
import service.PaymentService;
import service.ReportService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    // จุดเริ่มต้นโปรแกรม: เตรียมฐานข้อมูล สมัคร/ล็อกอิน และแสดงเมนูหลักของระบบ
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DatabaseManager databaseManager = new DatabaseManager("poscoffee.db");

        try {
            databaseManager.initialize();
        } catch (RuntimeException e) {
            System.out.println("Database initialization failed: " + e.getMessage());
            scanner.close();
            return;
        }

        UserRepository userRepository = new UserRepository(databaseManager);
        ProductRepository productRepository = new ProductRepository(databaseManager);
        OrderRepository orderRepository = new OrderRepository(databaseManager);
        AuthService authService = new AuthService(userRepository);
        PaymentService paymentService = new PaymentService();
        ReportService reportService = new ReportService();

        productRepository.seedDefaultsIfEmpty();
        Map<String, Product> productCatalog = new LinkedHashMap<>(productRepository.findAllAsMap());

        User staff = authenticateUser(scanner, authService);
        if (staff == null) {
            scanner.close();
            return;
        }

        System.out.println("Login success: " + staff.getUsername());

        boolean includeVat = true;
        double vatRate = 7.0;

        while (staff.isLoggedIn()) {
            System.out.println("\n=== POS Menu ===");
            System.out.println("1) New order");
            System.out.println("2) Daily report");
            System.out.println("3) Manage menu");
            System.out.println("4) Logout");
            System.out.print("Select menu: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    String orderId = generateOrderId();
                    startNewOrder(scanner, orderId, productCatalog, paymentService, orderRepository, includeVat, vatRate);
                    break;
                case "2":
                    showDailyReportMenu(scanner, reportService, orderRepository);
                    break;
                case "3":
                    manageMenu(scanner, productCatalog, productRepository);
                    break;
                case "4":
                    staff.logout();
                    System.out.println("Logout success: " + !staff.isLoggedIn());
                    break;
                default:
                    System.out.println("Invalid menu.");
            }
        }

        scanner.close();
    }

    // เมนูยืนยันตัวตน: เลือกสมัครสมาชิกหรือเข้าสู่ระบบก่อนเข้าใช้งาน POS
    private static User authenticateUser(Scanner scanner, AuthService authService) {
        while (true) {
            System.out.println("\n=== POS Coffee: Authentication ===");
            System.out.println("1) Register");
            System.out.println("2) Login");
            System.out.println("3) Exit");
            System.out.print("Select menu: ");
            String authChoice = scanner.nextLine().trim();

            switch (authChoice) {
                case "1":
                    System.out.println("\n=== Register ===");
                    System.out.print("Create username: ");
                    String registerUsername = scanner.nextLine().trim();
                    System.out.print("Create password: ");
                    String registerPassword = scanner.nextLine().trim();
                    boolean isRegisterSuccess = authService.register(registerUsername, registerPassword);
                    if (isRegisterSuccess) {
                        System.out.println("Register success.");
                    } else {
                        System.out.println("Register failed (invalid input or username already exists).");
                    }
                    break;
                case "2":
                    System.out.println("\n=== Login ===");
                    int maxAttempts = 3;
                    for (int attempt = 1; attempt <= maxAttempts; attempt++) {
                        System.out.print("Username: ");
                        String username = scanner.nextLine().trim();
                        System.out.print("Password: ");
                        String password = scanner.nextLine().trim();

                        User staff = authService.login(username, password);
                        if (staff != null) {
                            return staff;
                        }
                        System.out.println("Login failed (" + attempt + "/" + maxAttempts + ")");
                    }
                    System.out.println("Too many failed attempts. Back to authentication menu.");
                    break;
                case "3":
                    System.out.println("System exit.");
                    return null;
                default:
                    System.out.println("Invalid menu.");
            }
        }
    }

    // สร้างเลขออเดอร์แบบ timestamp เพื่อไม่ให้ชนกันข้ามรอบรัน
    private static String generateOrderId() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
        return "O" + LocalDateTime.now().format(formatter);
    }

    // แสดงรายการสินค้าในระบบทั้งหมดสำหรับใช้งานที่หน้า POS
    private static void printCatalog(Map<String, Product> catalog) {
        System.out.println("Product Catalog:");
        if (catalog.isEmpty()) {
            System.out.println("- No menu available");
            return;
        }
        for (Product product : catalog.values()) {
            System.out.println("- " + product.getCode() + " | " + product.getName()
                    + " | " + formatMoney(product.getPrice()) + " | " + product.getCategory().getDisplayName());
        }
    }

    // เมนูจัดการสินค้า: เพิ่ม แก้ไข ลบ และดูรายการเมนูทั้งหมด
    private static void manageMenu(Scanner scanner,
                                   Map<String, Product> catalog,
                                   ProductRepository productRepository) {
        while (true) {
            System.out.println("\n=== Manage Menu ===");
            System.out.println("1) Add menu");
            System.out.println("2) Edit menu");
            System.out.println("3) Remove menu");
            System.out.println("4) Show all menu");
            System.out.println("5) Back");
            System.out.print("Select menu: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    addMenuProduct(scanner, catalog, productRepository);
                    break;
                case "2":
                    editMenuProduct(scanner, catalog, productRepository);
                    break;
                case "3":
                    removeMenuProduct(scanner, catalog, productRepository);
                    break;
                case "4":
                    printCatalog(catalog);
                    break;
                case "5":
                    return;
                default:
                    System.out.println("Invalid menu.");
            }
        }
    }

    // เพิ่มสินค้าใหม่และบันทึกลงฐานข้อมูล
    private static void addMenuProduct(Scanner scanner,
                                       Map<String, Product> catalog,
                                       ProductRepository productRepository) {
        System.out.println("\n=== Add New Menu ===");
        System.out.print("Product code: ");
        String code = scanner.nextLine().trim().toUpperCase();
        if (code.isBlank()) {
            System.out.println("Product code is required.");
            return;
        }
        if (catalog.containsKey(code)) {
            System.out.println("Product code already exists.");
            return;
        }

        System.out.print("Product name: ");
        String name = scanner.nextLine().trim();
        if (name.isBlank()) {
            System.out.println("Product name is required.");
            return;
        }

        System.out.print("Price: ");
        String priceInput = scanner.nextLine().trim();
        double price = parsePositiveDouble(priceInput);
        if (price <= 0) {
            System.out.println("Invalid price.");
            return;
        }

        ProductCategory category = inputCategory(scanner, null);
        if (category == null) {
            return;
        }

        Product newProduct = new Product(code, name, price, category);
        if (!productRepository.save(newProduct)) {
            System.out.println("Failed to save product.");
            return;
        }

        catalog.put(code, newProduct);
        System.out.println("Added new menu: " + newProduct.getCode() + " - " + newProduct.getName());
    }

    // แก้ไขข้อมูลเมนูเดิมและอัปเดตลงฐานข้อมูล
    private static void editMenuProduct(Scanner scanner,
                                        Map<String, Product> catalog,
                                        ProductRepository productRepository) {
        System.out.println("\n=== Edit Menu ===");
        printCatalog(catalog);
        if (catalog.isEmpty()) {
            return;
        }

        System.out.print("Enter product code to edit: ");
        String code = scanner.nextLine().trim().toUpperCase();
        Product existingProduct = catalog.get(code);
        if (existingProduct == null) {
            System.out.println("Product not found.");
            return;
        }

        System.out.print("New name (current: " + existingProduct.getName() + "): ");
        String name = scanner.nextLine().trim();
        if (name.isBlank()) {
            name = existingProduct.getName();
        }

        System.out.print("New price (current: " + formatMoney(existingProduct.getPrice()) + "): ");
        String priceInput = scanner.nextLine().trim();
        double price = existingProduct.getPrice();
        if (!priceInput.isBlank()) {
            price = parsePositiveDouble(priceInput);
            if (price <= 0) {
                System.out.println("Invalid price.");
                return;
            }
        }

        ProductCategory category = inputCategory(scanner, existingProduct.getCategory());
        if (category == null) {
            return;
        }

        Product updatedProduct = new Product(existingProduct.getCode(), name, price, category);
        if (!productRepository.update(updatedProduct)) {
            System.out.println("Failed to update product.");
            return;
        }

        catalog.put(updatedProduct.getCode(), updatedProduct);
        System.out.println("Updated menu: " + updatedProduct.getCode() + " - " + updatedProduct.getName());
    }

    // ลบสินค้าออกจากระบบและลบในฐานข้อมูล
    private static void removeMenuProduct(Scanner scanner,
                                          Map<String, Product> catalog,
                                          ProductRepository productRepository) {
        System.out.println("\n=== Remove Menu ===");
        printCatalog(catalog);
        if (catalog.isEmpty()) {
            return;
        }

        System.out.print("Enter product code to remove: ");
        String code = scanner.nextLine().trim().toUpperCase();
        Product removedProduct = catalog.get(code);
        if (removedProduct == null) {
            System.out.println("Product not found.");
            return;
        }

        if (!productRepository.deleteByCode(code)) {
            System.out.println("Failed to remove product.");
            return;
        }

        catalog.remove(code);
        System.out.println("Removed menu: " + removedProduct.getCode() + " - " + removedProduct.getName());
    }

    // เมนูรายงานรายวัน: ดูยอดรวมทั้งหมดหรือดูแบบเจาะตามเมนูสินค้า
    private static void showDailyReportMenu(Scanner scanner,
                                            ReportService reportService,
                                            OrderRepository orderRepository) {
        while (true) {
            List<SalesRecord> todayRecords = orderRepository.findSalesRecordsByDate(LocalDate.now());

            System.out.println("\n=== Daily Report ===");
            System.out.println("1) View all sales");
            System.out.println("2) View sales by menu");
            System.out.println("3) Back");
            System.out.print("Select menu: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    showAllSalesReport(reportService, todayRecords, LocalDate.now());
                    break;
                case "2":
                    showSalesByMenu(scanner, todayRecords);
                    break;
                case "3":
                    return;
                default:
                    System.out.println("Invalid menu.");
            }
        }
    }

    // แสดงสรุปยอดขายรายวัน: ยอดรวมและจำนวนสินค้าที่ขายได้
    private static void showAllSalesReport(ReportService reportService, List<SalesRecord> salesRecords, LocalDate date) {
        DailySalesReport report = reportService.generateDailyReport(salesRecords, date);
        System.out.println("\nDaily Sales Report (" + report.getDate() + ")");
        System.out.println("Total sales: " + formatMoney(report.getTotalSales()));
        System.out.println("Sold items:");
        if (report.getSoldProductCounts().isEmpty()) {
            System.out.println("- No sales yet");
        } else {
            report.getSoldProductCounts()
                    .forEach((name, qty) -> System.out.println("- " + name + ": " + qty));
        }
    }

    // แสดงรายงานแบบเจาะเมนู -> เลขออเดอร์ -> รายละเอียดออเดอร์
    private static void showSalesByMenu(Scanner scanner, List<SalesRecord> todayRecords) {
        if (todayRecords.isEmpty()) {
            System.out.println("No sales yet.");
            return;
        }

        while (true) {
            Map<String, String> soldMenus = new LinkedHashMap<>();
            for (SalesRecord salesRecord : todayRecords) {
                for (OrderItem item : salesRecord.getOrder().getItems()) {
                    soldMenus.put(item.getProduct().getCode(), item.getProduct().getName());
                }
            }

            System.out.println("\nMenus sold today:");
            for (Map.Entry<String, String> menu : soldMenus.entrySet()) {
                System.out.println("- " + menu.getKey() + " | " + menu.getValue());
            }

            System.out.print("Enter product code (or B to back): ");
            String selectedCode = scanner.nextLine().trim().toUpperCase();
            if ("B".equals(selectedCode)) {
                return;
            }
            if (!soldMenus.containsKey(selectedCode)) {
                System.out.println("No sales found for this menu.");
                continue;
            }

            List<SalesRecord> matchedOrders = new ArrayList<>();
            for (SalesRecord salesRecord : todayRecords) {
                for (OrderItem item : salesRecord.getOrder().getItems()) {
                    if (item.getProduct().getCode().equals(selectedCode)) {
                        matchedOrders.add(salesRecord);
                        break;
                    }
                }
            }

            while (true) {
                System.out.println("\nOrders for menu " + selectedCode + " (" + soldMenus.get(selectedCode) + "):");
                for (SalesRecord salesRecord : matchedOrders) {
                    System.out.println("- " + salesRecord.getOrder().getOrderId());
                }

                System.out.print("Enter order id to view detail (or B to back): ");
                String orderId = scanner.nextLine().trim().toUpperCase();
                if ("B".equals(orderId)) {
                    break;
                }

                SalesRecord selectedRecord = null;
                for (SalesRecord salesRecord : matchedOrders) {
                    if (salesRecord.getOrder().getOrderId().equalsIgnoreCase(orderId)) {
                        selectedRecord = salesRecord;
                        break;
                    }
                }

                if (selectedRecord == null) {
                    System.out.println("Order not found.");
                    continue;
                }

                showOrderDetail(selectedRecord);
                System.out.print("Press Enter to back to order list...");
                scanner.nextLine();
            }
        }
    }

    // แสดงรายละเอียดออเดอร์ที่ชำระแล้ว: รายการสินค้า ยอดรวม รับเงิน และเงินทอน
    private static void showOrderDetail(SalesRecord salesRecord) {
        System.out.println("\n=== Order Detail ===");
        System.out.println("Order ID: " + salesRecord.getOrder().getOrderId());
        System.out.println("Paid at: " + salesRecord.getPaidAt());
        System.out.println("Items:");
        for (OrderItem item : salesRecord.getOrder().getItems()) {
            System.out.println("- " + item.getProduct().getName()
                    + " x" + item.getQuantity()
                    + " = " + formatMoney(item.getLineTotal()));
        }
        System.out.println("Subtotal: " + formatMoney(salesRecord.getSubtotal()));
        System.out.println("VAT: " + formatMoney(salesRecord.getVatAmount()));
        System.out.println("Total: " + formatMoney(salesRecord.getTotalAmount()));
        System.out.println("Cash received: " + formatMoney(salesRecord.getCashReceived()));
        System.out.println("Change: " + formatMoney(salesRecord.getChangeAmount()));
    }

    // เมนูออเดอร์ใหม่: เพิ่ม/ลบสินค้า และชำระเงินเพื่อบันทึกลงฐานข้อมูล
    private static void startNewOrder(Scanner scanner,
                                      String orderId,
                                      Map<String, Product> catalog,
                                      PaymentService paymentService,
                                      OrderRepository orderRepository,
                                      boolean includeVat,
                                      double vatRate) {
        Order currentOrder = new Order(orderId);
        System.out.println("Created order: " + currentOrder.getOrderId());

        while (true) {
            System.out.println("\n=== New Order Menu (" + currentOrder.getOrderId() + ") ===");
            System.out.println("1) Add product");
            System.out.println("2) Remove product");
            System.out.println("3) Checkout");
            System.out.println("4) Cancel order");
            System.out.print("Select menu: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    printCatalog(catalog);
                    System.out.print("Enter product code: ");
                    String addCode = scanner.nextLine().trim().toUpperCase();
                    Product addProduct = catalog.get(addCode);
                    if (addProduct == null) {
                        System.out.println("Product not found.");
                        break;
                    }
                    System.out.print("Quantity: ");
                    String qtyInput = scanner.nextLine().trim();
                    try {
                        int qty = Integer.parseInt(qtyInput);
                        currentOrder.addProduct(addProduct, qty);
                        System.out.println("Added: " + addProduct.getName() + " x" + qty);
                    } catch (Exception e) {
                        System.out.println("Invalid quantity.");
                    }
                    break;
                case "2":
                    System.out.print("Enter product code to remove: ");
                    String removeCode = scanner.nextLine().trim().toUpperCase();
                    currentOrder.removeProduct(removeCode);
                    System.out.println("Removed if product existed in order.");
                    break;
                case "3":
                    if (currentOrder.getItems().isEmpty()) {
                        System.out.println("Order is empty.");
                        break;
                    }
                    double subtotal = currentOrder.calculateSubtotal();
                    double vatAmount = includeVat ? currentOrder.calculateVat(vatRate) : 0.0;
                    double total = subtotal + vatAmount;

                    System.out.println("Order " + currentOrder.getOrderId() + " total: " + formatMoney(total));
                    System.out.print("Cash received: ");
                    String cashInput = scanner.nextLine().trim();
                    try {
                        double cash = Double.parseDouble(cashInput);
                        double change = paymentService.calculateChange(cash, total);
                        System.out.println("Change: " + formatMoney(change));

                        SalesRecord salesRecord = new SalesRecord(
                                currentOrder,
                                subtotal,
                                vatAmount,
                                total,
                                cash,
                                change,
                                LocalDateTime.now()
                        );
                        orderRepository.saveSalesRecord(salesRecord);
                        System.out.println("Checkout complete.");
                        return;
                    } catch (Exception e) {
                        System.out.println("Payment failed: " + e.getMessage());
                    }
                    break;
                case "4":
                    System.out.println("Order cancelled.");
                    return;
                default:
                    System.out.println("Invalid menu.");
            }
        }
    }

    // แปลงข้อความเป็นเลขทศนิยมที่ต้องมากกว่า 0 ถ้าไม่ถูกต้องจะคืนค่า -1
    private static double parsePositiveDouble(String input) {
        try {
            double value = Double.parseDouble(input);
            return value > 0 ? value : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // รับค่าประเภทสินค้าแบบเลือกตัวเลข และรองรับการคงค่าประเภทเดิมตอนแก้ไข
    private static ProductCategory inputCategory(Scanner scanner, ProductCategory currentCategory) {
        if (currentCategory == null) {
            System.out.println("Category: 1) Coffee  2) Tea  3) Bakery");
            System.out.print("Select category: ");
        } else {
            System.out.println("Category: 1) Coffee  2) Tea  3) Bakery  (Enter to keep current)");
            System.out.print("Select category (current: " + currentCategory.getDisplayName() + "): ");
        }

        String categoryInput = scanner.nextLine().trim();
        if (categoryInput.isBlank() && currentCategory != null) {
            return currentCategory;
        }

        switch (categoryInput) {
            case "1":
                return ProductCategory.COFFEE;
            case "2":
                return ProductCategory.TEA;
            case "3":
                return ProductCategory.BAKERY;
            default:
                System.out.println("Invalid category.");
                return null;
        }
    }

    // จัดรูปแบบตัวเลขเงินให้แสดงทศนิยม 2 ตำแหน่ง
    private static String formatMoney(double amount) {
        return String.format("%.2f", amount);
    }
}
