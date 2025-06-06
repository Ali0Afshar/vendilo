package ir.ac.kntu.models;

import java.time.Instant;
import java.util.List;

import ir.ac.kntu.database.SupporterDAO;

public class Supporter extends User {
    private String name;
    private String username;

    public Supporter(int id, String name, String username, String password) {
        super(id, password);

        this.name = name;
        this.username = username;
    }

    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }

    public List<SupportTicket> getTickets() {
        return SupporterDAO.getAllTickets();
    }

    public List<SupportTicket> getFilteredTickets(String status, String title) {
        return SupporterDAO.getTicketsByFilters(status, title);
    }

    public List<Seller> getAuthenticationRequests() {
        return SupporterDAO.getAuthenticationRequests();
    }

    public List<Order> getOrders() {
        return SupporterDAO.getAllOrders();
    }

    public List<Order> getFilteredOrders(Instant startDate, Instant endDate, String customerEmail) {
        return SupporterDAO.getFilteredOrders(startDate, endDate, customerEmail);
    }
}
