package ir.ac.kntu;

import ir.ac.kntu.database.CustomerDAO;
import ir.ac.kntu.database.SellerDAO;
import ir.ac.kntu.enums.SellerStatus;
import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Seller;
import ir.ac.kntu.util.Printer;
import ir.ac.kntu.util.UserValidator;

public class SellerSignUpPage extends ActionPage {
    private Seller seller;
    private String firstName;
    private String lastName;
    private String storeTitle;
    private String nationalCode;
    private String phoneNumber;
    private String state;
    private String password;

    private final int STEP_COUNT = 7;

    @Override
    public String getPageTitle() {
        return "Sign up page";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter your first name: ");
            case 1 -> Printer.typeText("Enter your last name: ");
            case 2 -> Printer.typeText("Enter your store title: ");
            case 3 -> Printer.typeText("Enter your national code: ");
            case 4 -> Printer.typeText("Enter your phone number: ");
            case 5 -> Printer.typeText("Enter your store state: ");
            case 6 -> Printer.typeText("Enter your password: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> handleFirstName(input);
            case 1 -> handleLastName(input);
            case 2 -> handleStoreTitle(input);
            case 3 -> handleNationalCode(input);
            case 4 -> handlePhoneNumber(input);
            case 5 -> handleStoreState(input);
            case 6 -> handlePassword(input);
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

    private void handleStoreTitle(String input) {
        if (!UserValidator.isValidStoreTitle(input)) {
            Printer.printError("Invalid store title format.");
            return;
        }

        storeTitle = input;

        if (SellerDAO.isExistStoreTitle(storeTitle)) {
            Printer.printError("This store title is exist.");
            return;
        }

        nextStep();
    }

    private void handleNationalCode(String input) {
        if (!UserValidator.isValidNationalCode(input)) {
            Printer.printError("Invalid national code format.");
            return;
        }

        nationalCode = input;

        if (SellerDAO.isExistNationalCode(nationalCode)) {
            Printer.printError("This national code is exist.");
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

    private void handleStoreState(String input) {
        if (input == null) {
            Printer.printError("Invalid state format.");
            return;
        }

        state = input;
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
        new SellerMainMenuPage(seller).handle();
    }

    @Override
    public boolean onComplete() {
        seller = new Seller(-1, password, firstName, lastName, storeTitle,
                nationalCode, phoneNumber, state, SellerStatus.REGISTERED, false);
        seller.setId(SellerDAO.addSeller(seller));
        Printer.printColored("Your store id is: " + seller.getStoreId(), TextColor.GREEN);

        return true;
    }

}
