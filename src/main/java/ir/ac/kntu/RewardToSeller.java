package ir.ac.kntu;

import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Manager;
import ir.ac.kntu.models.SellerSummary;
import ir.ac.kntu.util.Printer;

public class RewardToSeller extends ActionPage {
    private Manager manager;
    private SellerSummary summary;
    private double rewardAmount;

    private final int STEP_COUNT = 1;

    public RewardToSeller(Manager manager, SellerSummary summary) {
        this.manager = manager;
        this.summary = summary;
    }

    @Override
    public String getPageTitle() {
        return "Reward to seller";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Please enter reward amount: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> {
                try {
                    rewardAmount = Double.parseDouble(input);

                    if (rewardAmount <= 0) {
                        Printer.printError("The reward amount must be greater than 0.");
                        return;
                    }
                } catch (Exception e) {
                    Printer.printError("Invalid input");
                }

                nextStep();
            }
            default -> {}
        }
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public boolean onComplete() {
        manager.rewardToSeller(summary.getSeller(), rewardAmount);
        summary.setTotalAmount(summary.getTotalAmount() + rewardAmount);
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }
}
