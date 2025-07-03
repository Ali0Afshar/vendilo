package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Supporter;
import ir.ac.kntu.util.Printer;

public class SupporterMainMenuPage extends MenuPage {
    private Supporter supporter;
    
    private List<String> options = new ArrayList<>();

    public SupporterMainMenuPage(Supporter supporter) {
        this.supporter = supporter;
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Main Menu";
        String message = "Choice option";

        if (supporter.isBlocked()) {
            Printer.printMenuWithDescription(title, "You blocked by manager", options.toArray(new String[0]), message);
        } else {
            Printer.printMenu(title, options.toArray(new String[0]), message);
        }
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Tickets" -> new SupporterTicketsPage(supporter).handle();
            case "Orders" -> new SupporterOrdersPage(supporter).handle();
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {
            }
        }

        fillOptions();
    }

    private void fillOptions() {
        options.clear();

        if (supporter.isBlocked()) {
            options.add("Back");
            options.add("Exit");
            return;
        }

        options.add("Tickets");
        options.add("Orders");
        options.add("Back");
        options.add("Exit");
    }
}
