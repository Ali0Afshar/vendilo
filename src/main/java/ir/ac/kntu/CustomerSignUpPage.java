package ir.ac.kntu;

import ir.ac.kntu.database.CustomerDAO;

public class CustomerSignUpPage extends ActionPage{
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
        }
    }

    @Override
    public void handleInput(String input) {
        CustomerDAO dao = new CustomerDAO();

        switch (getStep()) {
            case 0 -> {
                if (UserValidator.isValidName(input)) {
                    firstName = input;
                    nextStep();
                } else {
                    Printer.printError("Invalid first name type.");
                }
            }
            case 1 -> {
                if (UserValidator.isValidName(input)) {
                    lastName = input;
                    nextStep();
                } else {
                    Printer.printError("Invalid last name type.");
                }
            }
            case 2 -> {
                if (UserValidator.isValidEmail(input)) {
                    email = input;
                } else {
                    Printer.printError("Invalid email type.");
                    return;
                }

                if (dao.isExistEmail(email)) {
                    Printer.printError("This email is exist. Use login.");
                    return;
                }

                nextStep();
            }
            case 3 -> {
                if (UserValidator.isValidPhoneNumber(input)) {
                    phoneNumber = input;
                } else {
                    Printer.printError("Invalid phone number type.");
                    return;
                }

                if (dao.isExistPhoneNumber(phoneNumber)) {
                    Printer.printError("This phone number is exist. Use login.");
                    return;
                }

                nextStep();
            }
            case 4 -> {
                if (UserValidator.isValidPassword(input)) {
                    password = input;
                    nextStep();
                } else {
                    Printer.printError("Invalid password type.");
                }
            }
        }
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public void nextPage() {
        new CustomerMainMenuPage().handle();
        // new CustomerLoginOrSignUpPage().handle();
    }

    @Override
    public boolean onComplete() {
        return CustomerDAO.addCustomer(new Customer(firstName, lastName, email, phoneNumber, password));
    }

}
