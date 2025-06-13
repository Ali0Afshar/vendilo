package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.CustomerSummary;
import ir.ac.kntu.models.Manager;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.util.Printer;

public class CustomerSummaryDetailPage extends MenuPage {
    private Manager manager;
    private CustomerSummary summary;

    private List<String> options = new ArrayList<>();

    public CustomerSummaryDetailPage(Manager manager, CustomerSummary summary) {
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
            case "Discount code" -> new CreateDiscountCodePage(manager, summary.getUserId()).handle();
            case "Vendilo plus" -> new AddToVendiloPlusPage(manager, summary).handle();
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {}
        }

        fillOptions();
    }

    private void fillOptions() {
        options.clear();

        options.add("Discount code");

        if (!summary.isSubscription()) {
            options.add("Vendilo plus");
        }

        options.add("Back");
        options.add("Exit");
    }
}
