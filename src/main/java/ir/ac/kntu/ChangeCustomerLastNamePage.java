package ir.ac.kntu;

import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.util.Printer;
import ir.ac.kntu.util.UserValidator;

public class ChangeCustomerLastNamePage extends ActionPage {
    private Customer customer;
    private String lastName;

    private final int STEP_COUNT = 1;

    public ChangeCustomerLastNamePage(Customer customer) {
        this.customer = customer;
    }

    @Override
    public String getPageTitle() {
        return "Change last name";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter your new last name: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> {
                if (!UserValidator.isValidName(input)) {
                    Printer.printError("Invalid last name format");
                    return;
                }

                lastName = input;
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
        customer.updateLastName(lastName);
        Printer.printColored("Last name changed successfully", TextColor.GREEN);
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }
}
