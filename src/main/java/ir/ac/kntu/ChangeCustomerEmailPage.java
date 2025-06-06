package ir.ac.kntu;

import ir.ac.kntu.database.CustomerDAO;
import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.util.Printer;
import ir.ac.kntu.util.UserValidator;

public class ChangeCustomerEmailPage extends ActionPage {
    private Customer customer;
    private String email;

    private final int STEP_COUNT = 1;

    public ChangeCustomerEmailPage(Customer customer) {
        this.customer = customer;
    }

    @Override
    public String getPageTitle() {
        return "Change email";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter your new email: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> {
                if (!UserValidator.isValidEmail(input)) {
                    Printer.printError("Invalid email format");
                    return;
                }
                if (CustomerDAO.isExistEmail(input)) {
                    Printer.printError("This email already exist");
                    return;
                }

                email = input;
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
        customer.updateEmail(email);
        Printer.printColored("Email changed successfully", TextColor.GREEN);
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }

}
