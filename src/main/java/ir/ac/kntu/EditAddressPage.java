package ir.ac.kntu;

public class EditAddressPage extends ActionPage {
    private Customer customer;
    private Address address;
    private String addressTitle;
    private String state;
    private String city;
    private String description;

    private int STEP_COUNT = 4;

    public EditAddressPage(Customer customer, Address address) {
        this.customer = customer;
        this.address = address;
    }

    @Override
    public String getMessage() {
        return "If you want to leave a field unchanged, just press Enter." +
                "\nIf you want to clear a field value, first press a space and then Enter.";
    }

    @Override
    public String getPageTitle() {
        return "Edit address";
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
