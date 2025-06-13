package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.CustomerSummary;
import ir.ac.kntu.models.Manager;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Order;
import ir.ac.kntu.util.Printer;

public class ManagerCustomerManagementPage extends MenuPage {
    private Manager manager;
    private int index = 0;

    private List<CustomerSummary> summaries;
    private List<String> options = new ArrayList<>();

    private final int MAX_SUMMARY_COUNT_DISPLAY = 5;

    public ManagerCustomerManagementPage(Manager manager) {
        this.manager = manager;
        summaries = manager.getCustomerSummaries();
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Customer summary";
        String message = "Choice Option";

        if (summaries.isEmpty()) {
            String description = "Customer not found";
            Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
        } else {
            Printer.printMenu(title, options.toArray(new String[0]), message);
        }
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Previous" -> index -= MAX_SUMMARY_COUNT_DISPLAY;
            case "Next" -> index += MAX_SUMMARY_COUNT_DISPLAY;
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {
                CustomerSummary selectedSummary = summaries.get(index + optionIndex);
                new CustomerSummaryDetailPage(manager, selectedSummary).handle();
            }
        }

        fillOptions();
    }

    private void fillOptions() {
        if (summaries.isEmpty()) {
            options.add("Back");
            options.add("Exit");
            return;
        }

        options.clear();

        for (int i = index; i < summaries.size() && i < index + MAX_SUMMARY_COUNT_DISPLAY; i++) {
            options.add(summaries.get(i).display());
        }

        if (index > 0) {
            options.add("Previous");
        }
        if (index + MAX_SUMMARY_COUNT_DISPLAY < summaries.size()) {
            options.add("Next");
        }

        options.add("Back");
        options.add("Exit");
    }
}
