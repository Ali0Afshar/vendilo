package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.Manager;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.SellerSummary;
import ir.ac.kntu.util.Printer;

public class SellerSummaryDetailPage extends MenuPage {
    private Manager manager;
    private SellerSummary summary;

    private List<String> options = new ArrayList<>();

    public SellerSummaryDetailPage(Manager manager, SellerSummary summary) {
        this.manager = manager;
        this.summary = summary;
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Summary";
        String message = "Choice Option";
        String description = summary.getDetails();

        Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Reward this seller" -> new RewardToSeller(manager, summary).handle();
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {}
        }

        fillOptions();
    }

    private void fillOptions() {
        options.clear();

        options.add("Reward this seller");
        options.add("Back");
        options.add("Exit");
    }
}
