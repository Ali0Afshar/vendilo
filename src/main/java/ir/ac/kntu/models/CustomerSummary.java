package ir.ac.kntu.models;

public class CustomerSummary {
    private int userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private double totalAmount;
    private VendiloPlus vendiloPlus;

    public CustomerSummary(int userId, String firstName, String lastName,
                           String email, String phoneNumber, double totalAmount) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.totalAmount = totalAmount;
    }

    public int getUserId() {
        return userId;
    }

    public void setVendiloPlus(VendiloPlus vendiloPlus) {
        this.vendiloPlus = vendiloPlus;
    }

    public boolean isSubscription() {
        return vendiloPlus != null && vendiloPlus.isActive();
    }

    public VendiloPlus getVendiloPlus() {
        return vendiloPlus;
    }

    public String display() {
        return "Email: " + email + " -> " + "Total purchase amount last month: " + totalAmount;
    }

    public String getDetails() {
        String details = "First name: " + firstName +
                "\nLast name: " + lastName +
                "\nEmail: " + email +
                "\nPhone number: " + phoneNumber +
                "\nTotal purchase amount last month: " + totalAmount;

        if (vendiloPlus != null) {
            details += "\nVendilo plus: " + vendiloPlus.display();
        } else {
            details += "\nNot a Vendilo Plus subscriber";
        }

        return details;
    }
}
