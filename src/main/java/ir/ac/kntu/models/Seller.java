package ir.ac.kntu.models;

import java.security.SecureRandom;
import java.util.List;
import java.util.Random;

import ir.ac.kntu.database.ProductDAO;
import ir.ac.kntu.database.SellerDAO;
import ir.ac.kntu.database.UserDAO;
import ir.ac.kntu.enums.SellerStatus;

public class Seller extends User {
    private String firstName;
    private String lastName;
    private String storeTitle;
    private String nationalCode;
    private String phoneNumber;
    private String state;
    private String storeId;
    private SellerStatus status;
    private String rejectedReason;

    private Wallet wallet;

    private List<Product> products;

    private final double SELLER_SHARE = 0.9;

    public Seller(int id, String password, String firstName, String lastName, String storeTitle, String nationalCode,
            String phoneNumber, String state, SellerStatus status) {
        super(id, password);
        this.firstName = firstName;
        this.lastName = lastName;
        this.storeTitle = storeTitle;
        this.nationalCode = nationalCode;
        this.phoneNumber = phoneNumber;
        this.state = state;
        this.status = status;
        storeId = generateStoreId();
    }

    public Seller(int id, String password, String firstName, String lastName, String storeTitle, String nationalCode,
            String phoneNumber, String state, String storeId, SellerStatus status, String rejectedReason) {
        super(id, password);
        this.firstName = firstName;
        this.lastName = lastName;
        this.storeTitle = storeTitle;
        this.nationalCode = nationalCode;
        this.phoneNumber = phoneNumber;
        this.state = state;
        this.storeId = storeId;
        this.status = status;
        this.rejectedReason = rejectedReason;
    }

    public Seller(int id, String password, String firstName, String lastName, String storeTitle, String nationalCode,
            String phoneNumber, String state, String storeId) {
        super(id, password);
        this.firstName = firstName;
        this.lastName = lastName;
        this.storeTitle = storeTitle;
        this.nationalCode = nationalCode;
        this.phoneNumber = phoneNumber;
        this.state = state;
        this.storeId = storeId;
        this.status = SellerStatus.REGISTERED;
    }

    public double getSellerShare() {
        return SELLER_SHARE;
    }

    public static String generateStoreId() {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        int idLength = 6;
        Random random = new SecureRandom();
        String storeId;

        do {
            StringBuilder storeIdBuilder = new StringBuilder(idLength);

            for (int i = 0; i < idLength; i++) {
                storeIdBuilder.append(characters.charAt(random.nextInt(characters.length())));
            }

            storeId = storeIdBuilder.toString();
        } while (SellerDAO.isExistStoreId(storeId));

        return storeId;
    }

    public List<Product> getProducts() {
        if (products == null) {
            products = ProductDAO.getProductsBySellerId(getId());
        }

        return products;
    }

    public List<Order> getOrders() {
        return SellerDAO.getOrdersBySellerId(getId());
    }

    public Wallet getWallet() {
        if (wallet == null) {
            wallet = UserDAO.createWalletIfNotExists(getId());
        }

        return wallet;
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

    public String getStoreTitle() {
        return storeTitle;
    }

    public void setStoreTitle(String storeTitle) {
        this.storeTitle = storeTitle;
    }

    public String getNationalCode() {
        return nationalCode;
    }

    public void setNationalCode(String nationalCode) {
        this.nationalCode = nationalCode;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getStoreId() {
        return storeId;
    }

    public void setStoreId(String storeId) {
        this.storeId = storeId;
    }

    public SellerStatus getStatus() {
        return status;
    }

    public void setStatus(SellerStatus status) {
        this.status = status;
    }

    public String getRejectedReason() {
        if (rejectedReason == null) {
            rejectedReason = SellerDAO.getRejectedReasonById(getId());
        }

        return rejectedReason;
    }

    public void setRejectedReason(String rejectedReason) {
        this.rejectedReason = rejectedReason;
    }

    public void updateSeller() {
        SellerDAO.updateSellerByObject(this);
    }

    public boolean addProduct(Product product) {
        boolean result = ProductDAO.insertProduct(product);
        products = null;
        return result;
    }

    @Override
    public String display() {
        return "Role: Seller" + 
                "\nName: " + firstName + " " + lastName +
                "\nStore title: " + storeTitle + " | " +
                "Store code: " + storeId;
    }

    @Override
    public String getDetails() {
        String details = "Name: " + firstName + " " + lastName +
                "\nStore title: " + storeTitle + " | " +
                "Store code: " + storeId +
                "\nNational code: " + nationalCode +
                "\nPhone number: " + phoneNumber +
                "\nState: " + state +
                "\nStatus: " + status.name().toLowerCase();

        if (status.equals(SellerStatus.REJECTED)) {
            details += "\nRejected reason: " + rejectedReason;
        }

        return details;
    }

    public void update() {
        SellerDAO.updateSeller(this);
    }
}
