package ir.ac.kntu;

public abstract class Product {
    private ProductType type; 
    private String name;
    private float price;
    private int count;
    private int sellerId;
    
    public Product(ProductType type, String name, float price, int count, int sellerId) {
        this.type = type;
        this.name = name;
        this.price = price;
        this.count = count;
        this.sellerId = sellerId;
    }
}

enum ProductType {
    DIGITAL_PRODUCT, BOOK
}
