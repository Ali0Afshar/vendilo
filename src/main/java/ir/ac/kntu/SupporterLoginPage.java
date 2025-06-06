package ir.ac.kntu;

import ir.ac.kntu.database.SupporterDAO;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Supporter;
import ir.ac.kntu.util.Printer;

public class SupporterLoginPage extends ActionPage {
    private Supporter supporter;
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
        supporter = SupporterDAO.isValidLogin(username, input);
        if (supporter == null) {
            Printer.printError("Invalid store id or password.");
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
        new SupporterMainMenuPage(supporter).handle();
    }
}
