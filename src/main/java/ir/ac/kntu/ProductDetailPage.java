package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.database.CustomerDAO;

public class ProductDetailPage extends MenuPage{
    private int customerId;
    private Product product;
    private int count = 1;

    List<String> options = new ArrayList<>();

    public ProductDetailPage(int customerId, Product product) {
        this.customerId = customerId;
        this.product = product;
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

        Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
    }
    
    private void fillOptions() {
        options.clear();

        if (product.getCount() >= 1) {
            options.add("Add " + count + " to cart");

            if (count < product.getCount()) {
                options.add("Add one more");
            }
            if (count >= 2) {
                options.add("Remove one item");
            }
        }

        options.add("Back");
        options.add("Exit");
    }
}
