package ir.ac.kntu;

import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.util.Printer;

public class CustomerWalletPage extends MenuPage {
    private Customer customer;

    public CustomerWalletPage(Customer customer) {
        this.customer = customer;
    }

    @Override
    public void printMenu() {
        String title = "Wallet";
        String description = "Your current balance is $" + customer.getWallet().getBalance();
        ;
        String[] options = { "Wallet Top-Up", "View transactions", "Back", "Exit" };
        String message = "Choice option";

        Printer.printMenuWithDescription(title, description, options, message);
    }

    @Override
    public void handleOption() {
        switch (getOption(CustomerWalletPageOptions.class)) {
            case WALLET_TOP_UP -> new WalletRechargePage(customer).handle();
            case VIEW_TRANSACTION -> new ViewTransactionPage(customer).handle();
            case BACK -> stopRunning();
            case EXIT -> System.exit(0);
            default -> {
            }
        }
    }
}

enum CustomerWalletPageOptions {
    WALLET_TOP_UP, VIEW_TRANSACTION, BACK, EXIT
}
