package ir.ac.kntu;

import ir.ac.kntu.database.CustomerDAO;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.HelperCustomer;
import ir.ac.kntu.util.Printer;
import ir.ac.kntu.util.UserValidator;

public class CustomerSignUpPage extends ActionPage {
    private Customer customer;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String password;

    private final int STEP_COUNT = 5;

    @Override
    public String getPageTitle() {
        return "Sign up page";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter your first name: ");
            case 1 -> Printer.typeText("Enter your last name: ");
            case 2 -> Printer.typeText("Enter your email: ");
            case 3 -> Printer.typeText("Enter your phone number: ");
            case 4 -> Printer.typeText("Enter your password: ");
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
        if (UserValidator.isValidName(input)) {
            firstName = input;
            nextStep();
        } else {
            Printer.printError("Invalid first name type.");
        }
    }

    private void handleLastName(String input) {
        if (UserValidator.isValidName(input)) {
            lastName = input;
            nextStep();
        } else {
            Printer.printError("Invalid last name type.");
        }
    }

    private void handleEmail(String input) {
        if (UserValidator.isValidEmail(input)) {
            email = input;
        } else {
            Printer.printError("Invalid email type.");
            return;
        }

        if (CustomerDAO.isExistEmail(email)) {
            Printer.printError("This email is exist. Use login.");
            return;
        }

        nextStep();
    }

    private void handlePhoneNumber(String input) {
        if (UserValidator.isValidPhoneNumber(input)) {
            phoneNumber = input;
        } else {
            Printer.printError("Invalid phone number type.");
            return;
        }

        if (CustomerDAO.isExistPhoneNumber(phoneNumber)) {
            Printer.printError("This phone number is exist. Use login.");
            return;
        }

        nextStep();
    }

    private void handlePassword(String input) {
        if (UserValidator.isValidPassword(input)) {
            password = input;
            nextStep();
        } else {
            Printer.printError("Invalid password type.");
        }
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public void nextPage() {
        new CustomerMainMenuPage(customer).handle();
    }

    @Override
    public boolean onComplete() {
        HelperCustomer helperCustomer = new HelperCustomer(firstName, lastName, email, phoneNumber, password);
        if (!CustomerDAO.addCustomer(helperCustomer)) {
            return false;
        }

        customer = CustomerDAO.getCustomerByUsername(email);
        return true;
    }

}
