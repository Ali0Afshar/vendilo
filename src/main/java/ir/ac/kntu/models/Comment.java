package ir.ac.kntu.models;

import java.time.Instant;

import ir.ac.kntu.util.Calendar;

public class Comment {
    private int customerId;
    private int productId;
    private String customerName;
    private int rating;
    private String comment;
    private Instant createAt;
    
    public Comment(int customerId, int productId, String customerName, int rating, String comment, Instant createAt) {
        this.customerId = customerId;
        this.productId = productId;
        this.customerName = customerName;
        this.rating = rating;
        this.comment = comment;
        this.createAt = createAt;
    }

    public int getCustomerId() {
        return customerId;
    }

    public int getProductId() {
        return productId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public Instant getCreateAt() {
        return createAt;
    }

    public String display() {
        return customerName + " Rating: " + rating + " At " + Calendar.formatReadable(createAt) +
                "\n" + comment;
    }
}
