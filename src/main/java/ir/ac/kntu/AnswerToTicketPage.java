package ir.ac.kntu;

import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.SupportTicket;
import ir.ac.kntu.util.NotifySender;
import ir.ac.kntu.util.Printer;

public class AnswerToTicketPage extends ActionPage {
    private SupportTicket ticket;
    private int supporterId;
    private String replyMessage;

    public AnswerToTicketPage(SupportTicket ticket, int supporterId) {
        this.ticket = ticket;
        this.supporterId = supporterId;
    }

    private final int STEP_COUNT = 1;

    @Override
    public String getPageTitle() {
        return "Answer";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter your response to this ticket: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> {
                if (input.isEmpty()) {
                    Printer.printError("Response cannot be empty.");
                    return;
                }

                replyMessage = input;
                nextStep();
            }
            default -> {
            }
        }
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public boolean onComplete() {
        ticket.answerTicket(supporterId, replyMessage);
        NotifySender.notifyTicketReply(ticket);
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }
}
