package ir.ac.kntu;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import ir.ac.kntu.database.CustomerDAO;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Order;
import ir.ac.kntu.models.Supporter;
import ir.ac.kntu.util.Printer;
import ir.ac.kntu.util.UserValidator;

public class FilterSupporterOrdersPage extends ActionPage {
    private Supporter supporter;
    private Instant startDate;
    private Instant endDate;
    private String customerEmail;

    private List<Order> filteredOrders;

    private final int STEP_COUNT = 3;

    public FilterSupporterOrdersPage(Supporter supporter) {
        this.supporter = supporter;
    }

    @Override
    public String getPageTitle() {
        return "Filter orders";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Please enter the start date in the format year-month-day (e.g., 2025-01-01): ");
            case 1 -> Printer.typeText("Please enter the end date in the format year-month-day (e.g., 2025-01-02): ");
            case 2 -> Printer.typeText("Please enter the customer email: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> {
                if (input.isEmpty()) {
                    startDate = null;
                    nextStep();
                    return;
                }

                if (isValidDate(input)) {
                    startDate = parseDate(input);
                    nextStep();
                } else {
                    Printer.printError("Invalid date format");
                }
            }
            case 1 -> {
                if (input.isEmpty()) {
                    endDate = null;
                    nextStep();
                    return;
                }

                if (isValidDate(input)) {
                    endDate = parseDate(input);
                    nextStep();
                } else {
                    Printer.printError("Invalid date format");
                }
            }
            case 2 -> {
                if (input.isEmpty()) {
                    customerEmail = null;
                    nextStep();
                    return;
                }

                if (!UserValidator.isValidEmail(input)) {
                    Printer.printError("Invalid email format");
                    return;
                }
                if (!CustomerDAO.isExistEmail(input)) {
                    Printer.printError("There is no customer with this email");
                    return;
                }
                    
                customerEmail = input;
                nextStep();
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
        filteredOrders = supporter.getFilteredOrders(startDate, endDate, customerEmail);
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }

    public List<Order> getFilteredOrders() {
        return filteredOrders;
    }
}
