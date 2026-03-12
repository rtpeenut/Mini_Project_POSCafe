package service;

public class PaymentService {

    public double calculateChange(double cashReceived, double totalAmount) {
        if (cashReceived < totalAmount) {
            throw new IllegalArgumentException("Cash received is not enough");
        }
        return cashReceived - totalAmount;
    }
}
