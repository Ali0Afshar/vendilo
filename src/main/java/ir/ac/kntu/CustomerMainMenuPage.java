package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.util.Printer;

public class CustomerMainMenuPage extends MenuPage {
    private Customer customer;

    private List<String> options = new ArrayList<>();

    public CustomerMainMenuPage(Customer customer) {
        this.customer = customer;
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Main Menu";
        String message = "Choice option";

        if (customer.isBlocked()) {
            String description = "You blocked by manager";
            Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
        } else {
            Printer.printMenu(title, options.toArray(new String[0]), message);
        }
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Search" -> new CustomerSearchPage(customer).handle();
            case "Shopping cart" -> new CustomerShoppingCartPage(customer).handle();
            case "Addresses" -> new CustomerAddressesPage(customer).handle();
            case "Wallet" -> new CustomerWalletPage(customer).handle();
            case "Orders" -> new CustomerOrdersPage(customer).handle();
            case "Vendilo plus" -> new VendiloPlusPage(customer).handle();
            case "Discount code" -> new CustomerDiscountCodePage(customer).handle();
            case "Support" -> new CustomerSupportPage(customer).handle();
            case "Setting" -> new CustomerSettingPage(customer).handle();
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> { // handle notification
                new CustomerNotificationsPage(customer).handle();
            }
        }

        fillOptions();
    }

    private void fillOptions() {
        options.clear();

        if (customer.isBlocked()) {
            options.add("Back");
            options.add("Exit");
            return;
        }

        String notificationsOptions = "Notifications";
        int countUnreadNotifications = customer.countUnreadNotifications();

        if (countUnreadNotifications > 0) {
            notificationsOptions += " (" + countUnreadNotifications + " Unread)";
        }

        options.add("Search");
        options.add("Shopping cart");
        options.add("Addresses");
        options.add("Wallet");
        options.add("Orders");
        options.add("Vendilo plus");
        options.add("Discount code");
        options.add("Support");
        options.add(notificationsOptions);
        options.add("Setting");
        options.add("Back");
        options.add("Exit");
    }
}
