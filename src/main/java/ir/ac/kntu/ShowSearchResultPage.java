package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.enums.SortOrder;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Product;
import ir.ac.kntu.util.Printer;
import ir.ac.kntu.util.ProductUtils;

public class ShowSearchResultPage extends MenuPage {
    private Customer customer;
    private int index = 0;
    private SortOrder sortOrder = SortOrder.UNKNOWN;
    private final int MAX_PRODUCT_COUNT_DISPLAY = 5;

    private List<Product> products;
    private List<String> options = new ArrayList<>();

    public ShowSearchResultPage(Customer customer, List<Product> products) {
        this.customer = customer;
        this.products = products;
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Search";
        String message = "Choice Option";

        if (products.size() == 0) {
            String description = "Your search did not match any products.";
            Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
        } else {
            Printer.printMenu(title, options.toArray(new String[0]), message);
        }
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Sort by price" -> {
                sortOrder = ProductUtils.sortProduct(products, "price");
                index = 0;
            }
            case "Sort by rating" -> {
                sortOrder = ProductUtils.sortProduct(products, "averageRating");
                index = 0;
            }
            case "Ascending" -> handleSortOrder(sortOrder, SortOrder.ASCENDING);
            case "Descending" -> handleSortOrder(sortOrder, SortOrder.DESCENDING);
            case "Previous" -> index -= MAX_PRODUCT_COUNT_DISPLAY;
            case "Next" -> index += MAX_PRODUCT_COUNT_DISPLAY;
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {
                Product selectedProduct = products.get(index + optionIndex);
                new ProductDetailPage(customer, selectedProduct).handle();
            }
        }

        fillOptions();
    }

    private void handleSortOrder(SortOrder lastStatus, SortOrder newStatus) {
        if (lastStatus != newStatus) {
            products = products.reversed();
            sortOrder = newStatus;
            index = 0;
        }
    }

    private void fillOptions() {
        if (products.size() == 0) {
            options.add("Back");
            options.add("Exit");
            return;
        }

        options.clear();

        for (int i = index; i < products.size() && i < index + MAX_PRODUCT_COUNT_DISPLAY; i++) {
            if (customer.isSubscription()) {
                options.add(products.get(i).displayForSubscribers());
            } else {
                options.add(products.get(i).displayProduct());
            }
        }

        options.add("Sort by price");
        options.add("Sort by rating");
        options.add("Ascending");
        options.add("Descending");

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
