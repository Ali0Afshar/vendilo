package ir.ac.kntu;

import ir.ac.kntu.database.CustomerDAO;
import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.util.Printer;
import ir.ac.kntu.util.UserValidator;

public class ChangeCustomerPhonePage extends ActionPage {
    private Customer customer;
    private String phoneNumber;

    private final int STEP_COUNT = 1;

    public ChangeCustomerPhonePage(Customer customer) {
        this.customer = customer;
    }

    @Override
    public String getPageTitle() {
        return "Change email";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter your new phone number: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> {
                if (!UserValidator.isValidPhoneNumber(input)) {
                    Printer.printError("Invalid phone number format");
                    return;
                }
                if (CustomerDAO.isExistPhoneNumber(input)) {
                    Printer.printError("This phone number already exist");
                    return;
                }

                phoneNumber = input;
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
        customer.updatePhoneNumber(phoneNumber);
        Printer.printColored("Phone number changed successfully", TextColor.GREEN);
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }
}
