package ir.ac.kntu;

import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.Product;
import ir.ac.kntu.models.ProductRating;
import ir.ac.kntu.util.Printer;

public class VoteProductPage extends ActionPage {
    private Customer customer;
    private Product product;
    private int rating;
    private String comment;

    private final int STEP_COUNT = 2;

    public VoteProductPage(Customer customer, Product product) {
        this.customer = customer;
        this.product = product;
    }

    @Override
    public String getPageTitle() {
        return "Vote product";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter your rating for the product (between 1 and 5): ");
            case 1 -> Printer.typeText("Enter your comment for the product: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> {
                try {
                    rating = Integer.parseInt(input);
                    if (rating < 1 || rating > 5) {
                        Printer.printError("Rating must be between 1 and 5");
                        return;
                    }

                    nextStep();
                } catch (Exception e) {
                    Printer.printError("Rating must be a number");
                }
            }
            case 1 -> {
                if (input.isBlank()) {
                    nextStep();
                    return;
                }

                comment = input;
                nextStep();
            }
            default -> {
            }
        }
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public boolean onComplete() {
        ProductRating productRating = new ProductRating(product.getId(), customer.getId(), rating,
                comment, customer.getFirstName() + " " + customer.getLastName());
        
        if (product.rate(productRating)) {
            Printer.printColored("Your rating was submitted successfully", TextColor.GREEN);
            return true;
        }

        return false;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }
}
