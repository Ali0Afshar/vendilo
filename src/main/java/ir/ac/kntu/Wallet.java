package ir.ac.kntu;

public abstract class Wallet {
    private int userId;
    private double balance = 10000;

    public Wallet(int userId) {
        this.userId = userId;
    }

    public double getBalance() {
        return balance;
    }

    public void reduceAmount(double amount) {
        balance -= amount;
    }
}
