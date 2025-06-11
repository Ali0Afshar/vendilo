package ir.ac.kntu;

import ir.ac.kntu.enums.OrderIssue;
import ir.ac.kntu.enums.SupportTicketType;
import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.SupportTicket;
import ir.ac.kntu.util.Printer;

public class NewTicketPage extends ActionPage {
    private Customer customer;
    private OrderIssue title;
    private String description;

    private final int STEP_COUNT = 2;

    public NewTicketPage(Customer customer) {
        this.customer = customer;
    }

    @Override
    public String getPageTitle() {
        return "New Ticket";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText(
                    "Enter title (1. Quality report, 2. Order discrepancy, 3. Order not received, 4. Setting): ");
            case 1 -> Printer.typeText("Enter description: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> handleTitle(input);
            case 1 -> {
                description = input;
                nextStep();
            }
            default -> {
            }
        }
    }

    private void handleTitle(String input) {
        int index;
        OrderIssue[] orderIssueValues = OrderIssue.values();

        try {
            index = Integer.parseInt(input) - 1;
            if (index < 0 || index >= orderIssueValues.length) {
                Printer.printError("Input most between 1-" + orderIssueValues.length);
                return;
            }
        } catch (Exception e) {
            Printer.printError("Input most be a number");
            return;
        }

        title = orderIssueValues[index];
        nextStep();
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public boolean onComplete() {
        SupportTicketType ticketTitle = SupportTicketType.valueOf(title.name());
        SupportTicket ticket = new SupportTicket(customer.getId(), ticketTitle, description);
        customer.newTicket(ticket);
        Printer.printColored("New ticket added successfully.", TextColor.GREEN);
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }

}
