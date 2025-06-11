package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.enums.RequestStatus;
import ir.ac.kntu.enums.SupportTicketType;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.SupportTicket;
import ir.ac.kntu.models.Supporter;
import ir.ac.kntu.util.Printer;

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
            case "Answer to ticket" -> {
                if (ticket.getTitle().equals(SupportTicketType.AUTHENTICATION)) {
                    new AuthenticationRequestDetailsPage(ticket).handle();
                } else {
                    new AnswerToTicketPage(ticket, supporter.getId()).handle();
                }
            }
            case "Change ticket status" -> new ChangeTicketStatusPage(ticket).handle();
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {
            }
        }

        fillOptions();
    }

    private void fillOptions() {
        options.clear();

        if (ticket.getStatus().equals(RequestStatus.IN_PROGRESS) || ticket.getStatus().equals(RequestStatus.REGISTERED)) {
            options.add("Answer to ticket");
        }
        if (!ticket.getTitle().equals(SupportTicketType.AUTHENTICATION)) {
            options.add("Change ticket status");
        }

        options.add("Back");
        options.add("Exit");
    }
}
