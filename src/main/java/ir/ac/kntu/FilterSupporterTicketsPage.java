package ir.ac.kntu;

import java.util.List;

import ir.ac.kntu.enums.RequestStatus;
import ir.ac.kntu.enums.SupportTicketType;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.SupportTicket;
import ir.ac.kntu.models.Supporter;
import ir.ac.kntu.util.Printer;

public class FilterSupporterTicketsPage extends ActionPage {
    private Supporter supporter;
    private String status;
    private String title;

    private List<SupportTicket> filteredTickets;

    private final int STEP_COUNT = 2;

    public FilterSupporterTicketsPage(Supporter supporter) {
        this.supporter = supporter;
    }

    @Override
    public String getPageTitle() {
        return "Filter tickets";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Please enter the ticket status (Registered, In progress, Closed): ");
            case 1 -> Printer.typeText("Please enter the ticket title " +
                    "(Quality report، Order discrepancy, Order not received, Setting): ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        input = input.toLowerCase();

        switch (getStep()) {
            case 0 -> {
                if (input.isEmpty()) {
                    status = null;
                    nextStep();
                    return;
                }

                for (RequestStatus requestStatus : RequestStatus.values()) {
                    if (input.equalsIgnoreCase(requestStatus.name())) {
                        status = input;
                        nextStep();
                        return;
                    }
                }
                Printer.printError("Invalid status.");
            }
            case 1 -> {
                if (input.isEmpty()) {
                    title = null;
                    nextStep();
                    return;
                }

                for (SupportTicketType orderIssue : SupportTicketType.values()) {
                    if (input.equalsIgnoreCase(orderIssue.name())) {
                        title = input;
                        ;
                        nextStep();
                        return;
                    }
                }
                Printer.printError("Invalid title.");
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
        filteredTickets = supporter.getFilteredTickets(status, title);
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }

    public List<SupportTicket> getFilteredTickets() {
        return filteredTickets;
    }
}
