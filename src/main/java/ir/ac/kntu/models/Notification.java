package ir.ac.kntu.models;

import java.time.Instant;

import ir.ac.kntu.database.NotificationDAO;
import ir.ac.kntu.enums.NotificationType;
import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.util.Calendar;

public class Notification {
    private int id;
    private int customerId;
    private NotificationType type;
    private String title;
    private String body;
    private int targetId;
    private Instant createdAt;
    private boolean isRead;
    
    public Notification(int id, int customerId, NotificationType type, String title, String body, int targetId,
            Instant createdAt, boolean isRead) {
        this.id = id;
        this.customerId = customerId;
        this.type = type;
        this.title = title;
        this.body = body;
        this.targetId = targetId;
        this.createdAt = createdAt;
        this.isRead = isRead;
    }

    public Notification(int customerId, NotificationType type, String title, String body, int targetId) {
        this.customerId = customerId;
        this.type = type;
        this.title = title;
        this.body = body;
        this.targetId = targetId;
    }

    public String display() {
        String info = "";

        if (!isRead) {
            info += TextColor.RED.getCode() + "Unread " + TextColor.RESET.getCode();
        }

        info += title;
        return info;
    }

    public String getDetail() {
        return body +
        "\n" + Calendar.formatReadable(createdAt);
    }

    public int getId() {
        return id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public NotificationType getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public int getTargetId() {
        return targetId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setIsRead(boolean isRead) {
        this.isRead = isRead;
        NotificationDAO.updateReadStatus(id, isRead);
    }
}
