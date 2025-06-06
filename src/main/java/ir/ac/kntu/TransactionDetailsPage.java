package ir.ac.kntu;

import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Transaction;
import ir.ac.kntu.util.Printer;

public class TransactionDetailsPage extends MenuPage {
    private Transaction transaction;

    public TransactionDetailsPage(Transaction transaction) {
        this.transaction = transaction;
    }

    @Override
    public void printMenu() {
        String title = "Transaction detail";
        String description = transaction.display();
        String[] options = { "Back", "Exit" };
        String message = "Choice option";

        Printer.printMenuWithDescription(title, description, options, message);
    }

    @Override
    public void handleOption() {
        switch (getOption(TransactionDetailsPageOptions.class)) {
            case BACK -> stopRunning();
            case EXIT -> System.exit(0);
            default -> {
            }
        }
    }
}

enum TransactionDetailsPageOptions {
    BACK, EXIT;
}
