package ir.ac.kntu;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ir.ac.kntu.database.ProductDAO;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.Product;
import ir.ac.kntu.util.Printer;

public class CustomerSearchPage extends ActionPage {
    private Customer customer;
    private Map<String, Object> params = new HashMap<>();

    private List<Product> products;

    private final int STEP_COUNT = 6;

    public CustomerSearchPage(Customer customer) {
        this.customer = customer;
    }

    @Override
    public String getPageTitle() {
        return "Search";
    }

    @Override
    public String getMessage() {
        return "Please enter the filter for searching products. You can filter by product type, name, and price range.\n"
                +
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
            case 4 -> Printer.typeText("Enter min average rating: ");
            case 5 -> Printer.typeText("Enter max average rating: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> handleProductType(input);
            case 1 -> handleProductName(input);
            case 2 -> handleStartingPrice(input);
            case 3 -> handleEndingPrice(input);
            case 4 -> handleMinRating(input);
            case 5 -> handleMaxRating(input);
            default -> {
            }
        }
    }

    private void handleProductType(String input) {
        if (input.isEmpty()) {
            params.put("type", null);
            nextStep();
            return;
        }

        for (AllProductType allProductTypeValue : AllProductType.values()) {
            if (input.equalsIgnoreCase(allProductTypeValue.name())) {
                params.put("type", input);
                nextStep();
                return;
            }
        }

        Printer.printError("Invalid type.");
    }

    private void handleProductName(String input) {
        if (input.isEmpty()) {
            params.put("name", null);
            nextStep();
            return;
        }

        params.put("name", input);
        nextStep();
    }

    private void handleStartingPrice(String input) {
        if (input.isEmpty()) {
            params.put("minPrice", 0.0);
            nextStep();
            return;
        }

        try {
            double minPrice = Double.parseDouble(input);

            if (minPrice < 0) {
                Printer.printError("The price can't be less than zero.");
                return;
            }

            params.put("minPrice", minPrice);
            nextStep();
        } catch (NumberFormatException e) {
            Printer.printError("The price must be number.");
        }
    }

    private void handleEndingPrice(String input) {
        if (input.isEmpty()) {
            params.put("maxPrice", -1.0);
            nextStep();
            return;
        }

        try {
            double maxPrice = Double.parseDouble(input);

            if (maxPrice < (double) params.get("minPrice")) {
                Printer.printError("The max price can't be less than min price.");
                return;
            }

            params.put("maxPrice", maxPrice);
            nextStep();
        } catch (NumberFormatException e) {
            Printer.printError("The price must be number.");
        }
    }

    private void handleMinRating(String input) {
        if (input.isEmpty()) {
            params.put("minAverageRating", 0.0);
            nextStep();
            return;
        }

        try {
            double minAverageRating = Double.parseDouble(input);

            if (minAverageRating < 0) {
                Printer.printError("The average rating can't be less than zero.");
                return;
            }
            if (minAverageRating > 5) {
                Printer.printError("The average rating can't be more than 5.");
                return;
            }

            params.put("minAverageRating", minAverageRating);
            nextStep();
        } catch (NumberFormatException e) {
            Printer.printError("The average rating must be number.");
        }
    }

    private void handleMaxRating(String input) {
        if (input.isEmpty()) {
            params.put("maxAverageRating", -1.0);
            nextStep();
            return;
        }

        try {
            double maxAverageRating = Double.parseDouble(input);

            if (maxAverageRating < (double) params.get("minAverageRating")) {
                Printer.printError("The max average rating can't be less than min average rating.");
                return;
            }
            if (maxAverageRating > 5) {
                Printer.printError("The average rating can't be more than 5.");
                return;
            }

            params.put("maxAverageRating", maxAverageRating);
            nextStep();
        } catch (NumberFormatException e) {
            Printer.printError("The average rating must be number.");
        }
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public boolean onComplete() {
        products = ProductDAO.searchProducts(params);
        return true;
    }

    @Override
    public void nextPage() {
        new ShowSearchResultPage(customer, products).handle();
    }
}

enum AllProductType {
    BOOK, LAPTOP, MOBILE
}
