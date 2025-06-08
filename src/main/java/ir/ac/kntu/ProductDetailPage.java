package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Product;
import ir.ac.kntu.util.Printer;

public class ProductDetailPage extends MenuPage {
    private Customer customer;
    private Product product;
    private int count = 1;

    private List<String> options = new ArrayList<>();

    public ProductDetailPage(Customer customer, Product product) {
        this.customer = customer;
        this.product = product;
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Product";
        String message = "Choice Option";
        String description;

        if (customer.isSubscription()) {
            description = product.getDetailForSubscribers();
        } else {
            description = product.getProductDetail();
        }

        if (product.getCount() < 1) {
            description += "\nOut of stock";
        }

        Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Add one more" -> {
                count++;
                fillOptions();
            }
            case "Remove one item" -> {
                count--;
                fillOptions();
            }
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> { /* handle add to cart option */
                customer.getShoppingCart().addProduct(product.getId(), count);
                Printer.printColored("Successfully add to shopping cart", TextColor.GREEN);
            }
        }
    }

    private void fillOptions() {
        options.clear();

        if (product.getCount() >= 1) {
            options.add("Add " + count + " to cart");

            if (count < product.getCount()) {
                options.add("Add one more");
            }
            if (count >= 2) {
                options.add("Remove one item");
            }
        }

        options.add("Back");
        options.add("Exit");
    }
}
