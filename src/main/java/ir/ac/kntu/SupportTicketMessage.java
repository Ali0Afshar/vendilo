package ir.ac.kntu;

import java.time.Instant;

import ir.ac.kntu.util.Calendar;

public class SupportTicketMessage {
    private int id;
    private int supportTicketId;
    private int authorId;
    private String message;
    private Instant createAt;
    
    public SupportTicketMessage(int supportTicketId, int authorId, String message) {
        this.supportTicketId = supportTicketId;
        this.authorId = authorId;
        this.message = message;
        createAt = Calendar.now();
    }
    
}
