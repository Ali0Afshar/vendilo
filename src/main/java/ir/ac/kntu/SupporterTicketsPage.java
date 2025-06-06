package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.SupportTicket;
import ir.ac.kntu.models.Supporter;
import ir.ac.kntu.util.Printer;

public class SupporterTicketsPage extends MenuPage {
    private Supporter supporter;
    private int index = 0;

    private List<SupportTicket> supportTickets;
    private List<String> options = new ArrayList<>();

    private final int MAX_TICKET_COUNT_DISPLAY = 5;

    public SupporterTicketsPage(Supporter supporter) {
        this.supporter = supporter;
        supportTickets = supporter.getTickets();
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Search";
        String message = "Choice Option";

        if (supportTickets.size() == 0) {
            String description = "There are no requests.";
            Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
        } else {
            Printer.printMenu(title, options.toArray(new String[0]), message);
        }
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Filter tickets" -> {
                FilterSupporterTicketsPage filterPage = new FilterSupporterTicketsPage(supporter);
                filterPage.handle();
                if (filterPage.getFilteredTickets() != null) {
                    supportTickets = filterPage.getFilteredTickets();
                }
            }
            case "Previous" -> index -= MAX_TICKET_COUNT_DISPLAY;
            case "Next" -> index += MAX_TICKET_COUNT_DISPLAY;
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {
                SupportTicket selectedTicket = supportTickets.get(index + optionIndex);
                new SupporterTicketDetailPage(supporter, selectedTicket).handle();
            }
        }

        fillOptions();
    }

    private void fillOptions() {
        options.clear();

        if (supportTickets.size() == 0) {
            options.add("Back");
            options.add("Exit");
            return;
        }

        for (int i = index; i < supportTickets.size() && i < index + MAX_TICKET_COUNT_DISPLAY; i++) {
            options.add(supportTickets.get(i).display());
        }

        options.add("Filter tickets");

        if (index > 0) {
            options.add("Previous");
        }
        if (index + MAX_TICKET_COUNT_DISPLAY < supportTickets.size()) {
            options.add("Next");
        }

        options.add("Back");
        options.add("Exit");
    }
}
