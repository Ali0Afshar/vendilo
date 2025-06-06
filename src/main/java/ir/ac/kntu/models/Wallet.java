package ir.ac.kntu.models;

import java.time.Instant;
import java.util.List;

import ir.ac.kntu.database.HelperCustomerDAO;
import ir.ac.kntu.database.UserDAO;

public class Wallet {
    private int id;
    private int userId;
    private double balance = -1;

    private List<Transaction> transactions;

    public Wallet(int id, int userId) {
        this.id = id;
        this.userId = userId;
    }

    public Wallet(int id, int userId, double balance) {
        this.id = id;
        this.userId = userId;
        this.balance = balance;
    }

    public double getBalance() {
        if (balance == -1) {
            balance = UserDAO.getWalletBalance(userId);
        }

        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public int getId() {
        return id;
    }

    public List<Transaction> getTransactions() {
        if (transactions == null) {
            transactions = UserDAO.getTransactions(id);
        }

        return transactions;
    }

    public void reduceAmount(double amount) {
        UserDAO.reduceAmountFromWallet(id, amount);
        balance = -1;
    }

    public void addTransaction(double amount) {
        UserDAO.addTransaction(id, amount);
        transactions = null;
    }

    public List<Transaction> filterTransactions(Instant start, Instant end) {
        return UserDAO.getTransactionsBetweenDates(id, start, end);
    }

    public void increaseBalance(double amount) {
        HelperCustomerDAO.increaseWalletBalance(getId(), amount);
        setBalance(-1);
    }
}
