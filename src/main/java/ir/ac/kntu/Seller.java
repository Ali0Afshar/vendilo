package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

public class Seller extends User{
    private String firstName;
	private String lastName;
	private String storeTitle;
	private String nationalCode;
	private String phoneNumber;
	private String state;
	private String storeId;
    private boolean isAuthenticated;

    private List<Product> products = new ArrayList<>();
    private List<Order> orders = new ArrayList<>();

    public Seller(int id, String password, String firstName, String lastName, String storeTitle, String nationalCode,
            String phoneNumber, String state) {

        super(id, password);
        this.firstName = firstName;
        this.lastName = lastName;
        this.storeTitle = storeTitle;
        this.nationalCode = nationalCode;
        this.phoneNumber = phoneNumber;
        this.state = state;
    }
}
