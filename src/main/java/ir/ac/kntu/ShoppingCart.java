package ir.ac.kntu;

import java.util.List;

import ir.ac.kntu.database.CustomerDAO;
import ir.ac.kntu.database.ProductDAO;

public class ShoppingCart {
    private int customerId;
    private double totalPrice = -1;
    private double shippingCost = -1;

    private List<Product> products;

    private final double NORMAL_SHIPPING_COST = 10;

    public ShoppingCart(int customerId) {
        this.customerId = customerId;
    }

    public void addProduct(int productId, int count) {
        CustomerDAO dao = new CustomerDAO();
        int currentCount = dao.getProductCountInShoppingCart(customerId, productId);

        if (currentCount == 0) {
            dao.addToShoppingCart(customerId, productId, count);
        } else {
            dao.updateProductCountInShoppingCart(customerId, productId, currentCount + count);
        }
        invalidateCache();
        
    }

    public double getTotalPrice() {
        if (totalPrice == -1) {
            CustomerDAO dao = new CustomerDAO();
            totalPrice = dao.getTotalPriceOfShoppingCart(customerId);
        }

        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public double getShippingCost(Address address) {
        if (shippingCost == -1) {
            for (Product product : products) {
                String sellerState = product.getSellerState();
                if (!sellerState.equalsIgnoreCase(address.getState())) {
                    shippingCost = NORMAL_SHIPPING_COST;
                    return shippingCost;
                }
            }
    
            shippingCost = NORMAL_SHIPPING_COST / 3;
        }

        return shippingCost;
    }

    public void setShippingPrice(double shippingPrice) {
        this.shippingCost = shippingPrice;
    }

    
    public int getProductCount(int productId) {
        CustomerDAO dao = new CustomerDAO();
        return dao.getProductCountInShoppingCart(customerId, productId);
    }

    public void updateProductCount(int productId, int count) {
        CustomerDAO dao = new CustomerDAO();
        dao.updateProductCountInShoppingCart(customerId, productId, count);
    }

    public List<Product> getProducts() {
        if (products == null) {
            ProductDAO dao = new ProductDAO();
            products = dao.getShoppingCartProduct(customerId);
        }

        return products;
    }

    public void clear() {
        CustomerDAO dao = new CustomerDAO();
        dao.clearShoppingCart(customerId);

        invalidateCache();
    }

    private void invalidateCache() {
        products = null;
        totalPrice = -1;
        shippingCost = -1;
    }
}
