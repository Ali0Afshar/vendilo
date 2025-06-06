package ir.ac.kntu.models;

import java.time.Instant;
import java.util.List;

import ir.ac.kntu.util.Calendar;

public class Order {
    private int id;
    private int customerId;
    private String addressTitle;
    private String addressState;
    private String addressCity;
    private String addressDescription;
    private double totalPrice;
    private double shippingCost;
    private Instant createAt;

    private List<Product> products;

    public Order(int id, int customerId, double totalPrice, double shippingCost, Instant createAt, String addressTitle,
            String addressState, String addressCity, String addressDescription) {
        this.id = id;
        this.customerId = customerId;
        this.totalPrice = totalPrice;
        this.shippingCost = shippingCost;
        this.createAt = createAt;
        this.addressTitle = addressTitle;
        this.addressState = addressState;
        this.addressCity = addressCity;
        this.addressDescription = addressDescription;
    }

    public String display() {
        return "Order placed on date " + Calendar.formatReadable(createAt) +
                " for address " + addressTitle +
                " for $" + totalPrice;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }

    public int getCustomerId() {
        return customerId;
    }

    public int getId() {
        return id;
    }

    public String getAddressTitle() {
        return addressTitle;
    }

    public String getAddressState() {
        return addressState;
    }

    public String getAddressCity() {
        return addressCity;
    }

    public String getAddressDescription() {
        return addressDescription;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public double getShippingCost() {
        return shippingCost;
    }

    public Instant getCreateAt() {
        return createAt;
    }

    public String getCreateAtString() {
        return Calendar.formatReadable(createAt);
    }

    public List<Product> getProducts() {
        return products;
    }
}
