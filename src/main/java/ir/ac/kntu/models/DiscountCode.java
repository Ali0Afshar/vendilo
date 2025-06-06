package ir.ac.kntu.models;

import java.util.List;

public abstract class DiscountCode {
    private int id;
    private String code;
    private int count;
    private boolean isGlobal;

    private List<Integer> eligiblesCustomers;

    public DiscountCode(String code, int count, boolean isGlobal, List<Integer> eligiblesCustomers) {
        this.code = code;
        this.count = count;
        this.isGlobal = isGlobal;
        this.eligiblesCustomers = eligiblesCustomers;
    }

    public boolean isEligible(int customerId) {
        return isGlobal || (eligiblesCustomers.contains(customerId));
    }

    public abstract double calculateAmount(double amount);
}
