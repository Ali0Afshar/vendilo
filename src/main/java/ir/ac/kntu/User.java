package ir.ac.kntu;

public abstract class User {
    private int id;
    private String password;

    public User(String password) {
        this.password = password;
    }

    public int getId() {
        return id;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
