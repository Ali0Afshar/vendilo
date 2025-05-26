package ir.ac.kntu;

import ir.ac.kntu.database.CustomerDAO;

public class CustomerWallet extends Wallet{
    public CustomerWallet(int id, int userId) {
        super(id, userId);
    }

    public CustomerWallet(int id, int userId, double balance) {
        super(id, userId, balance);
    }

    public void increaseBalance(double amount) {
        CustomerDAO.increaseWalletBalance(getId(), amount);
        setBalance(-1);
    }
}
