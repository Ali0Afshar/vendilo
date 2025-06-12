package ir.ac.kntu;

import ir.ac.kntu.database.CustomerDAO;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.util.Printer;
import ir.ac.kntu.util.UserValidator;

public class ManagerEditCustomerPage extends ActionPage {
    private Customer customer;

    private final int STEP_COUNT = 5;
    
    public ManagerEditCustomerPage(Customer customer) {
        this.customer = customer;
    }

    @Override
    public String getPageTitle() {
        return "Edit customer";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter first name: ");
            case 1 -> Printer.typeText("Enter last name: ");
            case 2 -> Printer.typeText("Enter email: ");
            case 3 -> Printer.typeText("Enter phone number: ");
            case 4 -> Printer.typeText("Enter password: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> handleFirstName(input);
            case 1 -> handleLastName(input);
            case 2 -> handleEmail(input);
            case 3 -> handlePhoneNumber(input);
            case 4 -> handlePassword(input);
            default -> {
            }
        }
    }

    private void handleFirstName(String input) {
        if (input.isEmpty()) {
            // same value
        } else if (!UserValidator.isValidName(input)) {
            Printer.printError("Invalid name format");
            return;
        } else {
            customer.setFirstName(input);
        }

        nextStep();
    }

    private void handleLastName(String input) {
        if (input.isEmpty()) {
            // same value
        } else if (!UserValidator.isValidName(input)) {
            Printer.printError("Invalid name format");
            return;
        } else {
            customer.setLastName(input);
        }

        nextStep();
    }

    private void handleEmail(String input) {
        if (input.isEmpty()) {
            // same value
        } else if (!UserValidator.isValidEmail(input)) {
            Printer.printError("Invalid email format");
            return;
        } else if (CustomerDAO.isExistEmail(input)) {
            Printer.printError("This email already exist");
            return;
        } else {
            customer.setEmail(input);
        }

        nextStep();
    }

    private void handlePhoneNumber(String input) {
        if (input.isEmpty()) {
            // same value
        } else if (!UserValidator.isValidPhoneNumber(input)) {
            Printer.printError("Invalid phone number format");
            return;
        } else if (CustomerDAO.isExistPhoneNumber(input)) {
            Printer.printError("This phone number already exist");
            return;
        } else {
            customer.setPhoneNumber(input);
        }

        nextStep();
    }

    private void handlePassword(String input) {
        if (input.isEmpty()) {
            // same value
        } else if (!UserValidator.isValidPassword(input)) {
            Printer.printError("Invalid password format");
            return;
        } else {
            customer.setPassword(input);
        }

        nextStep();
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public boolean onComplete() {
        customer.update();
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }
}
