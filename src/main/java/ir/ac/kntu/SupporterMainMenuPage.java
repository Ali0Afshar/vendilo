package ir.ac.kntu;

import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Supporter;
import ir.ac.kntu.util.Printer;

public class SupporterMainMenuPage extends MenuPage {
    private Supporter supporter;

    public SupporterMainMenuPage(Supporter supporter) {
        this.supporter = supporter;
    }

    @Override
    public void printMenu() {
        String title = "Main Menu";
        String[] options = { "Authentication", "Tickets", "Orders", "Back", "Exit" };
        String message = "Choice option";

        Printer.printMenu(title, options, message);
    }

    @Override
    public void handleOption() {
        switch (getOption(SupporterMainMenuOption.class)) {
            case AUTHENTICATION -> new SupporterAuthenticationPage(supporter).handle();
            case TICKETS -> new SupporterTicketsPage(supporter).handle();
            case ORDERS -> new SupporterOrdersPage(supporter).handle();
            case BACK -> stopRunning();
            case EXIT -> System.exit(0);
            default -> {
            }
        }
    }
}

enum SupporterMainMenuOption {
    AUTHENTICATION, TICKETS, ORDERS, BACK, EXIT
}
