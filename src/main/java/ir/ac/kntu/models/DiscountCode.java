package ir.ac.kntu.models;

import java.util.List;

import ir.ac.kntu.database.DiscountCodeDAO;
import ir.ac.kntu.enums.DiscountCodeType;

public abstract class DiscountCode {
    private int id;
    private String code;
    private int count;
    private boolean isGlobal;
    private boolean isUnlimited;
    private DiscountCodeType type;

    private List<Integer> eligiblesCustomers;

    public DiscountCode(int id, DiscountCodeType type, String code, int count, boolean isGlobal,
            boolean isUnlimited, List<Integer> eligiblesCustomers) {
        this.id = id;
        this.type = type;
        this.code = code;
        this.count = count;
        this.isGlobal = isGlobal;
        this.isUnlimited = isUnlimited;
        this.eligiblesCustomers = eligiblesCustomers;
    }

    public DiscountCodeType getType() {
        return type;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public int getCount() {
        return count;
    }

    public boolean isGlobal() {
        return isGlobal;
    }

    public boolean isUnlimited() {
        return isUnlimited;
    }

    public List<Integer> getEligiblesCustomers() {
        return eligiblesCustomers;
    }

    public boolean isEligible(int customerId) {
        return isGlobal || (eligiblesCustomers.contains(customerId));
    }

    public boolean isAvailable() {
        return isUnlimited || count > 0;
    }

    public double applyDiscount(int customerId, double amount) throws IllegalArgumentException {
        try {
            isValid(customerId);
        } catch (IllegalArgumentException e) {
            throw e;
        }

        double discountAmount = calculateAmount(amount);

        if (!isUnlimited) {
            reduceDiscountCount();
        }

        return discountAmount;
    }

    public boolean isValid(int customerId) throws IllegalArgumentException {
        if (!isEligible(customerId)) {
            throw new IllegalArgumentException("You does not have access to this code");
        }

        if (!isAvailable()) {
            throw new IllegalArgumentException("This code is no longer usable.");
        }

        return true;
    }

    public void reduceDiscountCount() {
        count--;
        DiscountCodeDAO.reduceCount(id);
    }

    public String display() {
        return "Code: " + code;
    }

    public String getDetail() {
        String detail = "";

        if (!isUnlimited && count == 0) {
            detail += "This discount code is not available\n";
        }

        detail += "Code: " + code;

        return detail;
    }

    public abstract double calculateAmount(double amount);
    
    public abstract double getAmount();
}
