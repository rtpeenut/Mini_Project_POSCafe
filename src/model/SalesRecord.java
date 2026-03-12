package model;

import java.time.LocalDateTime;

public class SalesRecord {
    private final Order order;
    private final double subtotal;
    private final double vatAmount;
    private final double totalAmount;
    private final double cashReceived;
    private final double changeAmount;
    private final LocalDateTime paidAt;

    public SalesRecord(Order order,
                       double subtotal,
                       double vatAmount,
                       double totalAmount,
                       double cashReceived,
                       double changeAmount,
                       LocalDateTime paidAt) {
        this.order = order;
        this.subtotal = subtotal;
        this.vatAmount = vatAmount;
        this.totalAmount = totalAmount;
        this.cashReceived = cashReceived;
        this.changeAmount = changeAmount;
        this.paidAt = paidAt;
    }

    public Order getOrder() {
        return order;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getVatAmount() {
        return vatAmount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public double getCashReceived() {
        return cashReceived;
    }

    public double getChangeAmount() {
        return changeAmount;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }
}
