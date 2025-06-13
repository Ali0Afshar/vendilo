package ir.ac.kntu.models;

public class CustomerSummary {
    private int userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private double totalAmount;

    public CustomerSummary(int userId, String firstName, String lastName,
                           String email, String phoneNumber, double totalAmount) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.totalAmount = totalAmount;
    }

    public String display() {
        return "Email: " + email + " -> " + "Total purchase amount last month: " + totalAmount;
    }
}
