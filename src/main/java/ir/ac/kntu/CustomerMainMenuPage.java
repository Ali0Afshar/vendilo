package ir.ac.kntu;

import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.util.Printer;

public class CustomerMainMenuPage extends MenuPage {
    private Customer customer;

    public CustomerMainMenuPage(Customer customer) {
        this.customer = customer;
    }

    @Override
    public void printMenu() {
        String title = "Main Menu";        
        String message = "Choice option";

        String notificationsOptions = "Notifications";
        int countUnreadNotifications = customer.countUnreadNotifications();

        if (countUnreadNotifications > 0) {
            notificationsOptions += " (" + countUnreadNotifications + " Unread)";
        }

        String[] options = { "Search", "Shopping cart", "Addresses", "Wallet", "Orders", "Vendilo plus",
                "Discount code", "Support", notificationsOptions, "Setting", "Back", "Exit" };
                
        Printer.printMenu(title, options, message);
    }

    @Override
    public void handleOption() {
        switch (getOption(MainMenuOption.class)) {
            case SEARCH -> new CustomerSearchPage(customer).handle();
            case SHOPPING_CART -> new CustomerShoppingCartPage(customer).handle();
            case ADDRESSES -> new CustomerAddressesPage(customer).handle();
            case WALLET -> new CustomerWalletPage(customer).handle();
            case ORDERS -> new CustomerOrdersPage(customer).handle();
            case VENDILO_PLUS -> new VendiloPlusPage(customer).handle();
            case DISCOUNT_CODE -> new CustomerDiscountCodePage(customer).handle();
            case SUPPORT -> new CustomerSupportPage(customer).handle();
            case NOTIFICATIONS -> new CustomerNotificationsPage(customer).handle();
            case SETTING -> new CustomerSettingPage(customer).handle();
            case BACK -> stopRunning();
            case EXIT -> System.exit(0);
            default -> {
            }
        }
    }
}

enum MainMenuOption {
    SEARCH, SHOPPING_CART, ADDRESSES, WALLET, ORDERS, VENDILO_PLUS, DISCOUNT_CODE, SUPPORT, NOTIFICATIONS, SETTING, BACK, EXIT
}
