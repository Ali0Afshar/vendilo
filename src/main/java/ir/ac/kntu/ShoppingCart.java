package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

public class ShoppingCart {
    private int customerId;
    private float totalPrice;

    private List<Product> products;

    public ShoppingCart(int customerId) {
        this.customerId = customerId;
        totalPrice = 0;
        products = new ArrayList<>();
    }
    
}
