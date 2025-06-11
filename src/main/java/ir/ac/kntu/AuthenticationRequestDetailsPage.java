package ir.ac.kntu;

import ir.ac.kntu.database.SellerDAO;
import ir.ac.kntu.enums.RequestStatus;
import ir.ac.kntu.enums.SellerStatus;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.SupportTicket;
import ir.ac.kntu.util.Printer;

public class AuthenticationRequestDetailsPage extends ActionPage {
    private SupportTicket ticket;
    private String status = "";
    private String rejectedReason;

    private final int STEP_COUNT = 2;

    public AuthenticationRequestDetailsPage(SupportTicket ticket) {
        this.ticket = ticket;
    }

    @Override
    public String getPageTitle() {
        return "Authentication";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Please indicate whether the request was rejected or approved (r/a): ");
            case 1 -> Printer.typeText("Please specify the reason for rejection: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        input = input.toLowerCase();

        switch (getStep()) {
            case 0 -> {
                if ("r".equalsIgnoreCase(input)) {
                    status = SellerStatus.REJECTED.name().toLowerCase();
                } else if ("a".equalsIgnoreCase(input)) {
                    status = SellerStatus.APPROVED.name().toLowerCase();
                } else {
                    Printer.printError("Invalid input. Just r or a");
                    return;
                }

                nextStep();
            }
            case 1 -> {
                if (input.isEmpty()) {
                    Printer.printError("Input can't be empty");
                    return;
                }

                rejectedReason = input;
                nextStep();
            }
            default -> {
            }
        }
    }

    @Override
    public boolean isComplete() {
        if (status.equalsIgnoreCase(SellerStatus.APPROVED.name())) {
            return true;
        }

        return getStep() >= STEP_COUNT;
    }

    @Override
    public boolean onComplete() {
        ticket.setState(RequestStatus.valueOf(status.toUpperCase()));
        SellerDAO.updateSellerStatus(ticket.getCustomerId(), status, rejectedReason);
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }
}
