package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Seller;
import ir.ac.kntu.models.Transaction;
import ir.ac.kntu.util.Printer;

public class ViewSellerTransactionPage extends MenuPage {
    private Seller seller;
    private int index = 0;

    private List<Transaction> transactions;
    private List<String> options = new ArrayList<>();

    private final int MAX_TRANSACTION_COUNT_DISPLAY = 5;

    public ViewSellerTransactionPage(Seller seller) {
        this.seller = seller;
        transactions = seller.getWallet().getTransactions();
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Transactions";
        String message = "Choice option";

        if (transactions.isEmpty()) {
            Printer.printMenuWithDescription(title,"You have no transactions" ,options.toArray(new String[0]), message);
        } else {
            Printer.printMenu(title, options.toArray(new String[0]), message);
        }
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Filter by date" -> {
                FilterSellerTransactionPage filterPage = new FilterSellerTransactionPage(seller);
                filterPage.handle();
                if (filterPage.getFilteredTransactions() != null) {
                    transactions = filterPage.getFilteredTransactions();
                }
            }
            case "Previous" -> index -= MAX_TRANSACTION_COUNT_DISPLAY;
            case "Next" -> index += MAX_TRANSACTION_COUNT_DISPLAY;
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {
                Transaction transaction = transactions.get(index + optionIndex);
                new TransactionDetailsPage(transaction).handle();
            }
        }

        fillOptions();
    }

    private void fillOptions() {
        options.clear();

        if (transactions.size() == 0) {
            options.add("Back");
            options.add("Exit");
            return;
        }

        for (int i = index; i < transactions.size() && i < index + MAX_TRANSACTION_COUNT_DISPLAY; i++) {
            options.add(transactions.get(i).display());
        }

        options.add("Filter by date");

        if (index > 0) {
            options.add("Previous");
        }
        if (index + MAX_TRANSACTION_COUNT_DISPLAY < transactions.size()) {
            options.add("Next");
        }

        options.add("Back");
        options.add("Exit");
    }
}
