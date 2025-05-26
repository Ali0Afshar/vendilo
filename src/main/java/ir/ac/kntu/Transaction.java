package ir.ac.kntu;

import java.time.Instant;

public class Transaction {
    private int id;
    private int userId;
    private double amount;
    private Instant createAt;
    
    public Transaction(int id, int userId, double amount, Instant createAt) {
        this.id = id;
        this.userId = userId;
        this.amount = amount;
        this.createAt = createAt;
    }
    
}
