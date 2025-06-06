package ir.ac.kntu;

import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.util.Printer;
import ir.ac.kntu.util.UserValidator;

public class ChangeCustomerNamePage extends ActionPage {
    private Customer customer;
    private String name;

    private final int STEP_COUNT = 1;

    public ChangeCustomerNamePage(Customer customer) {
        this.customer = customer;
    }

    @Override
    public String getPageTitle() {
        return "Change name";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter your new name: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> {
                if (!UserValidator.isValidName(input)) {
                    Printer.printError("Invalid name format");
                    return;
                }

                name = input;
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
        customer.updateName(name);
        Printer.printColored("Name changed successfully", TextColor.GREEN);
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }

}
