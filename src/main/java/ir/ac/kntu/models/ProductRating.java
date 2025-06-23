package ir.ac.kntu.models;

public class ProductRating {
    private int productId;
    private int customerId;
    private int rating;
    private String comment;
    private String customerName;
    
    public ProductRating(int productId, int customerId, int rating, String comment, String customerName) {
        this.productId = productId;
        this.customerId = customerId;
        this.rating = rating;
        this.comment = comment;
        this.customerName = customerName;
    }

    public int getProductId() {
        return productId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public String getCustomerName() {
        return customerName;
    }
    
}
