package ir.ac.kntu;

import java.util.List;

import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Manager;
import ir.ac.kntu.models.SellerSummary;
import ir.ac.kntu.util.Printer;

public class SearchSellerPage extends ActionPage {
    private Manager manager;
    private String storeId;
    private SellerSummary selectedSummary;

    private List<SellerSummary> sellerSummaries;

    private final int STEP_COUNT = 1;

    public SearchSellerPage(Manager manager, List<SellerSummary> sellerSummaries) {
        this.manager = manager;
        this.sellerSummaries = sellerSummaries;
    }

    @Override
    public String getPageTitle() {
        return "Search seller";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Please enter store code: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> {
                storeId = input;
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
        for (SellerSummary sellerSummary : sellerSummaries) {
            if (sellerSummary.getSeller().getStoreId().equals(storeId)) {
                selectedSummary = sellerSummary;
                return true;
            }
        }

        Printer.printError("This store id doesn't exist");
        return false;
    }

    @Override
    public void nextPage() {
        new SellerSummaryDetailPage(manager, selectedSummary).handle();
    }
}
