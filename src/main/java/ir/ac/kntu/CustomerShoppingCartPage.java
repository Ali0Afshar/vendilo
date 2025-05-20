package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.database.ProductDAO;

public class CustomerShoppingCartPage extends MenuPage{
    private Customer customer;
    private int index = 0;
    private double totalPrice;

    private List<Product> products;
    private List<String> options = new ArrayList<>();

    private final int MAX_PRODUCT_COUNT_DISPLAY = 5;

    public CustomerShoppingCartPage(Customer customer) {
        ProductDAO dao = new ProductDAO();
        this.customer = customer;
        products = dao.getShoppingCartProduct(customer.getId());
        totalPrice = customer.getShoppingCart().getTotalPrice();
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Shopping cart";
        String message = "Choice Option";
        String description;

        if (products.size() == 0) {
            description = "Shopping cart is empty.";
        } else {
            description = "Total price: " + String.valueOf(totalPrice);
        }

        Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);

    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Buy" -> handleBuyOption();
            case "Previous" -> {
                index -= MAX_PRODUCT_COUNT_DISPLAY;
                fillOptions();
            }
            case "Next" -> {
                index += MAX_PRODUCT_COUNT_DISPLAY;
                fillOptions();
            }
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {
                Product selectedProduct = products.get(MAX_PRODUCT_COUNT_DISPLAY * index + optionIndex);
                new ProductDetailPageInShoppingCart(customer, selectedProduct).handle();
                ProductDAO dao = new ProductDAO();
                products = dao.getShoppingCartProduct(customer.getId());
                totalPrice = customer.getShoppingCart().getTotalPrice();
                fillOptions();
            }
        }
    }

    private void handleBuyOption() {
        boolean canBuy = true;

        for (Product product : products) {
            if (product.getCount() < customer.getShoppingCart().getProductCount(product.getId())) {
                Printer.printError("This quantity of product " + product.getName() + " is not available");
                canBuy = false;
            }
        }

        if (customer.getBalance() < totalPrice) {
            Printer.printError("Insufficient funds. You have $" + customer.getBalance() +  
            " in your account, but your cart is $" + totalPrice + ".");
            return;
        }

        if (canBuy) {
            new ChoiceAddressPage(customer);
        }
    }

    private void fillOptions() {
        options.clear();

        if (products.size() == 0) {
            options.add("Back");
            options.add("Exit");
            return;
        }

        for (int i = index; i < products.size() && i < index + MAX_PRODUCT_COUNT_DISPLAY; i++) {
            options.add(products.get(i).displayProductWithCountInShoppingCart(customer.getId()));
        }

        options.add("Buy");

        if (index > 0) {
            options.add("Previous");
        }
        if (index + MAX_PRODUCT_COUNT_DISPLAY < products.size()) {
            options.add("Next");
        }

        options.add("Back");
        options.add("Exit");
    }
}
