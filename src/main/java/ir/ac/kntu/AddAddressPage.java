package ir.ac.kntu;

public class AddAddressPage extends ActionPage {
    private Customer customer;

    private final int STEP_COUNT = 4;

    public AddAddressPage(Customer customer) {
        this.customer = customer;
    }

    @Override
    public String getPageTitle() {
        return "Add address";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter address title, e.g. home, work, etc: ");
            case 1 -> Printer.typeText("Enter state: ");
            case 2 -> Printer.typeText("Enter city: ");
            case 3 -> Printer.typeText("Enter description: ");
            default -> {}
        }
    }
    
    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    } 
}
