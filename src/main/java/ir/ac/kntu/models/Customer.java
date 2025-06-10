package ir.ac.kntu.models;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ir.ac.kntu.database.CustomerDAO;
import ir.ac.kntu.database.DiscountCodeDAO;
import ir.ac.kntu.database.HelperCustomerDAO;
import ir.ac.kntu.database.NotificationDAO;
import ir.ac.kntu.database.SellerDAO;
import ir.ac.kntu.database.UserDAO;
import ir.ac.kntu.database.VendiloPlusDAO;
import ir.ac.kntu.enums.SubscriptionPlan;
import ir.ac.kntu.util.Calendar;

public class Customer extends User {
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;

    private ShoppingCart shoppingCart;
    private Wallet wallet;
    private VendiloPlus subscription;

    private List<Address> addresses;
    private List<Order> orders;
    private List<SupportTicket> tickets;

    public Customer(int id, String firstName, String lastName, String email, String phoneNumber, String password) {
        super(id, password);
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;

        shoppingCart = new ShoppingCart(id);
        wallet = UserDAO.createWalletIfNotExists(id);
        subscription = VendiloPlusDAO.getSubscriptionById(id);
    }

    public List<Notification> getNotifications() {
        return NotificationDAO.getAllByCustomer(getId());
    }

    public boolean isSubscription() {
        return subscription != null && subscription.isActive();
    }

    public VendiloPlus getSubscription() {
        return subscription;
    }

    public Wallet getWallet() {
        return wallet;
    }

    public List<Address> getAddresses() {
        if (addresses == null) {
            addresses = CustomerDAO.getAddresses(getId());
        }

        return addresses;
    }

    public List<DiscountCode> getDiscountCodes() {
        return DiscountCodeDAO.getDiscountCodeByCustomerId(getId());
    }

    public List<Order> getOrders() {
        if (orders == null) {
            orders = CustomerDAO.getOrdersByCustomerId(getId());
        }

        return orders;
    }

    public List<SupportTicket> getTickets() {
        if (tickets == null) {
            tickets = HelperCustomerDAO.getTicketsByCustomerId(getId());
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
        double totalAmount = shoppingCart.getTotalPrice(isSubscription()) + shoppingCart.getShippingCost(address, isSubscription());
        wallet.reduceAmount(totalAmount);

        CustomerDAO.addOrder(this, address);
        double amount = -1 * totalAmount;
        wallet.addTransaction(amount);

        for (Product product : shoppingCart.getProducts()) {
            int productId = product.getId();
            int productCount = CustomerDAO.getProductCountInShoppingCart(getId(), productId);
            CustomerDAO.reduceProductCount(productId, productCount);
        }

        sellerBuy();

        shoppingCart.clear();
        orders = null;
    }

    private void sellerBuy() {
        Map<Integer, Double> sellersAmount = new HashMap<>();
        for (Product product : shoppingCart.getProducts()) {
            int sellerId = product.getSellerId();
            double currentSellerAmount = product.getPrice()
                    * CustomerDAO.getProductCountInShoppingCart(getId(), product.getId());

            if (sellersAmount.containsKey(sellerId)) {
                currentSellerAmount += sellersAmount.get(sellerId);
            }

            sellersAmount.put(sellerId, currentSellerAmount);
        }

        for (int sellerId : sellersAmount.keySet()) {
            Seller seller = SellerDAO.getSellerById(sellerId);
            double amount = sellersAmount.get(sellerId) * seller.getSellerShare();
            seller.getWallet().addTransaction(amount);
            seller.getWallet().increaseBalance(amount);
        }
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
        HelperCustomerDAO.updateCustomerField(getId(), "email", newEmail);
        email = newEmail;
    }

    public void updatePhoneNumber(String newPhoneNumber) {
        HelperCustomerDAO.updateCustomerField(getId(), "phone_number", newPhoneNumber);
        phoneNumber = newPhoneNumber;
    }

    public void updateName(String newName) {
        HelperCustomerDAO.updateCustomerField(getId(), "first_name", newName);
        firstName = newName;
    }

    public void updateLastName(String newLastName) {
        HelperCustomerDAO.updateCustomerField(getId(), "last_name", newLastName);
        lastName = newLastName;
    }

    public void updatePassword(String newPassword) {
        UserDAO.updateUserPassword(getId(), newPassword);
        setPassword(newPassword);
    }

    public void newTicket(SupportTicket ticket) {
        HelperCustomerDAO.addSupportTicket(getId(), ticket);
        tickets = null;
    }

    public void buySubscription(SubscriptionPlan plan) {
        wallet.reduceAmount(plan.getPrice());

        subscription = new VendiloPlus(Calendar.now(), plan);
        VendiloPlusDAO.addOrUpdateVendiloPlus(getId(), subscription);

        wallet.addTransaction(plan.getPrice());
    }

    public int countUnreadNotifications() {
        return NotificationDAO.countUnread(getId());
    }

    public boolean hasRestockRequest(int productId) {
        return NotificationDAO.hasRestockRequest(getId(), productId);
    }

    public void addRestockNotification(int productId) {
        NotificationDAO.addRestockNotification(getId(), productId);
    }
}
