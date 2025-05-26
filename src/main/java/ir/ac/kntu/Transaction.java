package ir.ac.kntu;

import java.time.Instant;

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
    
}
