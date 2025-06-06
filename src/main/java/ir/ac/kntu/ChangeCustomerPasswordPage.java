package ir.ac.kntu;

import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.util.Printer;
import ir.ac.kntu.util.UserValidator;

public class ChangeCustomerPasswordPage extends ActionPage {
    private Customer customer;
    private String password;

    private final int STEP_COUNT = 1;

    public ChangeCustomerPasswordPage(Customer customer) {
        this.customer = customer;
    }

    @Override
    public String getPageTitle() {
        return "Change password";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter your new password: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> {
                if (!UserValidator.isValidPassword(input)) {
                    Printer.printError("Invalid password format");
                    return;
                }

                password = input;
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
        customer.updatePassword(password);
        Printer.printColored("Password changed successfully", TextColor.GREEN);
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }
}
