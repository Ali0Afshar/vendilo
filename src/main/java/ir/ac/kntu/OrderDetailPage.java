package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Order;
import ir.ac.kntu.models.Product;
import ir.ac.kntu.util.Printer;

public class OrderDetailPage extends MenuPage {
    private Customer customer;
    private Order order;
    private int index = 0;

    private List<Product> products;
    private List<String> options = new ArrayList<>();

    private final int MAX_PRODUCT_COUNT_DISPLAY = 5;

    public OrderDetailPage(Customer customer, Order order) {
        this.customer = customer;
        this.order = order;
        products = order.getProducts();
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Order detail";
        String description = order.display();
        String message = "Choice Option";

        if (index == 0) {
            Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
        } else {
            Printer.printMenu(title, options.toArray(new String[0]), message);
        }
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Previous" -> index -= MAX_PRODUCT_COUNT_DISPLAY;
            case "Next" -> index += MAX_PRODUCT_COUNT_DISPLAY;
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {
                Product selectedProduct = products.get(index + optionIndex);

                if (customer.hasCustomerRated(selectedProduct.getId())) {
                    Printer.printError("You have already rated this product.");
                    return;
                }

                new VoteProductPage(customer, selectedProduct).handle();
                order.getProducts();
            }
        }

        fillOptions();
    }

    private void fillOptions() {
        options.clear();

        for (int i = index; i < products.size() && i < index + MAX_PRODUCT_COUNT_DISPLAY; i++) {
            options.add(products.get(i).displayProduct());
        }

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
