package ir.ac.kntu.models;

import java.time.Instant;
import java.util.List;

import ir.ac.kntu.database.SupporterDAO;
import ir.ac.kntu.enums.SupportTicketType;

public class Supporter extends User {
    private String name;
    private String username;

    private List<SupportTicketType> allowedTicket;

    public Supporter(int id, String name, String username, String password) {
        super(id, password);

        this.name = name;
        this.username = username;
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

    public String getUsername() {
        return username;
    }

    public List<SupportTicket> getTickets() {
        return SupporterDAO.getAllTickets(allowedTicket);
    }

    public List<SupportTicket> getFilteredTickets(String status, String title) {
        return SupporterDAO.getTicketsByFilters(allowedTicket, status, title);
    }

    public List<Order> getOrders() {
        return SupporterDAO.getAllOrders();
    }

    public List<Order> getFilteredOrders(Instant startDate, Instant endDate, String customerEmail) {
        return SupporterDAO.getFilteredOrders(startDate, endDate, customerEmail);
    }

    @Override
    public String display() {
        return "Role: Supporter" +
                "\nUsername: " + username;
    }
}
