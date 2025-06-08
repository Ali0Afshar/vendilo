package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.enums.SubscriptionPlan;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.util.Printer;

public class BuySubscriptionPlan extends MenuPage {
    private Customer customer;
    private SubscriptionPlan plan;

    private List<String> options = new ArrayList<>();

    public BuySubscriptionPlan(Customer customer, SubscriptionPlan plan) {
        this.customer = customer;
        this.plan = plan;
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Subscription plan";
        String message = "Choice Option";
        String description = plan.getDetails();

        if (customer.isSubscription()) {
            description += "\nYou are already a subscriber, you cannot purchase a new plan";
        }

        Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Buy a plan" -> {
                if (customer.getWallet().getBalance() < plan.getPrice()) {
                    Printer.printError("You do not have enough balance to purchase this plan");
                    return;
                }

                customer.buySubscription(plan);
            }
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {}
        }

        fillOptions();
    }

    private void fillOptions() {
        options.clear();

        if (!customer.isSubscription()) {
            options.add("Buy a plan");
        }

        options.add("Back");
        options.add("Exit");
    }
}
