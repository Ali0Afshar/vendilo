package ir.ac.kntu;

import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.util.Printer;

public class WalletRechargePage extends ActionPage {
    private Customer customer;
    private double amount;
    private final int STEP_COUNT = 1;

    public WalletRechargePage(Customer customer) {
        this.customer = customer;
    }

    @Override
    public String getPageTitle() {
        return "Wallet Recharge";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter the amount you want to top up your wallet: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> {
                amount = getDoubleAmount(input);
                if (amount != -1) {
                    nextStep();
                }
            }
            default -> {
            }
        }
    }

    private double getDoubleAmount(String stringAmount) {
        double amount;

        try {
            amount = Double.parseDouble(stringAmount);
        } catch (Exception e) {
            Printer.printError("Entered amount should be a number");
            return -1;
        }

        if (amount <= 0) {
            Printer.printError("Entered amount should be bigger than zero");
            return -1;
        }

        return amount;
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public boolean onComplete() {
        customer.getWallet().increaseBalance(amount);
        Printer.printColored("Wallet recharge was successful.", TextColor.GREEN);
        customer.getWallet().addTransaction(amount);
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }
}
