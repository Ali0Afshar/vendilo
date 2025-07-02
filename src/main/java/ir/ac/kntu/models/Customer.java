package ir.ac.kntu.models;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ir.ac.kntu.database.*;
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
    private List<SupportTicket> tickets;

    public Customer(int id, String firstName, String lastName, String email,
            String phoneNumber, String password, boolean isBlocked) {
        super(id, password, isBlocked);
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;

        shoppingCart = new ShoppingCart(id);
    }

    public List<Notification> getNotifications() {
        return NotificationDAO.getAllByCustomer(getId());
    }

    public boolean isSubscription() {
        return getSubscription() != null && getSubscription().isActive();
    }

    public VendiloPlus getSubscription() {
        if (subscription == null) {
            subscription = VendiloPlusDAO.getSubscriptionById(getId());
        }

        return subscription;
    }

    public Wallet getWallet() {
        if (wallet == null) {
            wallet = UserDAO.createWalletIfNotExists(getId());
        }

        return wallet;
    }

    public List<Address> getAddresses() {
        if (addresses == null) {
            addresses = AddressDAO.getAddresses(getId());
        }

        return addresses;
    }

    public List<DiscountCode> getDiscountCodes() {
        return DiscountCodeDAO.getDiscountCodeByCustomerId(getId());
    }

    public List<Order> getOrders() {
        return OrderDAO.getOrdersByCustomerId(getId());
    }

    public List<SupportTicket> getTickets() {
        if (tickets == null) {
            tickets = SupportTicketDAO.getTicketsByCustomerId(getId());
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
        getWallet().reduceAmount(totalAmount);

        OrderDAO.addOrder(this, address);
        double amount = -1 * totalAmount;
        getWallet().addTransaction(amount);

        for (Product product : shoppingCart.getProducts()) {
            int productId = product.getId();
            int productCount = ShoppingCartDAO.getProductCountInShoppingCart(getId(), productId);
            ProductDAO.reduceProductCount(productId, productCount);
        }

        sellerBuy();

        shoppingCart.clear();
    }

    private void sellerBuy() {
        Map<Integer, Double> sellersAmount = new HashMap<>();
        for (Product product : shoppingCart.getProducts()) {
            int sellerId = product.getSellerId();
            double currentSellerAmount = product.getPrice()
                    * ShoppingCartDAO.getProductCountInShoppingCart(getId(), product.getId());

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
        AddressDAO.addAddress(address);

        addresses = null;
    }

    public void deleteAddress(int addressId) {
        AddressDAO.deleteAddress(addressId);
        addresses = null;
    }

    public void updateAddress(int addressId, Address address) {
        AddressDAO.updateAddress(addressId, address);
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

    @Override
    public String display() {
        return "Role: Customer" +
                "\nEmail: " + email;
    }

    @Override
    public String getDetails() {
        String details = "First name: " + firstName +
                "\nLast name: " + lastName +
                "\nEmail: " + email +
                "\nPhone number: " + phoneNumber +
                "\nPassword: " + getPassword();

        if (isSubscription()) {
            details += "\n" + subscription.display();
        }
        return details;
    }

    public void updateEmail(String newEmail) {
        CustomerDAO.updateCustomerField(getId(), "email", newEmail);
        email = newEmail;
    }

    public void updatePhoneNumber(String newPhoneNumber) {
        CustomerDAO.updateCustomerField(getId(), "phone_number", newPhoneNumber);
        phoneNumber = newPhoneNumber;
    }

    public void updateName(String newName) {
        CustomerDAO.updateCustomerField(getId(), "first_name", newName);
        firstName = newName;
    }

    public void updateLastName(String newLastName) {
        CustomerDAO.updateCustomerField(getId(), "last_name", newLastName);
        lastName = newLastName;
    }

    public void updatePassword(String newPassword) {
        UserDAO.updateUserPassword(getId(), newPassword);
        setPassword(newPassword);
    }

    public void update() {
        CustomerDAO.updateCustomer(this);
    }

    public void newTicket(SupportTicket ticket) {
        SupportTicketDAO.addSupportTicket(getId(), ticket);
        tickets = null;
    }

    public void buySubscription(SubscriptionPlan plan) {
        getWallet().reduceAmount(plan.getPrice());

        subscription = new VendiloPlus(Calendar.now(), plan);
        VendiloPlusDAO.addOrUpdateVendiloPlus(getId(), subscription);

        getWallet().addTransaction(plan.getPrice());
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

    public boolean hasCustomerRated(int productId) {
        return CustomerDAO.hasCustomerRated(getId(), productId);
    }
}
