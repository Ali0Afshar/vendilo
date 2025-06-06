package ir.ac.kntu;

import ir.ac.kntu.enums.RequestStatus;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.SupportTicket;
import ir.ac.kntu.util.Printer;

public class ChangeTicketStatusPage extends ActionPage {
    private SupportTicket ticket;
    private String status;

    public ChangeTicketStatusPage(SupportTicket ticket) {
        this.ticket = ticket;
    }

    private final int STEP_COUNT = 1;

    @Override
    public String getPageTitle() {
        return "Change status";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter new status (Registered, In progress, Closed): ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> {
                for (RequestStatus requestStatus : RequestStatus.values()) {
                    if (input.equalsIgnoreCase(requestStatus.name())) {
                        status = input;
                        nextStep();
                        return;
                    }
                }

                Printer.printError("Invalid status.");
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
        ticket.updateTicketStatus(status);
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }
}
