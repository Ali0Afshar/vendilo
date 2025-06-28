package ir.ac.kntu.models;

import java.util.List;

import ir.ac.kntu.database.CustomerDAO;
import ir.ac.kntu.database.HelperProductDAO;
import ir.ac.kntu.database.ProductDAO;
import ir.ac.kntu.database.SellerDAO;
import ir.ac.kntu.enums.ProductType;

public abstract class Product {
    private int id;
    private ProductType type;
    private String name;
    private double price;
    private int count;
    private int sellerId;
    private double averageRating;
    private int voteCount = 0;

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

    public int getSellerId() {
        return sellerId;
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

    public void setCount(int count) {
        this.count = count;
    }

    public void addCount(int count) {
        if (this.count + count < 0) {
            return;
        }

        this.count += count;
        HelperProductDAO.updateProductIntField(id, "count", this.count);
    }

    public double getAverageRating() {
        return averageRating;
    }

    public String getSellerState() {
        return SellerDAO.getSellerState(sellerId);
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    public int getVoteCount() {
        return voteCount;
    }

    public void setVoteCount(int voteCount) {
        this.voteCount = voteCount;
    }

    public String displayProduct() {
        String info = "Name: " + name +
                "\nProduct type: " + type.name() +
                "\nAverage rating out of " + voteCount + " votes: " + averageRating +
                "\nPrice: " + price;

        if (count == 0) {
            info += "\nOut of stock";
        }

        return info;
    }

    public String displayForSubscribers() {
        String info = "Name: " + name +
        "\nProduct type: " + type.name() +
        "\nAverage rating out of " + voteCount + " votes: " + averageRating +
        "\nPrice: " + price + 
        "\nVendilo plus discount price: " + price * (1 - (VendiloPlus.getPRODUCT_DISCOUNTS_PERCENTAGE() / 100));

        if (count == 0) {
            info += "\nOut of stock";
        }

        return info;
    }

    public String displayProductWithCountInShoppingCart(int customerId) {
        return displayProduct() + "\nCount: " + CustomerDAO.getProductCountInShoppingCart(customerId, id);
    }

    public String getProductDetail() {
        String storeName = SellerDAO.getStoreTitleById(sellerId);
        String storeState = SellerDAO.getStoreStateById(sellerId);

        return "Product type: " + type.name() +
                "\nname: " + name +
                "\nAverage rating out of " + voteCount + " votes: " + averageRating +
                "\nstore name: " + storeName +
                "\nstore state: " + storeState +
                "\nPrice: " + price;
    }

    public String getDetailForSubscribers() {
        String storeName = SellerDAO.getStoreTitleById(sellerId);
        String storeState = SellerDAO.getStoreStateById(sellerId);

        return "Product type: " + type.name() +
                "\nname: " + name +
                "\nAverage rating out of " + voteCount + " votes: " + averageRating +
                "\nstore name: " + storeName +
                "\nstore state: " + storeState +
                "\nPrice: " + price +
                "\nVendilo plus discount price: " + price * (1 - (VendiloPlus.getPRODUCT_DISCOUNTS_PERCENTAGE() / 100));
    }

    public String getProductDetailForSeller() {
        return "Product type: " + type.name() +
                "\nname: " + name +
                "\nPrice: " + price +
                "\nAverage rating out of " + voteCount + " votes: " + averageRating +
                "\nCount: " + count;
    }

    public boolean rate(ProductRating productRating) {
        if (HelperProductDAO.hasCustomerRated(productRating.getCustomerId(), id)) {
            return false;
        }

        HelperProductDAO.rateProduct(productRating);
        return true;
    }

    public List<Comment> getProductComments() {
        return ProductDAO.getProductCommentsById(id);
    }
}
