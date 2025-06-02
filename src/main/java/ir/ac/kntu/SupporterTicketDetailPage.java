package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

public class SupporterTicketDetailPage extends MenuPage {
    private Supporter supporter;
    private SupportTicket ticket;

    private List<String> options = new ArrayList<>();

    public SupporterTicketDetailPage(Supporter supporter, SupportTicket ticket) {
        this.supporter = supporter;
        this.ticket = ticket;
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Ticket details";
        String description = ticket.displayDetail();
        String message = "Choice Option";

        Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;
        
        switch (options.get(optionIndex)) {
            case "Answer to ticket" -> new AnswerToTicketPage(ticket, supporter.getId()).handle();
            case "Change ticket status" -> new ChangeTicketStatusPage(ticket).handle();
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {}
        }
        
        fillOptions();
    }
    
    private void fillOptions() {
        options.clear();

        if (!ticket.getStatus().equals(RequestStatus.CLOSED)) {
            options.add("Answer to ticket");
        }

        options.add("Change ticket status");
        options.add("Back");
        options.add("Exit");
    }
}
