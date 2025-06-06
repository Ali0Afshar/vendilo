package ir.ac.kntu;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.Transaction;
import ir.ac.kntu.util.Printer;

public class FilterTransactionPage extends ActionPage {
    private Customer customer;
    private Instant startDate;
    private Instant endDate;

    private List<Transaction> filteredTransactions;

    private final int STEP_COUNT = 2;

    public FilterTransactionPage(Customer customer) {
        this.customer = customer;
    }

    @Override
    public String getPageTitle() {
        return "Filter transactions";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Please enter the start date in the format year-month-day (e.g., 2025-01-01): ");
            case 1 -> Printer.typeText("Please enter the end date in the format year-month-day (e.g., 2025-01-02): ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> {
                if (isValidDate(input)) {
                    startDate = parseDate(input);
                    nextStep();
                } else {
                    Printer.printError("Invalid date format");
                }
            }
            case 1 -> {
                if (isValidDate(input)) {
                    endDate = parseDate(input);
                    nextStep();
                } else {
                    Printer.printError("Invalid date format");
                }
            }
            default -> {
            }
        }
    }

    private boolean isValidDate(String stringDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        try {
            LocalDate localDate = LocalDate.parse(stringDate, formatter);
            localDate.atStartOfDay().toInstant(java.time.ZoneOffset.UTC);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private Instant parseDate(String stringDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate localDate = LocalDate.parse(stringDate, formatter);
        return localDate.atStartOfDay().toInstant(java.time.ZoneOffset.UTC);
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public boolean onComplete() {
        filteredTransactions = customer.getWallet().filterTransactions(startDate, endDate);
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }

    public List<Transaction> getFilteredTransactions() {
        return filteredTransactions;
    }
}
