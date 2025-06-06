package ir.ac.kntu;

import ir.ac.kntu.database.CustomerDAO;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.util.Printer;

public class CustomerLoginPage extends ActionPage {
    private Customer customer;
    private String username;
    private final int STEP_COUNT = 2;

    @Override
    public String getPageTitle() {
        return "Login page";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter your email or phone number: ");
            case 1 -> Printer.typeText("Enter your password: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> handleUsername(input);
            case 1 -> handlePassword(input);
            default -> {
            }
        }
    }

    private void handleUsername(String input) {
        if (!CustomerDAO.isExistEmail(input) && !CustomerDAO.isExistPhoneNumber(input)) {
            Printer.printError("This email/phone number does not exist.");
            return;
        }

        username = input;
        nextStep();
    }

    private void handlePassword(String input) {
        if (!CustomerDAO.isValidCustomerLogin(username, input)) {
            Printer.printError("Invalid email/phone or password.");
            return;
        }

        customer = CustomerDAO.getCustomerByUsername(username);

        nextStep();
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public boolean onComplete() {
        return true;
    }

    @Override
    public void nextPage() {
        new CustomerMainMenuPage(customer).handle();
    }
}
