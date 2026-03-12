package model;

public class Product {
    private final String code;
    private final String name;
    private final double price;
    private final ProductCategory category;

    public Product(String code, String name, double price, ProductCategory category) {
        this.code = code;
        this.name = name;
        this.price = price;
        this.category = category;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public ProductCategory getCategory() {
        return category;
    }
}
