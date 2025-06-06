package ir.ac.kntu.models;

import java.time.Instant;

import ir.ac.kntu.util.Calendar;

public class Transaction {
    private int id;
    private int walletId;
    private double amount;
    private Instant createAt;

    public Transaction(int id, int walletId, double amount, Instant createAt) {
        this.id = id;
        this.walletId = walletId;
        this.amount = amount;
        this.createAt = createAt;
    }

    public int getId() {
        return id;
    }

    public int getWalletId() {
        return walletId;
    }

    public String display() {
        String message = "";

        if (amount > 0) {
            message += "Deposit $" + amount;
        } else {
            message += "Withdraw $" + (-1 * amount);
        }

        message += " at " + Calendar.formatReadable(createAt);

        return message;
    }
}
