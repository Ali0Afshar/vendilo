package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.enums.SupportTicketType;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Supporter;
import ir.ac.kntu.util.Printer;
import ir.ac.kntu.util.UserValidator;

public class ManagerEditSupporterPage extends ActionPage {
    private Supporter supporter;

    private final int STEP_COUNT = 4;
    private final SupportTicketType[] ALL_TICKET_TYPE = SupportTicketType.values();

    public ManagerEditSupporterPage(Supporter supporter) {
        this.supporter = supporter;
    }

    @Override
    public String getPageTitle() {
        return "Edit supporter";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter name: ");
            case 1 -> Printer.typeText("Enter username: ");
            case 2 -> Printer.typeText("Enter password: ");
            case 3 -> Printer.typeText("Enter allowed ticket types in this format (e.g., 1-3)\n" +
                                "(1.authentication 2.quality_report 3.order_discrepancy 4.order_not_received 5.setting): ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> handleName(input);
            case 1 -> handleUsername(input);
            case 2 -> handlePassword(input);
            case 3 -> handleAllowedTicket(input);
            default -> {
            }
        }
    }

    private void handleName(String input) {
        if (input.isEmpty()) {
            // same value
        } else if (!UserValidator.isValidName(input)) {
            Printer.printError("Invalid name format");
            return;
        } else {
            supporter.setName(input);
        }

        nextStep();
    }

    private void handleUsername(String input) {
        if (input.isEmpty()) {
            // same value
        } else if (!UserValidator.isValidUsername(input)) {
            Printer.printError("Invalid username format");
            return;
        } else {
            supporter.setUsername(input);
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
            supporter.setPassword(input);
        }

        nextStep();
    }

    private void handleAllowedTicket(String input) {
        if (input.isEmpty()) {
            // same value
        } else if (!input.matches("^(?:(1|2|3|4|5)(-(?!\\1)(1|2|3|4|5)){0,4})$")) {
            Printer.printError("Invalid format");
            return;
        }
        
        List<SupportTicketType> allowedTypes = new ArrayList<>();
        for (String indexStr : input.split("-")) {
            allowedTypes.add(ALL_TICKET_TYPE[Integer.parseInt(indexStr) - 1]);
        }

        supporter.setAllowedTicket(allowedTypes);

        nextStep();
    }
    
    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public boolean onComplete() {
        supporter.update();
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }
}
