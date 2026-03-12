package service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;

public class DailySalesReport {
    private final LocalDate date;
    private final double totalSales;
    private final Map<String, Integer> soldProductCounts;

    public DailySalesReport(LocalDate date, double totalSales, Map<String, Integer> soldProductCounts) {
        this.date = date;
        this.totalSales = totalSales;
        this.soldProductCounts = soldProductCounts;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getTotalSales() {
        return totalSales;
    }

    public Map<String, Integer> getSoldProductCounts() {
        return Collections.unmodifiableMap(soldProductCounts);
    }
}
