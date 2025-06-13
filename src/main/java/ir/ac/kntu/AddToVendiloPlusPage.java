package ir.ac.kntu;

import ir.ac.kntu.enums.SubscriptionPlan;
import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.CustomerSummary;
import ir.ac.kntu.models.Manager;
import ir.ac.kntu.models.VendiloPlus;
import ir.ac.kntu.util.Calendar;
import ir.ac.kntu.util.Printer;

public class AddToVendiloPlusPage extends ActionPage {
    private Manager manager;
    private CustomerSummary summary;
    private SubscriptionPlan plan;

    private final int STEP_COUNT = 1;

    public AddToVendiloPlusPage(Manager manager, CustomerSummary summary) {
        this.manager = manager;
        this.summary = summary;
    }

    @Override
    public String getPageTitle() {
        return "Add to vendilo plus";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter Subscription plan (1. one month, 2. three months, 3. one year): ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> {
                int planIndex;
                
                try {
                    planIndex = Integer.parseInt(input);
                } catch (Exception e) {
                    Printer.printError("Invalid input. just number allowed");
                    return;
                }

                switch (planIndex) {
                    case 1 -> plan = SubscriptionPlan.ONE_MONTH;
                    case 2 -> plan = SubscriptionPlan.THREE_MONTHS;
                    case 3 -> plan = SubscriptionPlan.ONE_YEAR;
                    default -> {
                        Printer.printError("Invalid number");
                        return;
                    }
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
        VendiloPlus vendiloPlus = new VendiloPlus(Calendar.now(), plan);
        manager.addToVendiloPlus(summary.getUserId(), vendiloPlus);
        summary.setVendiloPlus(vendiloPlus);
        Printer.printColored("Customer successfully added to vendilo plus", TextColor.GREEN);
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }

}
