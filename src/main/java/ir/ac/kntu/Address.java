package ir.ac.kntu;

public class Address {
    private int userId;
    private String title;
    private String state;
    private String city;
    private String description;

    public Address(int userId, String title, String state, String city, String description) {
        this.userId = userId;
        this.title = title;
        this.state = state;
        this.city = city;
        this.description = description;
    }
}
