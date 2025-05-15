package ir.ac.kntu;

import java.time.Instant;

import ir.ac.kntu.util.Calendar;

public class Transaction {
    private int id;
    private int userId;
    private double amount;
    private Instant createAt;
    
    public Transaction(int userId, double amount) {
        this.userId = userId;
        this.amount = amount;
        createAt = Calendar.now();
    }
    
}
