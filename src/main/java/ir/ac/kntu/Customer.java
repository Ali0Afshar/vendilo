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

    private ShoppingCart shoppingCart;
    private Wallet wallet;

    private List<Address> addresses;
    private List<Order> orders;
    private List<SupportTicket> tickets;
    private List<Transaction> transactions;

    public Customer(int id, String firstName,String lastName, String email, String phoneNumber, String password) {
        super(id, password);
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;

        shoppingCart = new ShoppingCart(getId());
        wallet = new CustomerWallet(getId());
    }


    public Wallet getWallet() {
        return wallet;
    }

    public List<Address> getAddresses() {
        if (addresses == null) {
            CustomerDAO dao = new CustomerDAO();
            addresses = dao.getAddresses(id);
        }

        return addresses;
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

    public void buy(Address address) {
        CustomerDAO dao = new CustomerDAO();

        wallet.reduceAmount(shoppingCart.getTotalPrice() + shoppingCart.getShippingCost(address));

        dao.addOrder(id, shoppingCart, address);

        for (Product product : shoppingCart.getProducts()) {
            int productId = product.getId();
            int productCount = dao.getProductCountInShoppingCart(id, productId);
            dao.reduceProductCount(productId, productCount);
        }
        
        shoppingCart.clear();

    }

    public void addAddress(Address address) {
        CustomerDAO dao = new CustomerDAO();
        dao.addAddress(address);

        addresses = null;
    }
}
