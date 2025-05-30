package ir.ac.kntu;

import java.util.List;

import ir.ac.kntu.database.CustomerDAO;
import ir.ac.kntu.database.UserDAO;

public class Customer extends User {
    private int id;
    private String firstName;
	private String lastName;
    private String email;
	private String phoneNumber;

    private ShoppingCart shoppingCart;
    private CustomerWallet wallet;

    private List<Address> addresses;
    private List<Order> orders;
    private List<SupportTicket> tickets;

    public Customer(int id, String firstName,String lastName, String email, String phoneNumber, String password) {
        super(id, password);
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;

        shoppingCart = new ShoppingCart(getId());
        wallet = CustomerDAO.createWalletIfNotExists(id);
    }


    public CustomerWallet getWallet() {
        return wallet;
    }

    public List<Address> getAddresses() {
        if (addresses == null) {
            addresses = CustomerDAO.getAddresses(id);
        }

        return addresses;
    }

    public List<Order> getOrders() {
        if (orders == null) {
            orders = CustomerDAO.getOrdersByCustomerId(id);
        }

        return orders;
    }

    public List<SupportTicket> getTickets() {
        if (tickets == null) {
            tickets = CustomerDAO.getTicketsByCustomerId(id);
        }

        return tickets;
    }

    public ShoppingCart getShoppingCart() {
        return shoppingCart;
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
        wallet.reduceAmount(shoppingCart.getTotalPrice() + shoppingCart.getShippingCost(address));

        CustomerDAO.addOrder(id, shoppingCart, address);
        double amount = -1 * (shoppingCart.getTotalPrice() + shoppingCart.getShippingCost(address));
        wallet.addTransaction(amount);

        for (Product product : shoppingCart.getProducts()) {
            int productId = product.getId();
            int productCount = CustomerDAO.getProductCountInShoppingCart(id, productId);
            CustomerDAO.reduceProductCount(productId, productCount);
        }
        
        shoppingCart.clear();
        orders = null;
    }

    public void addAddress(Address address) {
        CustomerDAO.addAddress(address);

        addresses = null;
    }

    public void deleteAddress(int addressId) {
        CustomerDAO.deleteAddress(addressId);
        addresses = null;
    }

    public void updateAddress(int addressId, Address address) {
        CustomerDAO.updateAddress(addressId, address);
        addresses = null;
    }

    public Address getAddressById(int id) {
        for (Address address : getAddresses()) {
            if (address.getId() == id) {
                return address;
            }
        }

        return null;
    }

    public String display() {
        return "firstName: " + firstName +
        "\nlastName: " + lastName +
        "\nemail: " + email +
        "\nphoneNumber: " + phoneNumber +
        "\nPassword: " + getPassword();
    }

    public void updateEmail(String newEmail) {
        CustomerDAO.updateCustomerField(id, "email", newEmail);
        email = newEmail;
    }

    public void updatePhoneNumber(String newPhoneNumber) {
        CustomerDAO.updateCustomerField(id, "phone_number", newPhoneNumber);
        phoneNumber = newPhoneNumber;
    }

    public void updateName(String newName) {
        CustomerDAO.updateCustomerField(id, "first_name", newName);
        firstName = newName;
    }

    public void updateLastName(String newLastName) {
        CustomerDAO.updateCustomerField(id, "last_name", newLastName);
        lastName = newLastName;
    }

    public void updatePassword(String newPassword) {
        UserDAO.updateUserPassword(id, newPassword);
        setPassword(newPassword);
    }

    public void newTicket(SupportTicket ticket) {
        CustomerDAO.addSupportTicket(id, ticket);
        tickets = null;
    }
}
