package ir.ac.kntu;

import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.util.Printer;

public class CustomerSettingPage extends MenuPage {
    private Customer customer;

    public CustomerSettingPage(Customer customer) {
        this.customer = customer;
    }

    @Override
    public void printMenu() {
        String title = "Setting";
        String description = customer.displayDetails();
        String[] options = {"Change email", "Change phone number", "Change name", "Change last name", "Change password", "Back", "Exit"};
        String message = "Choice option";
        
        Printer.printMenuWithDescription(title, description, options, message);
    }

    @Override
    public void handleOption() {
        switch (getOption(CustomerSettingPageOptions.class)) {
            case CHANGE_EMAIL -> new ChangeCustomerEmailPage(customer).handle();
            case CHANGE_PHONE_NUMBER -> new ChangeCustomerPhonePage(customer).handle();
            case CHANGE_NAME -> new ChangeCustomerNamePage(customer).handle();
            case CHANGE_LAST_NAME -> new ChangeCustomerLastNamePage(customer).handle();
            case CHANGE_PASSWORD -> new ChangeCustomerPasswordPage(customer).handle();
            case BACK -> stopRunning();
            case EXIT -> System.exit(0);
            default -> {}
        }
    }
        
}

enum CustomerSettingPageOptions {
    CHANGE_EMAIL, CHANGE_PHONE_NUMBER, CHANGE_NAME, CHANGE_LAST_NAME, CHANGE_PASSWORD, BACK, EXIT;
}

