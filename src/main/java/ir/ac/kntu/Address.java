package ir.ac.kntu;

public class Address {
    private int id;
    private int userId;
    private String title;
    private String state;
    private String city;
    private String description;

    public Address(int id, int userId, String title, String state, String city, String description) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.state = state;
        this.city = city;
        this.description = description;
    }

    public String displayAddress(int userId) {
        return "Title: " + title + 
        "\nState: " + state + 
        "\nCity: " + city;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
