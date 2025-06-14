package ir.ac.kntu.models;

public class ManagerMessage {
    private int id;
    private int managerId;
    private String title;
    private String message;
    
    public ManagerMessage(int managerId, String title, String message) {
        this.managerId = managerId;
        this.title = title;
        this.message = message;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getManagerId() {
        return managerId;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }
}
