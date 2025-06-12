package ir.ac.kntu;

import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Manager;
import ir.ac.kntu.models.Supporter;
import ir.ac.kntu.util.Printer;
import ir.ac.kntu.util.UserValidator;

public class ManagerAddUsersPage extends ActionPage {
    private Manager manager;
    private String type;
    private String supporterName;
    private String username;
    private String password;

    private final int SUPPORTER_STEP_COUNT = 4;
    private final int MANAGER_STEP_COUNT = 3;

    public ManagerAddUsersPage(Manager manager) {
        this.manager = manager;
    }

    @Override
    public String getPageTitle() {
        return "Add users";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Which role do you want to create (manager, supporter): ");
            default -> {
                if ("manager".equals(type)) {
                    printManagerPrompt();
                } else if ("supporter".equals(type)) {
                    printSupporterPrompt();
                }
            }
        }
    }

    private void printSupporterPrompt() {
        switch (getStep()) {
            case 1 -> Printer.typeText("Please enter supporter name: ");
            case 2 -> Printer.typeText("Please enter username: ");
            case 3 -> Printer.typeText("Please enter password: ");
            default -> {
            }
        }
    }

    private void printManagerPrompt() {
        switch (getStep()) {
            case 1 -> Printer.typeText("Please enter username: ");
            case 2 -> Printer.typeText("Please enter password: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> {
                if (!input.matches("(?i)^(supporter|manager)$")) {
                    Printer.printError("invalid role");
                    return;
                }

                type = input.toLowerCase();
                nextStep();
            }
            default -> {
                if ("manager".equals(type)) {
                    handleManagerInput(input);
                } else if ("supporter".equals(type)) {
                    handleSupporterInput(input);
                }
            }
        }
    }

    public void handleManagerInput(String input) {
        switch (getStep()) {
            case 1 -> {
                if (!UserValidator.isValidUsername(input)) {
                    Printer.printError("invalid username format");
                    return;
                }

                username = input;
                nextStep();
            }
            case 2 -> {
                if (!UserValidator.isValidPassword(input)) {
                    Printer.printError("invalid password format");
                    return;
                }

                password = input;
                nextStep();
            }
            default -> {}
        }
    }

    public void handleSupporterInput(String input) {
        switch (getStep()) {
            case 1 -> {
                if (!UserValidator.isValidName(input)) {
                    Printer.printError("invalid name format");
                    return;
                }

                supporterName = input;
                nextStep();
            }
            case 2 -> {
                if (!UserValidator.isValidUsername(input)) {
                    Printer.printError("invalid username format");
                    return;
                }

                username = input;
                nextStep();
            }
            case 3 -> {
                if (!UserValidator.isValidPassword(input)) {
                    Printer.printError("invalid password format");
                    return;
                }

                password = input;
                nextStep();
            }
            default -> {}
        }
    }

    @Override
    public boolean isComplete() {
        if (type == null) {
            return false;
        }
        
        return switch (type) {
            case "manager" -> getStep() >= MANAGER_STEP_COUNT;
            case "supporter" -> getStep() >= SUPPORTER_STEP_COUNT;
            default -> false;
        };
    }

    @Override
    public boolean onComplete() {
        boolean result = switch (type) {
            case "manager" -> new Manager(-1, password, username, manager.getId()).addToDatabase();
            case "supporter" -> new Supporter(-1, supporterName, username, password).addToDatabase();
            default -> false;
        };

        if (result) {
            Printer.printColored(type + " successfully added.", TextColor.GREEN);
        } else {
            Printer.printError("Something went wrong");
        }

        return result;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }
}
