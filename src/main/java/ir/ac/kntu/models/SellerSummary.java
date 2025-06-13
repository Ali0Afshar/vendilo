package ir.ac.kntu.models;

public class SellerSummary {
    private Seller seller;
    private double totalAmount;

    public SellerSummary(Seller seller, double totalAmount) {
        this.seller = seller;
        this.totalAmount = totalAmount;
    }

    public Seller getSeller() {
        return seller;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String display() {
        return "Store id: " + seller.getStoreId() + " -> " + "Total sales amount last month: " + totalAmount;
    }

    public String getDetails() {
        return seller.getDetails() +
                "\nTotal sales amount last month: " + totalAmount;
    }
}
