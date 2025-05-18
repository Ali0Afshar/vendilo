package ir.ac.kntu;

public abstract class Product {
    private ProductType type; 
    private String name;
    private double price;
    private int count;
    private int sellerId;
    private double averageRating = 0;

    public Product(ProductType type, String name, double price, int count, int sellerId) {
        this.type = type;
        this.name = name;
        this.price = price;
        this.count = count;
        this.sellerId = sellerId;
    }

    public String displayProduct() {
        return "Name: " + name + 
        "\nProduct type: " + type.name() + 
        "\nPrice: " + price +
        " | average rating: " + averageRating;
    }
}
