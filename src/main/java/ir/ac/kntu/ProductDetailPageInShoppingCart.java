package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Product;
import ir.ac.kntu.util.Printer;

public class ProductDetailPageInShoppingCart extends MenuPage {
    private Customer customer;
    private Product product;
    private int count;

    private List<String> options = new ArrayList<>();

    public ProductDetailPageInShoppingCart(Customer customer, Product product) {
        this.customer = customer;
        this.product = product;
        count = customer.getShoppingCart().getProductCount(product.getId());
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Product";
        String message = "Choice Option";
        String description = product.getProductDetail();

        if (product.getCount() < 1) {
            description += "\nOut of stock";
        }

        description += "\n" + count + " of these products are in your cart";

        Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Add one more" -> {
                count++;
                fillOptions();
                customer.getShoppingCart().updateProductCount(product.getId(), count);
            }
            case "Remove one item" -> {
                count--;
                fillOptions();
                customer.getShoppingCart().updateProductCount(product.getId(), count);
            }
            case "Remove all items" -> {
                count = 0;
                fillOptions();
                customer.getShoppingCart().updateProductCount(product.getId(), count);
            }
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {
            }
        }
    }

    private void fillOptions() {
        options.clear();

        if (product.getCount() > count) {
            options.add("Add one more");
        }

        if (count >= 1) {
            options.add("Remove one item");
            options.add("Remove all items");
        }

        options.add("Back");
        options.add("Exit");
    }

}
