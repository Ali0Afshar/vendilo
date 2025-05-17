package ir.ac.kntu;

public class CustomerSearchPage extends ActionPage {
    private String productType;
    private String productName;
    private double startingPrice;
    private double endingPrice;

    private final int STEP_COUNT = 5;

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
            case 2 -> Printer.typeText("Enter starting price: ");
            case 3 -> Printer.typeText("Enter ending price: ");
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
            startingPrice = 0;
            nextStep();
            return;
        }

        try {
            startingPrice = Double.parseDouble(input);

            if (startingPrice < 0) {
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
            endingPrice = -1;
            nextStep();
            return;
        }

        try {
            endingPrice = Double.parseDouble(input);

            if (endingPrice < startingPrice) {
                Printer.printError("The ending price can't be less than starting price.");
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
    public void nextPage() {
        new ShowSearchResultPage().handle();
    }
}

enum AllProductType {
    BOOK, LAPTOP, MOBILE
}
