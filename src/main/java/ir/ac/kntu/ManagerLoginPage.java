package ir.ac.kntu;

import ir.ac.kntu.database.ManagerDAO;
import ir.ac.kntu.database.SupporterDAO;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Manager;
import ir.ac.kntu.util.Printer;

public class ManagerLoginPage extends ActionPage {
    private Manager manager;
    private String username;
    private final int STEP_COUNT = 2;

    @Override
    public String getPageTitle() {
        return "Login page";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter your username: ");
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
        if (!SupporterDAO.isExistUsername(input)) {
            Printer.printError("This username does not exist.");
            return;
        }

        username = input;
        nextStep();
    }

    private void handlePassword(String input) {
        Manager manager = ManagerDAO.isValidLogin(username, input);
        if (manager == null) {
            Printer.printError("Invalid username or password.");
            return;
        }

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
        new ManagerMainMenuPage(manager).handle();
    }
}
