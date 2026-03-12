package model;

public enum ProductCategory {
    COFFEE("กาแฟ"),
    TEA("ชา"),
    BAKERY("เบเกอรี่");

    private final String displayName;

    ProductCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
