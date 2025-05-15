package ir.ac.kntu;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.util.Calendar;

public class SupportTicket {
    private int id;
    private int customerId;
    private OrderIssue title;
    private String description;
    private RequestStatus status;
    private Instant createAt;

    private List<SupportTicketMessage> messages = new ArrayList<>();

    public SupportTicket(int customerId, OrderIssue title, String description) {
        this.customerId = customerId;
        this.title = title;
        this.description = description;
        createAt = Calendar.now();
        status = RequestStatus.REGISTERED;
    }
        
}

enum OrderIssue {
    QUALITY_REPORT, ORDER_DISCREPANCY, ORDER_NOT_RECEIVED
}

enum RequestStatus {
    REGISTERED, IN_PROGRESS, CLOSED
}
