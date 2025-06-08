package ir.ac.kntu;

import ir.ac.kntu.enums.SubscriptionPlan;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.util.Printer;

public class VendiloPlusPage extends MenuPage {
    private Customer customer;
    private String description;

    public VendiloPlusPage(Customer customer) {
        this.customer = customer;
    }

    @Override
    public void printMenu() {
        String title = "Main Menu";
        String[] options = {"1 Month", "3 Months", "1 Year", "Back", "Exit"};
        String message = "Choice option";

        if (customer.isSubscription()) {
            description = customer.getSubscription().display();
        } else {
            description = "You are not subscribed";
        }

        Printer.printMenuWithDescription(title, description, options, message);
    }

    @Override
    public void handleOption() {
        switch (getOption(VendiloPlusOptions.class)) {
            case ONE_MONTH -> new BuySubscriptionPlan(customer, SubscriptionPlan.ONE_MONTH).handle();
            case THREE_MONTHS -> new BuySubscriptionPlan(customer, SubscriptionPlan.THREE_MONTHS).handle();
            case ONE_YEAR -> new BuySubscriptionPlan(customer, SubscriptionPlan.ONE_YEAR).handle();
            case BACK -> stopRunning();
            case EXIT -> System.exit(0);
            default -> {
            }
        }
    }
}

enum VendiloPlusOptions {
    ONE_MONTH, THREE_MONTHS, ONE_YEAR, BACK, EXIT
}
