package ir.ac.kntu.models;

import java.time.Instant;

import ir.ac.kntu.database.SupportTicketDAO;
import ir.ac.kntu.database.SupporterDAO;
import ir.ac.kntu.enums.RequestStatus;
import ir.ac.kntu.enums.SupportTicketType;
import ir.ac.kntu.util.Calendar;

public class SupportTicket {
    private int id;
    private int customerId;
    private int supporterId;
    private SupportTicketType title;
    private String description;
    private RequestStatus status;
    private Instant createAt;
    private Instant answerAt;
    private String supportAnswer;

    public SupportTicket(int id, int customerId, int supporterId, SupportTicketType title, String description,
            RequestStatus status, Instant createAt, Instant answerAt, String supportAnswer) {
        this.id = id;
        this.customerId = customerId;
        this.supporterId = supporterId;
        this.title = title;
        this.description = description;
        this.status = status;
        this.createAt = createAt;
        this.answerAt = answerAt;
        this.supportAnswer = supportAnswer;
    }

    public SupportTicket(int customerId, SupportTicketType title, String description) {
        this.customerId = customerId;
        this.title = title;
        this.description = description;
        status = RequestStatus.REGISTERED;
        createAt = Calendar.now();
    }
    
    public void setState(RequestStatus status) {
        this.status = status;
    }

    public String display() {
        return "Title: " + title +
                "\nStatus: " + status.name();
    }

    public String displayDetail() {
        String detail = "Title: " + title +
                "\nStatus: " + status.name() +
                "\nDescription: " + description;

        if (!title.equals(SupportTicketType.AUTHENTICATION)) {
            detail += "\nTicket registered on " + Calendar.formatReadable(createAt);
        }

        if (supportAnswer != null) {
            detail += "\nSupport answer: " + supportAnswer +
                    "\nSupport responded on " + Calendar.formatReadable(answerAt);
        }

        return detail;

    }

    public int getId() {
        return id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public int getSupporterId() {
        return supporterId;
    }

    public SupportTicketType getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public Instant getCreateAt() {
        return createAt;
    }

    public Instant getAnswerAt() {
        return answerAt;
    }

    public String getSupportAnswer() {
        return supportAnswer;
    }

    public void answerTicket(int supporterId, String replayMessage) {
        status = RequestStatus.IN_PROGRESS;
        this.supporterId = supporterId;
        supportAnswer = replayMessage;
        answerAt = Calendar.now();
        SupporterDAO.answerTicket(id, supporterId, replayMessage, answerAt);
    }

    public void updateTicketStatus(String status) {
        this.status = RequestStatus.valueOf(status.toUpperCase());
        System.out.println(SupportTicketDAO.updateTicketStatus(id, status));
    }
}
