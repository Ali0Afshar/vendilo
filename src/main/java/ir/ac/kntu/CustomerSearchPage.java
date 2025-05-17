package ir.ac.kntu;

public class CustomerSearchPage extends ActionPage {
    private final int STEP_COUNT = 5;

    @Override
    public String getPageTitle() {
        return "Search";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> {
                Printer.typeLine(
                        "Please enter the filter for searching products. You can filter by product type, name, and price range.\n" +
                                "If you don't want to filter by a specific filter, just press Enter to skip it.\n" +
                                "Use 'esc' to return to the previous page.");
                nextStep();
            }
            case 1 -> Printer.typeText("Enter product type (Book, Laptop, Mobile): ");
            case 2 -> Printer.typeText("Enter product name: ");
            case 3 -> Printer.typeText("Enter starting price: ");
            case 4 -> Printer.typeText("Enter ending price: ");
            default -> {}
        }
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public void nextPage() {
        new ShowSearchResultPage().handle();
    }

}
