package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.Comment;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Product;
import ir.ac.kntu.util.Printer;

public class ProductDetailPage extends MenuPage {
    private Customer customer;
    private Product product;
    private int count = 1;
    private int commentIndex = 0;

    private List<String> options = new ArrayList<>();
    private List<Comment> comments;

    private final int MAX_COMMENT_COUNT_DISPLAY = 5;

    public ProductDetailPage(Customer customer, Product product) {
        this.customer = customer;
        this.product = product;
        comments = product.getProductComments();
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Product";
        String message = "Choice Option";
        String description;

        if (customer.isSubscription()) {
            description = product.getDetailForSubscribers();
        } else {
            description = product.getProductDetail();
        }

        if (product.getCount() < 1) {
            description += "\nOut of stock";
        }

        if (customer.hasRestockRequest(product.getId())) {
            description += TextColor.YELLOW.getCode() +
                    "\nYou have already submitted a notification request for this product" + TextColor.RESET.getCode();
        }

        if (comments.isEmpty()) {
            description += "\nThere are no comments for this product yet";
        }
        else {
            description += getCommentString();
        }

        Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Notify me when restock" -> {
                customer.addRestockNotification(product.getId());
                Printer.printColored("You will be notified when the product is back in stock", TextColor.GREEN);
            }
            case "Add one more" -> count++;
            case "Remove one item" -> count--;
            case "Previous comments" -> commentIndex -= MAX_COMMENT_COUNT_DISPLAY;
            case "Next comments" -> commentIndex += MAX_COMMENT_COUNT_DISPLAY;
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> { /* handle add to cart option */
                customer.getShoppingCart().addProduct(product.getId(), count);
                Printer.printColored("Successfully add to shopping cart", TextColor.GREEN);
            }
        }

        fillOptions();
    }

    private String getCommentString() {
        String commentString = "\n\nComments\n";

        for (int i = commentIndex; i < comments.size() && i < commentIndex + MAX_COMMENT_COUNT_DISPLAY; i++) {
            commentString += comments.get(i).display();
            commentString += "\n-------------------------------------------\n";
        }

        return commentString;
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
        } else if (!customer.hasRestockRequest(product.getId())) {
            options.add("Notify me when restock");
        }

        if (commentIndex > 0) {
            options.add("Previous comments");
        }
        if (commentIndex + MAX_COMMENT_COUNT_DISPLAY < comments.size()) {
            options.add("Next comments");
        }

        options.add("Back");
        options.add("Exit");
    }
}
