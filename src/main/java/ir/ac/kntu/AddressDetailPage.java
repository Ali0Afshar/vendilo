package ir.ac.kntu;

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
        String[] options = {"Edit", "Delete", "Back", "Exit"};
        String message = "Choice Option";

        Printer.printMenuWithDescription(title, description, options, message);
    }
}
