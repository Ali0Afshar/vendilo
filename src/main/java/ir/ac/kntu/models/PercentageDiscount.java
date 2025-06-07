package ir.ac.kntu.models;

import java.util.List;

public class PercentageDiscount extends DiscountCode {
    private double discountPercentage;

    public PercentageDiscount(String code, int count, boolean isGlobal, boolean isUnlimited,
            List<Integer> eligiblesCustomers, double discountPercentage) {
        super(code, count, isGlobal, isUnlimited, eligiblesCustomers);
        setDiscountPercentage(discountPercentage);
    }

    public double getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(double discountPercentage) {
        if (discountPercentage < 0 || discountPercentage > 100) {
            throw new IllegalArgumentException("Discount must be between 0 and 100");
        }

        this.discountPercentage = discountPercentage;
    }

    @Override
    public double calculateAmount(double amount) {
        return amount - (amount * discountPercentage / 100);
    }

    @Override
    public String display() {
        return super.display() +
                "\nAmount: " + discountPercentage + " percent";
    }

    @Override
    public String getDetail() {
        return super.getDetail() +
        "\nAmount: " + discountPercentage + " percent";
    }
}
