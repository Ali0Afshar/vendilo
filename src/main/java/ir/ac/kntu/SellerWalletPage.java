package ir.ac.kntu;

import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Seller;
import ir.ac.kntu.util.Printer;

public class SellerWalletPage extends MenuPage {
    private Seller seller;

    public SellerWalletPage(Seller seller) {
        this.seller = seller;
    }

    @Override
    public void printMenu() {
        String title = "Wallet";
        String description = "Your current balance is $" + seller.getWallet().getBalance();
        ;
        String[] options = { "Withdraw money", "View transactions", "Back", "Exit" };
        String message = "Choice option";

        Printer.printMenuWithDescription(title, description, options, message);
    }

    @Override
    public void handleOption() {
        switch (getOption(SellerWalletPageOptions.class)) {
            case WITHDRAW_MONEY -> new WalletWithdrawalPage(seller).handle();
            case VIEW_TRANSACTION -> new ViewSellerTransactionPage(seller).handle();
            case BACK -> stopRunning();
            case EXIT -> System.exit(0);
            default -> {
            }
        }
    }
}

enum SellerWalletPageOptions {
    WITHDRAW_MONEY, VIEW_TRANSACTION, BACK, EXIT
}
