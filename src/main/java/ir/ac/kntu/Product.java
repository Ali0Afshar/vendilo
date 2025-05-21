package ir.ac.kntu;

import ir.ac.kntu.database.CustomerDAO;
import ir.ac.kntu.database.SellerDAO;

public abstract class Product {
    private int id;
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

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public ProductType getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getCount() {
        return count;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public String getSellerState() {
        SellerDAO dao = new SellerDAO();
        return dao.getSellerState(sellerId);
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    public String displayProduct() {
        String info = "Name: " + name +
                "\nProduct type: " + type.name() +
                "\nPrice: " + price +
                " | average rating: " + averageRating;

        if (count == 0) {
            info += "\nOut of stock";
        }

        return info;
    }

    public String displayProductWithCountInShoppingCart(int customerId) {
        CustomerDAO dao = new CustomerDAO();
        return displayProduct() + "\nCount: " + dao.getProductCountInShoppingCart(customerId, id);
    }

    public String getProductDetail() {
        SellerDAO dao = new SellerDAO();
        String storeName = dao.getStoreTitleById(sellerId);
        String storeState = dao.getStoreStateById(sellerId);

        return "Product type: " + type.name() +
                "\nname: " + name +
                "\nPrice: " + price + " | average rating: " + averageRating +
                "\nstore name: " + storeName + " | store state: " + storeState;
    }
}
