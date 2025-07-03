package ir.ac.kntu.models;

import java.util.List;

import ir.ac.kntu.enums.DiscountCodeType;

public class FixAmountDiscount extends DiscountCode {
    private double discountAmount;

    public FixAmountDiscount(int id, String code, int count, boolean isGlobal, boolean isUnlimited,
            List<Integer> eligiblesCustomers, double discountAmount) {
        super(id, DiscountCodeType.FIXED_AMOUNT, code, count, isGlobal, isUnlimited, eligiblesCustomers);
        setDiscountAmount(discountAmount);
    }

    public void setDiscountAmount(double discountAmount) {
        if (discountAmount < 0) {
            throw new IllegalArgumentException("Discount must be positive");
        }

        this.discountAmount = discountAmount;
    }

    @Override
    public double getAmount() {
        return discountAmount;
    }

    @Override
    public double calculateAmount(double amount) throws IllegalArgumentException {
        if (amount < discountAmount * 10) {
            throw new IllegalArgumentException("The amount must be greater than ten times the discount amount");
        }

        return discountAmount;
    }

    @Override
    public String display() {
        return super.display() +
                "\nAmount: " + discountAmount + " dollars";
    }

    @Override
    public String getDetail() {
        return super.getDetail() +
        "\nAmount: " + discountAmount + " dollars"  ;
    }
}
