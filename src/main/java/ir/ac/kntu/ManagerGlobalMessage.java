package ir.ac.kntu;

import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Manager;
import ir.ac.kntu.models.ManagerMessage;
import ir.ac.kntu.util.NotifySender;
import ir.ac.kntu.util.Printer;

public class ManagerGlobalMessage extends ActionPage {
    private Manager manager;
    private String title;
    private String message;
    
    public ManagerGlobalMessage(Manager manager) {
        this.manager = manager;
    }

    private final int STEP_COUNT = 2;

    @Override
    public String getPageTitle() {
        return "Global message";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter message title: ");
            case 1 -> Printer.typeText("Enter message: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> {
                if (input.isBlank()) {
                    Printer.printError("Title can't be empty");
                    return;
                }

                title = input;
                nextStep();
            }
            case 1 -> {
                if (input.isBlank()) {
                    Printer.printError("Message can't be empty");
                    return;
                }

                message = input;
                nextStep();
            }
            default -> {
            }
        }
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public boolean onComplete() {
        ManagerMessage managerMessage = new ManagerMessage(manager.getId(), title, message);
        int managerMessageId = manager.addManagerMessage(managerMessage);
        managerMessage.setId(managerMessageId);

        NotifySender.notifyGlobalMessage(managerMessage);
        Printer.printColored("Message sent successfully", TextColor.GREEN);
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }        
}
