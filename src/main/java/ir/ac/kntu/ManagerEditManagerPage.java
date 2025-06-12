package ir.ac.kntu;

import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Manager;
import ir.ac.kntu.util.Printer;
import ir.ac.kntu.util.UserValidator;

public class ManagerEditManagerPage extends ActionPage {
    private Manager manager;

    private final int STEP_COUNT = 2;

    public ManagerEditManagerPage(Manager manager) {
        this.manager = manager;
    }

    @Override
    public String getPageTitle() {
        return "Edit manager";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter username: ");
            case 1 -> Printer.typeText("Enter password: ");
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
        if (input.isEmpty()) {
            // same value
        } else if (!UserValidator.isValidUsername(input)) {
            Printer.printError("Invalid username format");
            return;
        } else {
            manager.setUsername(input);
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
            manager.setPassword(input);
        }

        nextStep();
    }
    
    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public boolean onComplete() {
        manager.update();
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }
}
