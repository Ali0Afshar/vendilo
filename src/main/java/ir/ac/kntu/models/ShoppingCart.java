package ir.ac.kntu.models;

import java.util.List;

import ir.ac.kntu.database.ProductDAO;
import ir.ac.kntu.database.ShoppingCartDAO;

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
        int currentCount = ShoppingCartDAO.getProductCountInShoppingCart(customerId, productId);

        if (currentCount == 0) {
            ShoppingCartDAO.addToShoppingCart(customerId, productId, count);
        } else {
            ShoppingCartDAO.updateProductCountInShoppingCart(customerId, productId, currentCount + count);
        }
        invalidateCache();

    }

    public double getTotalPrice(boolean isSubscription) {
        if (totalPrice == -1) {
            totalPrice = ShoppingCartDAO.getTotalPriceOfShoppingCart(customerId);
            
            if (isSubscription) {
                totalPrice = totalPrice * (1 - (VendiloPlus.getPRODUCT_DISCOUNTS_PERCENTAGE() / 100));
            }
        }

        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public double getShippingCost(Address address, boolean isSubscription) {
        if (shippingCost == -1) {
            for (Product product : products) {
                String sellerState = product.getSellerState();
                if (!sellerState.equalsIgnoreCase(address.getState())) {
                    if (isSubscription) {
                        shippingCost = VendiloPlus.getNORMAL_SHIPPING_COST_FACTOR() * NORMAL_SHIPPING_COST;
                    } else {
                        shippingCost = NORMAL_SHIPPING_COST;
                    }

                    return shippingCost;
                }
            }

            if (isSubscription) {
                shippingCost = 0;
            } else {
                shippingCost = NORMAL_SHIPPING_COST / 3;
            }
        }

        return shippingCost;
    }

    public void setShippingPrice(double shippingPrice) {
        this.shippingCost = shippingPrice;
    }

    public int getProductCount(int productId) {
        return ShoppingCartDAO.getProductCountInShoppingCart(customerId, productId);
    }

    public void updateProductCount(int productId, int count) {
        ShoppingCartDAO.updateProductCountInShoppingCart(customerId, productId, count);
    }

    public List<Product> getProducts() {
        if (products == null) {
            products = ProductDAO.getShoppingCartProduct(customerId);
        }

        return products;
    }

    public void clear() {
        ShoppingCartDAO.clearShoppingCart(customerId);

        invalidateCache();
    }

    private void invalidateCache() {
        products = null;
        totalPrice = -1;
        shippingCost = -1;
    }
}
