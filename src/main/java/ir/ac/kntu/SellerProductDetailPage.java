package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Product;
import ir.ac.kntu.util.NotifySender;
import ir.ac.kntu.util.Printer;

public class SellerProductDetailPage extends MenuPage {
    private Product product;

    private List<String> options = new ArrayList<>();

    public SellerProductDetailPage(Product product) {
        this.product = product;
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Product";
        String message = "Choice Option";
        String description = product.getProductDetailForSeller();

        Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Add one more" -> {
                product.addCount(1);
                NotifySender.notifyRestockProduct(product);
            }
            case "Add 10 more" -> {
                product.addCount(10);
                NotifySender.notifyRestockProduct(product);
            }
            case "Remove one item" -> product.addCount(-1);
            case "Remove 10 item" -> product.addCount(-10);
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {
            }
        }

        fillOptions();
    }

    private void fillOptions() {
        options.clear();

        options.add("Add one more");
        options.add("Add 10 more");

        if (product.getCount() > 0) {
            options.add("Remove one item");
            if (product.getCount() >= 10) {
                options.add("Remove 10 item");
            }
        }

        options.add("Back");
        options.add("Exit");
    }

}
