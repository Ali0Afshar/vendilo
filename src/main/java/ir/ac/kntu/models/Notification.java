package ir.ac.kntu.models;

import java.time.Instant;

import ir.ac.kntu.enums.NotificationType;
import ir.ac.kntu.enums.TextColor;

public class Notification {
    private int id;
    private int customerId;
    private NotificationType type;
    private String title;
    private String body;
    private int targetId;
    private Instant createdAt;
    private boolean read;
    
    public Notification(int id, int customerId, NotificationType type, String title, String body, int targetId,
            Instant createdAt, boolean read) {
        this.id = id;
        this.customerId = customerId;
        this.type = type;
        this.title = title;
        this.body = body;
        this.targetId = targetId;
        this.createdAt = createdAt;
        this.read = read;
    }

    public String display() {
        String info = "";

        if (!read) {
            info += TextColor.RED.getCode() + "Unread " + TextColor.RESET.getCode();
        }

        info += title;
        return info;
    }
}
