package ir.ac.kntu.models;

public class Manager extends User {
    private String username;

    public Manager(int id, String password, String username) {
        super(id, password);
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
