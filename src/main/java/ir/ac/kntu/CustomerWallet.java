package ir.ac.kntu;

public class CustomerWallet extends Wallet{
    public CustomerWallet(int id, int userId) {
        super(id, userId);
    }

    public CustomerWallet(int id, int userId, double balance) {
        super(id, userId, balance);
    }
}
