package ir.ac.kntu;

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
