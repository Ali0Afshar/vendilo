package ir.ac.kntu.models;

import java.time.Instant;
import java.util.List;

import ir.ac.kntu.database.OrderDAO;
import ir.ac.kntu.database.SupportTicketDAO;
import ir.ac.kntu.database.SupporterDAO;
import ir.ac.kntu.enums.SupportTicketType;

public class Supporter extends User {
    private String name;
    private String username;

    private List<SupportTicketType> allowedTicket;

    public Supporter(int id, String name, String username, String password,
            List<SupportTicketType> allowedTicket, boolean isBlocked) {
        super(id, password, isBlocked);

        this.name = name;
        this.username = username;
        this.allowedTicket = allowedTicket;
    }

    public boolean addToDatabase() {
        return SupporterDAO.addSupporter(this);
    }

    public List<SupportTicketType> getAllowedTicket() {
        return allowedTicket;
    }

    public void setAllowedTicket(List<SupportTicketType> allowedTicket) {
        this.allowedTicket = allowedTicket;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<SupportTicket> getTickets() {
        return SupportTicketDAO.getAllTickets(allowedTicket);
    }

    public List<SupportTicket> getFilteredTickets(String status, String title) {
        return SupportTicketDAO.getTicketsByFilters(allowedTicket, status, title);
    }

    public List<Order> getOrders() {
        return OrderDAO.getAllOrders();
    }

    public List<Order> getFilteredOrders(Instant startDate, Instant endDate, String customerEmail) {
        return OrderDAO.getFilteredOrders(startDate, endDate, customerEmail);
    }

    @Override
    public String display() {
        return "Role: Supporter" +
                "\nUsername: " + username;
    }

    @Override
    public String getDetails() {
        String details = "Name: " + name +
                "\nUsername: " + username +
                "\nPassword: " + getPassword();

        if (!allowedTicket.isEmpty()) {
            details += "\nAllowed type: ";
            int index = 1;

            for (SupportTicketType type : allowedTicket) {
                details += index++ + "." + type.name().toLowerCase() + " ";
            }
        }

        return details;
    }

    public void update() {
        SupporterDAO.updateSupporter(this);
    }
}
