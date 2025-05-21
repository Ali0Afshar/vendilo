package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.database.CustomerDAO;

public class Customer extends User {
    private int id;
    private String firstName;
	private String lastName;
    private String email;
	private String phoneNumber;

    private ShoppingCart shoppingCart = new ShoppingCart(getId());
    private Wallet wallet = new CustomerWallet(getId());

    private List<Address> addresses = new ArrayList<>();
    private List<Order> orders = new ArrayList<>();
    private List<SupportTicket> tickets = new ArrayList<>();
    private List<Transaction> transactions = new ArrayList<>();

    public Customer(int id, String firstName,String lastName, String email, String phoneNumber, String password) {
        super(id, password);
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }


    public Wallet getWallet() {
        return wallet;
    }

    public List<Address> getAddresses() {
        CustomerDAO dao = new CustomerDAO();
        return dao.getAddresses(id);
    }

    public List<Order> getOrders() {
        return orders;
    }

    public List<SupportTicket> getTickets() {
        return tickets;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public ShoppingCart getShoppingCart() {
        return shoppingCart;
    }

    public double getBalance() {
        return wallet.getBalance();
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
