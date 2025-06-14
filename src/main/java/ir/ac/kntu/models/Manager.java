package ir.ac.kntu.models;

import java.util.List;

import ir.ac.kntu.database.DiscountCodeDAO;
import ir.ac.kntu.database.ManagerDAO;
import ir.ac.kntu.database.VendiloPlusDAO;

public class Manager extends User {
    private String username;
    private Integer createdBy;

    public Manager(int id, String password, String username, int createdBy, boolean isBlocked) {
        super(id, password, isBlocked);
        this.username = username;
        this.createdBy = createdBy;
    }

    public boolean addToDatabase() {
        return ManagerDAO.addManager(this);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Integer getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Integer createdBy) {
        this.createdBy = createdBy;
    }

    public List<User> getUsers() {
        return ManagerDAO.getAllUsers();
    }

    public List<User> getFilteredUsers(List<String> type, String username) {
        return ManagerDAO.getFilteredUsers(type, username);
    }

    @Override
    public String display() {
        return "Role: Manager" +
                "\nUsername: " + username;
    }

    @Override
    public String getDetails() {
        return "Username: " + username +
                "\nPassword: " + getPassword();
    }

    public void update() {
        ManagerDAO.updateManager(this);
    }


    public boolean isManagerAbove(int managerId) {
        Integer createdBy = ManagerDAO.getCreatorOfManager(managerId);
    
        while (createdBy != null) {
            if (createdBy == getId()) {
                return true;
            }
            createdBy = ManagerDAO.getCreatorOfManager(createdBy);
        }
    
        return false;
    }

    public List<CustomerSummary> getCustomerSummaries() {
        return ManagerDAO.getCustomerSummaries();
    }

    public List<SellerSummary> getSellerSummaries() {
        return ManagerDAO.getSellerSummaries();
    }

    public void addToVendiloPlus(int customerId, VendiloPlus vendiloPlus) {
        VendiloPlusDAO.addOrUpdateVendiloPlus(customerId, vendiloPlus);
    }

    public int addNewDiscountCode(DiscountCode discountCode) {
        return DiscountCodeDAO.insertDiscountCode(discountCode);
    }

    public void rewardToSeller(Seller seller, double rewardAmount) {
        seller.getWallet().increaseBalance(rewardAmount);
        seller.getWallet().addTransaction(rewardAmount);
    }

    public int addManagerMessage(ManagerMessage message) {
        return ManagerDAO.insertManagerMessage(message);
    }
}
