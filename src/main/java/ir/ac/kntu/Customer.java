package ir.ac.kntu;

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
            addresses = CustomerDAO.getAddresses(id);
        }

        return addresses;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public List<SupportTicket> getTickets() {
        return tickets;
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
        wallet.clear();
        System.out.println(wallet.geTransactions());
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
}
