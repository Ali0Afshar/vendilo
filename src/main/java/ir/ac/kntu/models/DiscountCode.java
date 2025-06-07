package ir.ac.kntu.models;

import java.util.List;

import ir.ac.kntu.database.DiscountCodeDAO;

public abstract class DiscountCode {
    private int id;
    private String code;
    private int count;
    private boolean isGlobal;
    private boolean isUnlimited;

    private List<Integer> eligiblesCustomers;

    public DiscountCode(String code, int count, boolean isGlobal, boolean isUnlimited, List<Integer> eligiblesCustomers) {
        this.code = code;
        this.count = count;
        this.isGlobal = isGlobal;
        this.isUnlimited = isUnlimited;
        this.eligiblesCustomers = eligiblesCustomers;
    }

    public boolean isEligible(int customerId) {
        return isGlobal || (eligiblesCustomers.contains(customerId));
    }

    public boolean isAvailable() {
        return isUnlimited || count > 0;
    }

    public double applyDiscount(int customerId, double amount) throws IllegalArgumentException {
        if (!isEligible(customerId)) {
            throw new IllegalArgumentException("The customer does not have access to this code");
        }

        if (!isAvailable()) {
            throw new IllegalArgumentException("This code is no longer usable.");
        }

        double discountedAmount = calculateAmount(amount);

        if (!isUnlimited) {
            reduceDiscountCount();
        }

        return discountedAmount;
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
}
