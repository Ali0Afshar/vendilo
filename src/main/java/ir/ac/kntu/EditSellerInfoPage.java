package ir.ac.kntu;

import ir.ac.kntu.database.CustomerDAO;
import ir.ac.kntu.database.SellerDAO;
import ir.ac.kntu.enums.SellerStatus;
import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Seller;
import ir.ac.kntu.util.Printer;
import ir.ac.kntu.util.UserValidator;

public class EditSellerInfoPage extends ActionPage {
    private Seller seller;

    private final int STEP_COUNT = 7;

    public EditSellerInfoPage(Seller seller) {
        this.seller = seller;
    }

    @Override
    public String getPageTitle() {
        return "Edit info";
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
        if (input.isEmpty()) {
            nextStep();
            return;
        }

        if (UserValidator.isValidName(input)) {
            seller.setFirstName(input);
            nextStep();
        } else {
            Printer.printError("Invalid first name type.");
        }
    }

    private void handleLastName(String input) {
        if (input.isEmpty()) {
            nextStep();
            return;
        }

        if (UserValidator.isValidName(input)) {
            seller.setLastName(input);
            nextStep();
        } else {
            Printer.printError("Invalid last name type.");
        }
    }

    private void handleStoreTitle(String input) {
        if (input.isEmpty()) {
            nextStep();
            return;
        }

        if (!UserValidator.isValidStoreTitle(input)) {
            Printer.printError("Invalid store title format.");
            return;
        }

        if (SellerDAO.isExistStoreTitle(input)) {
            Printer.printError("This store title is exist.");
            return;
        }

        seller.setStoreTitle(input);
        nextStep();
    }

    private void handleNationalCode(String input) {
        if (input.isEmpty()) {
            nextStep();
            return;
        }

        if (!UserValidator.isValidNationalCode(input)) {
            Printer.printError("Invalid national code format.");
            return;
        }
        if (SellerDAO.isExistNationalCode(input)) {
            Printer.printError("This national code is exist.");
            return;
        }

        seller.setNationalCode(input);
        nextStep();
    }

    private void handlePhoneNumber(String input) {
        if (input.isEmpty()) {
            nextStep();
            return;
        }

        if (!UserValidator.isValidPhoneNumber(input)) {
            Printer.printError("Invalid phone number type.");
            return;
        }
        if (CustomerDAO.isExistPhoneNumber(input)) {
            Printer.printError("This phone number is exist. Use login.");
            return;
        }

        seller.setPhoneNumber(input);
        nextStep();
    }

    private void handleStoreState(String input) {
        if (input.isEmpty()) {
            nextStep();
            return;
        }

        seller.setState(input);
        nextStep();
    }

    private void handlePassword(String input) {
        if (input.isEmpty()) {
            nextStep();
            return;
        }

        if (!UserValidator.isValidPassword(input)) {
            Printer.printError("Invalid password type.");
        }

        seller.setPassword(input);
        nextStep();
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }

    @Override
    public boolean onComplete() {
        seller.setStatus(SellerStatus.REGISTERED);

        seller.updateSeller();
        Printer.printColored("New request successfully submitted.", TextColor.GREEN);
        return true;
    }

}
