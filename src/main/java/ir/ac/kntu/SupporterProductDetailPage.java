package ir.ac.kntu;

import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Product;
import ir.ac.kntu.util.Printer;

public class SupporterProductDetailPage extends MenuPage {
    private Product product;

    public SupporterProductDetailPage(Product product) {
        this.product = product;
    }

    @Override
    public void printMenu() {
        String title = "Product";
        String description = product.getProductDetailForSeller();
        String[] options = { "Back", "Exit" };
        String message = "Choice option";

        Printer.printMenuWithDescription(title, description, options, message);
    }

    @Override
    public void handleOption() {
        switch (getOption(SupporterProductDetailOption.class)) {
            case BACK -> stopRunning();
            case EXIT -> System.exit(0);
            default -> {
            }
        }
    }
}

enum SupporterProductDetailOption {
    BACK, EXIT
}
