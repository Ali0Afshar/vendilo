package ir.ac.kntu;

import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.SupportTicket;
import ir.ac.kntu.util.Printer;

public class TicketDetailPage extends MenuPage {
    private SupportTicket ticket;

    public TicketDetailPage(SupportTicket ticket) {
        this.ticket = ticket;
    }

    @Override
    public void printMenu() {
        String title = "Ticket detail";
        String description = ticket.displayDetail();
        String[] options = { "Back", "Exit" };
        String message = "Choice option";

        Printer.printMenuWithDescription(title, description, options, message);

    }

    @Override
    public void handleOption() {
        switch (getOption(TicketDetailOption.class)) {
            case BACK -> stopRunning();
            case EXIT -> System.exit(0);
            default -> {
            }
        }

    }
}

enum TicketDetailOption {
    BACK, EXIT
}
