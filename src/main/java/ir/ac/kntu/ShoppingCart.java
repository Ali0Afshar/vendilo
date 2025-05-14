package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

public class ShoppingCart {
    private int customerId;
    private float totalPrice = 0;

    private List<Product> products = new ArrayList<>();

    public ShoppingCart(int customerId) {
        this.customerId = customerId;
    }
    
}
