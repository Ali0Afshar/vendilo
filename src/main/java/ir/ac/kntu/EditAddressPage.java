package ir.ac.kntu;

import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Address;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.util.Printer;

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
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> handleAddressTitle(input);
            case 1 -> handleState(input);
            case 2 -> handleCity(input);
            case 3 -> handleDescription(input);
            default -> {
            }
        }
    }

    private void handleAddressTitle(String input) {
        if (input.equals(" ")) {
            Printer.printError("The address title can't empty");
            return;
        }

        if (input.isEmpty()) {
            addressTitle = address.getTitle();
        } else {
            addressTitle = input;
        }

        nextStep();
    }

    private void handleState(String input) {
        if (input.equals(" ")) {
            Printer.printError("The state name can't empty");
            return;
        }

        if (input.isEmpty()) {
            state = address.getState();
        } else {
            state = input;
        }

        nextStep();
    }

    private void handleCity(String input) {
        if (input.equals(" ")) {
            Printer.printError("The city name can't empty");
            return;
        }

        if (input.isEmpty()) {
            city = address.getCity();
        } else {
            city = input;
        }

        nextStep();
    }

    private void handleDescription(String input) {
        if (input.equals(" ")) {
            description = "";
        } else if (input.isEmpty()) {
            description = address.getDescription();
        } else {
            description = input;
        }

        nextStep();
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public boolean onComplete() {
        Address address = new Address(-1, customer.getId(), addressTitle, state, city, description);

        if (customer.getAddresses().contains(address)) {
            Printer.printError("This address already exist");
            return false;
        }

        customer.updateAddress(this.address.getId(), address);
        Printer.printColored("Address successfully updated", TextColor.GREEN);
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }
}
