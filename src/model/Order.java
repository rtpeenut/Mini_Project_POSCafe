package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class Order {
    private final String orderId;
    private final LocalDateTime createdAt;
    private final List<OrderItem> items = new ArrayList<>();

    public Order(String orderId) {
        this(orderId, LocalDateTime.now());
    }

    public Order(String orderId, LocalDateTime createdAt) {
        this.orderId = orderId;
        this.createdAt = createdAt;
    }

    public void addProduct(Product product, int quantity) {
        for (OrderItem item : items) {
            if (item.getProduct().getCode().equals(product.getCode())) {
                item.addQuantity(quantity);
                return;
            }
        }
        items.add(new OrderItem(product, quantity));
    }

    public void removeProduct(String productCode) {
        Iterator<OrderItem> iterator = items.iterator();
        while (iterator.hasNext()) {
            OrderItem item = iterator.next();
            if (item.getProduct().getCode().equals(productCode)) {
                iterator.remove();
                return;
            }
        }
    }

    public double calculateSubtotal() {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getLineTotal();
        }
        return total;
    }

    public double calculateVat(double vatRatePercent) {
        return calculateSubtotal() * (vatRatePercent / 100.0);
    }

    public double calculateTotal(boolean includeVat, double vatRatePercent) {
        if (!includeVat) {
            return calculateSubtotal();
        }
        return calculateSubtotal() + calculateVat(vatRatePercent);
    }

    public String getOrderId() {
        return orderId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}
