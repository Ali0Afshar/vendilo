package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.Address;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.util.Printer;

public class CustomerAddressesPage extends MenuPage {
    private Customer customer;
    private int index = 0;

    private List<Address> addresses;
    private List<String> options = new ArrayList<>();

    private final int MAX_ADDRESSES_COUNT_DISPLAY = 5;

    public CustomerAddressesPage(Customer customer) {
        this.customer = customer;
        addresses = customer.getAddresses();
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Addresses";
        String message = "Choice Option";

        if (addresses.size() == 0) {
            String description;
            description = "You have no address.";
            Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
        } else {
            Printer.printMenu(title, options.toArray(new String[0]), message);
        }
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Add address" -> {
                new AddAddressPage(customer).handle();
                addresses = customer.getAddresses();
            }
            case "Previous" -> index -= MAX_ADDRESSES_COUNT_DISPLAY;
            case "Next" -> index += MAX_ADDRESSES_COUNT_DISPLAY;
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {
                Address selectedAddress = addresses.get(index + optionIndex);
                new AddressDetailPage(customer, selectedAddress).handle();
                addresses = customer.getAddresses();
            }
        }

        fillOptions();
    }

    private void fillOptions() {
        options.clear();

        for (int i = index; i < addresses.size() && i < index + MAX_ADDRESSES_COUNT_DISPLAY; i++) {
            options.add(addresses.get(i).displayAddress());
        }

        options.add("Add address");

        if (index > 0) {
            options.add("Previous");
        }
        if (index + MAX_ADDRESSES_COUNT_DISPLAY < addresses.size()) {
            options.add("Next");
        }

        options.add("Back");
        options.add("Exit");
    }
}
