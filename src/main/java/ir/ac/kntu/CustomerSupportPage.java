package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.SupportTicket;
import ir.ac.kntu.util.Printer;

public class CustomerSupportPage extends MenuPage {
    private Customer customer;
    private int index = 0;

    private final int MAX_TICKET_COUNT_DISPLAY = 5;

    private List<SupportTicket> tickets;
    private List<String> options = new ArrayList<>();

    public CustomerSupportPage(Customer customer) {
        this.customer = customer;
        tickets = customer.getTickets();
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Tickets";
        String message = "Choice Option";

        Printer.printMenu(title, options.toArray(new String[0]), message);
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "New ticket" -> {
                new NewTicketPage(customer).handle();
                tickets = customer.getTickets();
            }
            case "Previous" -> index -= MAX_TICKET_COUNT_DISPLAY;
            case "Next" -> index += MAX_TICKET_COUNT_DISPLAY;
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {
                SupportTicket selectedTicket = tickets.get(index + optionIndex);
                new TicketDetailPage(selectedTicket).handle();
            }
        }

        fillOptions();
    }

    private void fillOptions() {
        options.clear();

        if (tickets.size() == 0) {
            options.add("New ticket");
            options.add("Back");
            options.add("Exit");
            return;
        }

        for (int i = index; i < tickets.size() && i < index + MAX_TICKET_COUNT_DISPLAY; i++) {
            options.add(tickets.get(i).display());
        }

        options.add("New ticket");

        if (index > 0) {
            options.add("Previous");
        }
        if (index + MAX_TICKET_COUNT_DISPLAY < tickets.size()) {
            options.add("Next");
        }

        options.add("Back");
        options.add("Exit");
    }
}
