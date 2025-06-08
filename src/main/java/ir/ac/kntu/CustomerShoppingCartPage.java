package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.database.ProductDAO;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Product;
import ir.ac.kntu.util.Printer;

public class CustomerShoppingCartPage extends MenuPage {
    private Customer customer;
    private int index = 0;
    private double totalPrice;

    private List<Product> products;
    private List<String> options = new ArrayList<>();

    private final int MAX_PRODUCT_COUNT_DISPLAY = 5;

    public CustomerShoppingCartPage(Customer customer) {
        this.customer = customer;
        products = customer.getShoppingCart().getProducts();
        totalPrice = customer.getShoppingCart().getTotalPrice(customer.isSubscription());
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
            case "Choice address" -> new ChoiceAddressPage(customer).handle();
            case "Previous" -> index -= MAX_PRODUCT_COUNT_DISPLAY;
            case "Next" -> index += MAX_PRODUCT_COUNT_DISPLAY;
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {
                Product selectedProduct = products.get(index + optionIndex);
                new ProductDetailPageInShoppingCart(customer, selectedProduct).handle();
                products = ProductDAO.getShoppingCartProduct(customer.getId());
                totalPrice = customer.getShoppingCart().getTotalPrice(customer.isSubscription());
            }
        }

        fillOptions();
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

        options.add("Choice address");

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
