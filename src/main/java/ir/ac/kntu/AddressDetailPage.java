package ir.ac.kntu;

import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.Address;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.util.Printer;

public class AddressDetailPage extends MenuPage {
    private Customer customer;
    private Address address;

    public AddressDetailPage(Customer customer, Address address) {
        this.customer = customer;
        this.address = address;
    }

    @Override
    public void printMenu() {
        String title = "Edit address";
        String description = address.getDetail();
        String[] options = { "Edit", "Delete", "Back", "Exit" };
        String message = "Choice Option";

        Printer.printMenuWithDescription(title, description, options, message);
    }

    @Override
    public void handleOption() {
        switch (getOption(AddressDetailPageOptions.class)) {
            case EDIT -> {
                new EditAddressPage(customer, address).handle();
                address = customer.getAddressById(address.getId());
            }
            case DELETE -> {
                customer.deleteAddress(address.getId());
                Printer.printColored("Address successfully deleted", TextColor.GREEN);
                stopRunning();
            }
            case BACK -> stopRunning();
            case EXIT -> System.exit(0);
            default -> {
            }
        }
        ;
    }
}

enum AddressDetailPageOptions {
    EDIT, DELETE, BACK, EXIT
}
