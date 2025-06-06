package ir.ac.kntu;

import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Seller;
import ir.ac.kntu.util.Printer;

public class WalletWithdrawalPage extends ActionPage {
    private Seller seller;
    private double amount;
    private final int STEP_COUNT = 1;

    public WalletWithdrawalPage(Seller seller) {
        this.seller = seller;
    }

    @Override
    public String getPageTitle() {
        return "Withdraw money";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter the amount you want to withdraw from your wallet: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> {
                try {
                    amount = Double.parseDouble(input);
                } catch (Exception e) {
                    Printer.printError("Entered amount should be a number");
                    return;
                }
                if (amount <= 0) {
                    Printer.printError("Entered amount should be bigger than zero");
                    return;
                }
                if (amount > seller.getWallet().getBalance()) {
                    Printer.printError("The desired amount is more than your wallet balance.");
                    return;
                }

                nextStep();
            }
            default -> {
            }
        }
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public boolean onComplete() {
        seller.getWallet().reduceAmount(amount);
        Printer.printColored("The amount was withdrawn successfully..", TextColor.GREEN);
        seller.getWallet().addTransaction(amount);
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }
}
