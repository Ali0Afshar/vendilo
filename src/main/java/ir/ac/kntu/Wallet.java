package ir.ac.kntu;

public abstract class Wallet {
    private int userId;
    private double balance = 0;

    public Wallet(int userId) {
        this.userId = userId;
    }

    public double getBalance() {
        return balance;
    }
}
