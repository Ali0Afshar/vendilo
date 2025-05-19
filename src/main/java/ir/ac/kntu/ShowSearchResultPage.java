package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

public class ShowSearchResultPage extends MenuPage {
    private Customer customer;
    private int index = 0;
    private boolean ascending = true;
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
                ProductUtils.sortProduct(products, "price");
                index = 0;
                fillOptions();
            }
            case "Sort by rating" -> {
                ProductUtils.sortProduct(products, "averageRating");
                index = 0;
                fillOptions();
            }
            case "Ascending" -> {
                index = 0;
                if (!ascending) {
                    products = products.reversed();
                    ascending = false;
                    fillOptions();
                }
            }
            case "Descending" -> {
                index = 0;
                if (ascending) {
                    products = products.reversed();
                    ascending = true;
                    fillOptions();
                }
            }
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
                new ProductDetailPage(customer, selectedProduct).handle();
            }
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
            options.add(products.get(i).displayProduct());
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
