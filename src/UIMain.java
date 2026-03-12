import com.formdev.flatlaf.FlatIntelliJLaf;
import db.DatabaseManager;
import repository.OrderRepository;
import repository.ProductRepository;
import repository.UserRepository;
import service.AuthService;
import service.PaymentService;
import service.ReportService;
import ui.POSAppFrame;

import javax.swing.JOptionPane;
import javax.swing.UIManager;

public class UIMain {
    public static void main(String[] args) {
        // Setup FlatLaf theme
        try {
            UIManager.setLookAndFeel(new FlatIntelliJLaf());
        } catch (Exception e) {
            System.err.println("Failed to initialize FlatLaf theme: " + e.getMessage());
        }

        DatabaseManager databaseManager = new DatabaseManager("poscoffee.db");
        try {
            databaseManager.initialize();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Database initialization failed:\n" + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        UserRepository userRepository = new UserRepository(databaseManager);
        ProductRepository productRepository = new ProductRepository(databaseManager);
        OrderRepository orderRepository = new OrderRepository(databaseManager);
        AuthService authService = new AuthService(userRepository);
        PaymentService paymentService = new PaymentService();
        ReportService reportService = new ReportService();

        POSAppFrame.launchOnEdt(
                authService,
                productRepository,
                orderRepository,
                paymentService,
                reportService
        );
    }
}
