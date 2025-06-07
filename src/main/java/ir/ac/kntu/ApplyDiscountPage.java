package ir.ac.kntu;

import ir.ac.kntu.database.DiscountCodeDAO;
import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.DiscountCode;
import ir.ac.kntu.util.Printer;

public class ApplyDiscountPage extends ActionPage {
    private Customer customer;
    private double amount;

    private final int STEP_COUNT = 1;

    public ApplyDiscountPage(Customer customer, double amount) {
        this.customer = customer;
        this.amount = amount;
    }

    @Override
    public String getPageTitle() {
        return "Apply discount";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter discount code: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> {
                DiscountCode discountCode = DiscountCodeDAO.getDiscountCodeByCode(input);
                if (discountCode == null) {
                    Printer.printError("This discount code dos not exist");
                    return;
                }

                try {
                    amount = discountCode.applyDiscount(customer.getId(), amount);
                    nextStep();
                } catch (Exception e) {
                    Printer.printError(e.getMessage());
                }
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
        Printer.printColored("Discount code applied", TextColor.GREEN);
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }

    public double getAmount() {
        return amount;
    }
}
