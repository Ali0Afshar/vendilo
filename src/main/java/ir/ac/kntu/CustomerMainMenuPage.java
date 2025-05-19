package ir.ac.kntu;

public class CustomerMainMenuPage extends MenuPage{
    private Customer customer;

    public CustomerMainMenuPage(Customer customer) {
        this.customer = customer;
    }

    @Override
    public void printMenu() {
        String title = "Main Menu";
        String[] options = {"Search", "Shopping cart", "Addresses", "Wallet", "Orders", "Setting", "Support", "Back", "Exit"};
        String message = "Choice option";
        
        Printer.printMenu(title, options, message);
    }

    @Override
    public void handleOption() {
        switch (getOption(MainMenuOption.class)) {
            case SEARCH -> new CustomerSearchPage(customer).handle();
            case SHOPPING_CART -> new CustomerShoppingCartPage(customer).handle();
            case ADDRESSES -> new CustomerAddressesPage().handle();
            case WALLET -> new CustomerWalletPage().handle();
            case ORDERS -> new CustomerOrdersPage().handle();
            case SETTING -> new CustomerSettingPage().handle();
            case SUPPORT -> new CustomerSupportPage().handle();
            case BACK -> stopRunning();
            case EXIT -> System.exit(0);
            default -> {}
        }
    }
}

enum MainMenuOption {
    SEARCH, SHOPPING_CART, ADDRESSES, WALLET, ORDERS, SETTING, SUPPORT, BACK, EXIT
}
