package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.Address;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.util.Printer;

public class ChoiceAddressPage extends MenuPage {
    private Customer customer;
    private int index = 0;

    private List<Address> addresses;
    private List<String> options = new ArrayList<>();

    private final int MAX_ADDRESS_COUNT_DISPLAY = 5;

    public ChoiceAddressPage(Customer customer) {
        this.customer = customer;
        addresses = customer.getAddresses();
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Address";
        String message = "Choice Option";
        String description;

        if (addresses.size() == 0) {
            description = "You have no address";
            Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
            return;
        }

        Printer.printMenu(title, options.toArray(new String[0]), message);

    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Add address" -> {
                new AddAddressPage(customer).handle();
                addresses = customer.getAddresses();
                fillOptions();
            }
            case "Previous" -> {
                index -= MAX_ADDRESS_COUNT_DISPLAY;
                fillOptions();
            }
            case "Next" -> {
                index += MAX_ADDRESS_COUNT_DISPLAY;
                fillOptions();
            }
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {
                new ShoppingPage(customer, addresses.get(index + optionIndex)).handle();
            }
        }
    }

    private void fillOptions() {
        options.clear();

        if (addresses.size() == 0) {
            options.add("Add address");
            options.add("Back");
            options.add("Exit");
            return;
        }

        for (int i = index; i < addresses.size() && i < index + MAX_ADDRESS_COUNT_DISPLAY; i++) {
            options.add(addresses.get(i).displayAddress());
        }

        options.add("Add address");

        if (index > 0) {
            options.add("Previous");
        }
        if (index + MAX_ADDRESS_COUNT_DISPLAY < addresses.size()) {
            options.add("Next");
        }

        options.add("Back");
        options.add("Exit");
    }
}
