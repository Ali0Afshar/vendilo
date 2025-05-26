package ir.ac.kntu;

import java.util.List;

import ir.ac.kntu.database.UserDAO;

public abstract class Wallet {
    private int userId;
    private double balance = 10000;

    private List<Transaction> transactions;

    public Wallet(int userId) {
        this.userId = userId;
    }

    public double getBalance() {
        return balance;
    }

    public List<Transaction> geTransactions() {
        if (transactions == null) {
            transactions = UserDAO.getTransactions(userId);
        }

        return transactions;
    }

    public void reduceAmount(double amount) {
        balance -= amount;
    }

    public void addTransaction(double amount) {
        UserDAO.addTransaction(userId, amount);
        clear();
    }

    public void clear() {
        transactions = null;
    }
}
