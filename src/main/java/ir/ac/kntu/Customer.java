package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

public class Customer extends User{
    private String firstName;
	private String lastName;
    private String email;
	private String phoneNumber;
    
    private ShoppingCart shoppingCart;
    private Wallet wallet;

    private List<Address> addresses;
    private List<Order> orders;
    private List<Ticket> tickets;
    private List<Transaction> transactions;

    public Customer(String firstName,String lastName, String email, String phoneNumber, String password) {
        super(password);
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;

        shoppingCart = new ShoppingCart();
        wallet = new Wallet();

        addresses = new ArrayList<>();
        orders = new ArrayList<>();
        tickets = new ArrayList<>();
        transactions = new ArrayList<>();
    }
}
