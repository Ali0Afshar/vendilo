package ir.ac.kntu;

import java.util.List;

import ir.ac.kntu.database.ProductDAO;

public class CustomerSearchPage extends ActionPage {
    private int customerId;
    private String productType;
    private String productName;
    private double minPrice;
    private double maxPrice;

    private List<Product> products;

    private final int STEP_COUNT = 4;

    public CustomerSearchPage(int customerId) {
        this.customerId = customerId;
    }

    @Override
    public String getPageTitle() {
        return "Search";
    }

    @Override
    public String getMessage() {
        return "Please enter the filter for searching products. You can filter by product type, name, and price range.\n" +
                        "If you don't want to filter by a specific filter, just press Enter to skip it.\n" +
                        "Use 'esc' to return to the previous page.";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter product type (Book, Laptop, Mobile): ");
            case 1 -> Printer.typeText("Enter product name: ");
            case 2 -> Printer.typeText("Enter min price: ");
            case 3 -> Printer.typeText("Enter max price: ");
            default -> {}
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> handleProductType(input);
            case 1 -> handleProductName(input);
            case 2 -> handleStartingPrice(input);
            case 3 -> handleEndingPrice(input);
            default -> {}
        }
    }

    private void handleProductType(String input) {
        if (input.isEmpty()) {
            productType = null;
            nextStep();
            return;
        }

        for (AllProductType allProductTypeValue : AllProductType.values()) {
            if (input.equalsIgnoreCase(allProductTypeValue.name())) {
                productType = input;
                nextStep();
                return;
            }
        }

        Printer.printError("Invalid type.");
    }

    private void handleProductName(String input) {
        if (input.isEmpty()) {
            productName = null;
            nextStep();
            return;
        }

        productName = input;
        nextStep();
    }

    private void handleStartingPrice(String input) {
        if (input.isEmpty()) {
            minPrice = 0;
            nextStep();
            return;
        }

        try {
            minPrice = Double.parseDouble(input);

            if (minPrice < 0) {
                Printer.printError("The price can't be less than zero.");
                return;
            }

            nextStep();
        } catch (NumberFormatException e) {
            Printer.printError("The price must be number.");
        }
    }

    private void handleEndingPrice(String input) {
        if (input.isEmpty()) {
            maxPrice = -1;
            nextStep();
            return;
        }

        try {
            maxPrice = Double.parseDouble(input);

            if (maxPrice < minPrice) {
                Printer.printError("The max price can't be less than min price.");
                return;
            }

            nextStep();
        } catch (NumberFormatException e) {
            Printer.printError("The price must be number.");
        }
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public boolean onComplete() {
        ProductDAO dao = new ProductDAO();
        products = dao.searchProducts(productType, productName, minPrice, maxPrice);
        return true;
    }

    @Override
    public void nextPage() {
        new ShowSearchResultPage(customerId, products).handle();
    }
}

enum AllProductType {
    BOOK, LAPTOP, MOBILE
}
