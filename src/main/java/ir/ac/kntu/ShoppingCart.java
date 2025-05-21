package ir.ac.kntu;

import java.util.List;

import ir.ac.kntu.database.CustomerDAO;
import ir.ac.kntu.database.ProductDAO;

public class ShoppingCart {
    private int customerId;
    private float totalPrice = 0;

    private List<Product> products;

    public ShoppingCart(int customerId) {
        this.customerId = customerId;
    }

    public boolean addProduct(int productId, int count) {
        CustomerDAO dao = new CustomerDAO();
        if (dao.addToShoppingCart(customerId, productId, count)) {
            return true;
        }

        return false;
    }

    public double getTotalPrice() {
        CustomerDAO dao = new CustomerDAO();
        return dao.getTotalPriceOfShoppingCart(customerId);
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
        ProductDAO dao = new ProductDAO();
        return dao.getShoppingCartProduct(customerId);
    }
}
