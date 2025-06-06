package ir.ac.kntu;

import java.util.HashMap;
import java.util.Map;

import ir.ac.kntu.enums.DigitalProductType;
import ir.ac.kntu.enums.ProductType;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Book;
import ir.ac.kntu.models.Laptop;
import ir.ac.kntu.models.Mobile;
import ir.ac.kntu.models.Product;
import ir.ac.kntu.models.Seller;
import ir.ac.kntu.util.Printer;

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
                    default -> {
                    }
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
            default -> {
            }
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
                    default -> {
                    }
                }
            }
        }
    }

    private void printLaptopPrompt() {
        switch (getStep()) {
            case 7 -> Printer.typeText("Enter GPU model: ");
            case 8 -> Printer.typeText("Enter bluetooth (y/n): ");
            case 9 -> Printer.typeText("Enter webcam (y/n): ");
            default -> {
            }
        }
    }

    private void printMobilePrompt() {
        switch (getStep()) {
            case 7 -> Printer.typeText("Enter rear camera resolution: ");
            case 8 -> Printer.typeText("Enter front camera resolution: ");
            case 9 -> Printer.typeText("Enter network: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> {
                for (AllProductType allProductTypeValue : AllProductType.values()) {
                    if (input.equalsIgnoreCase(allProductTypeValue.name())) {
                        productType = input;
                        nextStep();
                        return;
                    }
                }
            }
            case 1 -> {
                if (input.isEmpty()) {
                    Printer.printError("Product name can't be empty");
                    return;
                }

                values.put("name", input);
                nextStep();
            }
            case 2 -> {
                try {
                    double price = Double.parseDouble(input);
                    if (price < 0) {
                        Printer.printError("Product price can't be negative");
                        return;
                    }
                    values.put("price", price);
                    nextStep();
                } catch (Exception e) {
                    Printer.printError("Product price should be a number");
                    return;
                }
            }
            case 3 -> {
                try {
                    int count = Integer.parseInt(input);
                    if (count < 0) {
                        Printer.printError("Product count can't be negative");
                        return;
                    }
                    values.put("count", count);
                    nextStep();
                } catch (Exception e) {
                    Printer.printError("Product count should be a number");
                    return;
                }
            }
            default -> {
                switch (productType) {
                    case "book" -> handleBookInput(input);
                    case "laptop", "mobile" -> handleDigitalProductInput(input);
                    default -> {
                    }
                }
            }
        }
    }

    private void handleDigitalProductInput(String input) {
        if (input.isEmpty()) {
            Printer.printError("Input can't be empty");
            return;
        }

        switch (getStep()) {
            case 4 -> {
                values.put("brand", input);
                nextStep();
            }
            case 5 -> {
                values.put("internalMemorySize", input);
                nextStep();
            }
            case 6 -> {
                values.put("ramSize", input);
                nextStep();
            }
            default -> {
                switch (productType) {
                    case "laptop" -> handleLaptopInput(input);
                    case "mobile" -> handleMobileInput(input);
                    default -> {
                    }
                }
            }
        }
    }

    private void handleMobileInput(String input) {
        if (input.isEmpty()) {
            Printer.printError("Input can't be empty");
            return;
        }

        switch (getStep()) {
            case 7 -> values.put("rearCameraResolution", input);
            case 8 -> values.put("frontCameraResolution", input);
            case 9 -> values.put("network", input);
            default -> {
            }
        }

        nextStep();
    }

    private void handleLaptopInput(String input) {
        if (input.isEmpty()) {
            Printer.printError("Input can't be empty");
            return;
        }

        switch (getStep()) {
            case 7 -> values.put("gpuModel", input);
            case 8 -> {
                if (input.equalsIgnoreCase("y")) {
                    values.put("hasBluetooth", true);
                } else if (input.equalsIgnoreCase("n")) {
                    values.put("hasBluetooth", false);
                } else {
                    Printer.printError("Input should ne y or n");
                    return;
                }
            }
            case 9 -> {
                if (input.equalsIgnoreCase("y")) {
                    values.put("hasWebcam", true);
                } else if (input.equalsIgnoreCase("n")) {
                    values.put("hasWebcam", false);
                } else {
                    Printer.printError("Input should ne y or n");
                    return;
                }
            }
            default -> {
            }
        }

        nextStep();
    }

    private void handleBookInput(String input) {
        if (input.isEmpty()) {
            Printer.printError("Input can't be empty");
            return;
        }

        switch (getStep()) {
            case 4 -> values.put("authorName", input);
            case 5 -> {
                try {
                    int pageCount = Integer.parseInt(input);
                    if (pageCount <= 0) {
                        Printer.printError("Page count can't be negative");
                        return;
                    }
                    values.put("pageCount", pageCount);
                } catch (Exception e) {
                    Printer.printError("Product price should be a number");
                    return;
                }
            }
            case 6 -> values.put("genre", input);
            case 7 -> values.put("ageCategory", input);
            case 8 -> {
                if (!input.matches("\\d{13}")) {
                    Printer.printError("Invalid isbn format");
                    return;
                }
                values.put("isbn", input);
            }
            default -> {
            }
        }

        nextStep();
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
    public boolean onComplete() {
        Product product;

        switch (productType) {
            case "book" -> {
                product = new Book(ProductType.BOOK, (String) values.get("name"), (double) values.get("price"),
                        (String) values.get("authorName"), (int) values.get("pageCount"), (String) values.get("genre"),
                        (String) values.get("ageCategory"), (String) values.get("isbn"),
                        (int) values.get("count"), seller.getId());
            }
            case "laptop" -> {
                product = new Laptop(ProductType.DIGITAL, (String) values.get("name"), (double) values.get("price"),
                        DigitalProductType.LAPTOP, (String) values.get("brand"),
                        (String) values.get("internalMemorySize"),
                        (String) values.get("ramSize"), (String) values.get("gpuModel"),
                        (boolean) values.get("hasBluetooth"),
                        (boolean) values.get("hasWebcam"), (int) values.get("count"), seller.getId());
            }
            case "mobile" -> {
                product = new Mobile(ProductType.DIGITAL, (String) values.get("name"), (double) values.get("price"),
                        DigitalProductType.MOBILE, (String) values.get("brand"),
                        (String) values.get("internalMemorySize"),
                        (String) values.get("ramSize"), (String) values.get("rearCameraResolution"),
                        (String) values.get("frontCameraResolution"),
                        (String) values.get("network"), (int) values.get("count"), seller.getId());
            }
            default -> {
                Printer.printError("Unknown type: " + productType);
                return false;
            }
        }

        if (seller.addProduct(product)) {
            return true;
        }

        return false;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }
}
