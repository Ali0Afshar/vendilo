package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

public class ShowSearchResultPage extends MenuPage {
    private int index = 0;
    private final int MAX_PRODUCT_COUNT_DISPLAY = 5;

    private List<Product> products;

    public ShowSearchResultPage(List<Product> products) {
        this.products = products;
    }

    @Override
    public void printMenu() {
        String title = "Search";
        String message = "Choice Option";
        List<String> options;

        if (products == null) {
            options = new ArrayList<>();
            options.add("Back");
            options.add("Exit");

            String description = "Your search did not match any products.";

            Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);

        } else {
            options = getOptions();

            Printer.printMenu(title, options.toArray(new String[0]), message);
        }
    }

    @Override
    public void handleOption() {
        int option = getIntOption(findOptionCount());

        int productCountToDisplay = Math.min(MAX_PRODUCT_COUNT_DISPLAY, products.size() - index);

        if (option >= 1 && option <= productCountToDisplay) {
            Product selectedProduct = products.get(index + option - 1);
            new ProductDetailPage(selectedProduct).handle();
        } else if (option == productCountToDisplay + 1) {
            stopRunning();
        } else if (option == productCountToDisplay + 2) {
            System.exit(0);
        }
    }

    private int findOptionCount() {
        if (index == 0) {
            if (products.size() >= MAX_PRODUCT_COUNT_DISPLAY) {
                return MAX_PRODUCT_COUNT_DISPLAY + 3;
            } else {
                return products.size() + 2;
            }
        } else if (products.size() - index <= MAX_PRODUCT_COUNT_DISPLAY) {
            return products.size() - index + 3;
        } else {
            return MAX_PRODUCT_COUNT_DISPLAY + 4;
        }
    }

    private List<String> getOptions() {
        List<String> options = new ArrayList<>();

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

        return options;
    }
    
}
