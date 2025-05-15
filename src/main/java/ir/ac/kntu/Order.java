package ir.ac.kntu;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.util.Calendar;

public class Order {
    private int id;
    private int customerId;
    private Address address;
    private Instant createAt;

    private List<Product> products = new ArrayList<>();

    public Order(int customerId, Address address) {
        this.customerId = customerId;
        this.address = address;
        createAt = Calendar.now();
    }
}
