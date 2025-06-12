package ir.ac.kntu;

import ir.ac.kntu.database.CustomerDAO;
import ir.ac.kntu.database.SellerDAO;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Seller;
import ir.ac.kntu.util.Printer;
import ir.ac.kntu.util.UserValidator;

public class ManagerEditSellerPage extends ActionPage {
    private Seller seller;

    private final int STEP_COUNT = 7;
    
    public ManagerEditSellerPage(Seller seller) {
        this.seller = seller;
    }

    @Override
    public String getPageTitle() {
        return "Edit seller";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter first name: ");
            case 1 -> Printer.typeText("Enter last name: ");
            case 2 -> Printer.typeText("Enter store name: ");
            case 3 -> Printer.typeText("Enter national code: ");
            case 4 -> Printer.typeText("Enter phone number: ");
            case 5 -> Printer.typeText("Enter state: ");
            case 6 -> Printer.typeText("Enter Password: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> handleFirstName(input);
            case 1 -> handleLastName(input);
            case 2 -> handleStoreName(input);
            case 3 -> handleNationalCode(input);
            case 4 -> handlePhoneNumber(input);
            case 5 -> handleState(input);
            case 6 -> handlePassword(input);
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
            seller.setFirstName(input);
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
            seller.setLastName(input);
        }

        nextStep();
    }

    private void handleStoreName(String input) {
        if (input.isEmpty()) {
            // same value
        } else if (!UserValidator.isValidStoreTitle(input)) {
            Printer.printError("Invalid store name format");
            return;
        } else {
            seller.setStoreTitle(input);
        }

        nextStep();
    }

    private void handleNationalCode(String input) {
        if (input.isEmpty()) {
            // same value
        } else if (!UserValidator.isValidNationalCode(input)) {
            Printer.printError("Invalid national code format");
            return;
        } else if (SellerDAO.isExistNationalCode(input)) {
            Printer.printError("This national code already exist");
            return;
        } else {
            seller.setNationalCode(input);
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
            seller.setPhoneNumber(input);
        }

        nextStep();
    }

    private void handleState(String input) {
        if (input.isEmpty()) {
            // same value
        } else {
            seller.setStoreTitle(input);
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
            seller.setPassword(input);
        }

        nextStep();
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public boolean onComplete() {
        seller.update();
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }
}
