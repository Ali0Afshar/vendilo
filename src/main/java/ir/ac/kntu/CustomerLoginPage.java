package ir.ac.kntu;

import ir.ac.kntu.database.CustomerDAO;

public class CustomerLoginPage extends ActionPage {
    private int customerId;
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
            default -> {}
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> handleUsername(input);
            case 1 -> handlePassword(input);
            default -> {}
        }
    }

    private void handleUsername(String input) {
        CustomerDAO dao = new CustomerDAO();

        if (!dao.isExistEmail(input) && !dao.isExistPhoneNumber(input)) {
            Printer.printError("This email/phone number does not exist.");
            return;
        }

        username = input;
        nextStep();
    }

    private void handlePassword(String input) {
        CustomerDAO dao = new CustomerDAO();

        if (!dao.isValidCustomerLogin(username, input)) {
            Printer.printError("Invalid email/phone or password.");
            return;
        }

        customerId = dao.getCustomerIdByUsername(username);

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
        new CustomerMainMenuPage(customerId).handle();
    }
}
