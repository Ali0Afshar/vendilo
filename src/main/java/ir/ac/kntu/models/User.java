package ir.ac.kntu.models;

import ir.ac.kntu.database.UserDAO;

public abstract class User {
    private int id;
    private String password;
    private boolean isBlocked;

    public User(int id, String password, boolean isBlocked) {
        this.id = id;
        this.password = password;
        this.isBlocked = isBlocked;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPassword() {
        return password;
    }

    public boolean isBlocked() {
        return isBlocked;
    }

    public void setBlocked(boolean isBlocked) {
        this.isBlocked = isBlocked;
    }

    public void updateBlockStatus(boolean isBlocked) {
        UserDAO.updateBlockStatus(id, isBlocked);
        this.isBlocked = isBlocked;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public abstract String display();
    
    public abstract String getDetails();
}
