package ir.ac.kntu;

import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Address;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.util.Printer;

public class AddAddressPage extends ActionPage {
    private Customer customer;
    private String addressTitle;
    private String state;
    private String city;
    private String description;

    private final int STEP_COUNT = 4;
    private final int ADDRESS_TITLE_LENGTH = 30;
    private final int STATE_LENGTH = 30;
    private final int CITY_LENGTH = 30;
    private final int DESCRIPTION_LENGTH = 30;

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
            default -> {
            }
        }
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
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

    public void handleAddressTitle(String input) {
        if (input.isEmpty()) {
            Printer.printError("The address title can't empty");
            return;
        }
        if (input.length() > ADDRESS_TITLE_LENGTH) {
            Printer.printError("The address title is long. Maximum " + ADDRESS_TITLE_LENGTH + " characters.");
            return;
        }

        addressTitle = input;
        nextStep();
    }

    public void handleState(String input) {
        if (input.isEmpty()) {
            Printer.printError("The state name can't empty");
            return;
        }
        if (input.length() > STATE_LENGTH) {
            Printer.printError("The state name is long. Maximum " + STATE_LENGTH + " characters.");
            return;
        }

        state = input;
        nextStep();
    }

    public void handleCity(String input) {
        if (input.isEmpty()) {
            Printer.printError("The city name can't empty");
            return;
        }
        if (input.length() > CITY_LENGTH) {
            Printer.printError("The state name is long. Maximum " + CITY_LENGTH + " characters.");
            return;
        }

        city = input;
        nextStep();
    }

    public void handleDescription(String input) {
        if (input.length() > DESCRIPTION_LENGTH) {
            Printer.printError("The description is long. Maximum " + DESCRIPTION_LENGTH + " characters.");
            return;
        }

        description = input;
        nextStep();
    }

    @Override
    public boolean onComplete() {
        Address address = new Address(-1, customer.getId(), addressTitle, state, city, description);

        if (customer.getAddresses().contains(address)) {
            Printer.printError("This address already exist");
            return false;
        }

        customer.addAddress(address);
        return true;

    }

    @Override
    public void nextPage() {
        stopRunning();
    }
}
