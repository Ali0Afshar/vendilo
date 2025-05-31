package ir.ac.kntu;

import java.util.HashMap;
import java.util.Map;

public class AddNewProductPage extends ActionPage {
    private Seller seller;
    private String productType;
    
    private Map<String, Object> values = new HashMap<>();

    private final int BOOK_STEP_COUNT = 9;
    private final int LAPTOP_STEP_COUNT = 10;
    private final int MOBILE_STEP_COUNT = 10;

    public AddNewProductPage(Seller seller) {
        this.seller = seller;
    }

    @Override
    public String getPageTitle() {
        return "Add new product";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter product type (Book, Laptop, Mobile): ");
            case 1 -> Printer.typeText("Enter product name: ");
            case 2 -> Printer.typeText("Enter product price: ");
            case 3 -> Printer.typeText("Enter product count: ");
            default -> {
                switch (productType) {
                    case "book" -> printBookPrompt();
                    case "laptop", "mobile" -> printDigitalProductPrompt();
                    default -> {}
                }
            }
        }
    }

    private void printBookPrompt() {
        switch (getStep()) {
            case 4 -> Printer.typeText("Enter author name: ");
            case 5 -> Printer.typeText("Enter Page count: ");
            case 6 -> Printer.typeText("Enter genre: ");
            case 7 -> Printer.typeText("Enter age category: ");
            case 8 -> Printer.typeText("Enter isbn: ");
            default -> {}
        }
    }

    private void printDigitalProductPrompt() {
        switch (getStep()) {
            case 4 -> Printer.typeText("Enter brand: ");
            case 5 -> Printer.typeText("Enter internal memory size: ");
            case 6 -> Printer.typeText("Enter RAM size: ");
            default -> {
                switch (productType) {
                    case "laptop" -> printLaptopPrompt();
                    case "mobile" -> printMobilePrompt();
                    default -> {}
                }
            }
        }
    }

    private void printLaptopPrompt() {
        switch (getStep()) {
            case 7 -> Printer.typeText("Enter GPU model: ");
            case 8 -> Printer.typeText("Enter bluetooth (y/n): ");
            case 9 -> Printer.typeText("Enter webcam (y/n): ");
            default -> {}
        }
    }
    
    private void printMobilePrompt() {
        switch (getStep()) {
            case 7 -> Printer.typeText("Enter rear camera resolution: ");
            case 8 -> Printer.typeText("Enter front camera resolution: ");
            case 9 -> Printer.typeText("Enter network: ");
            default -> {}
        }
    }

    @Override
    public boolean isComplete() {
        if (productType == null) {
            return false;
        }

        return switch (productType) {
            case "book" -> getStep() >= BOOK_STEP_COUNT;
            case "laptop" -> getStep() >= LAPTOP_STEP_COUNT;
            case "mobile" -> getStep() >= MOBILE_STEP_COUNT;
            default -> {
                Printer.printError("Unknown type: " + productType);
                yield false;
            }
        };
    }

    @Override
    public void nextPage() {
        stopRunning();
    }   
}
