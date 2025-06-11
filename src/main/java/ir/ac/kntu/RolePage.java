package ir.ac.kntu;

import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.util.Printer;

public class RolePage extends MenuPage {
    @Override
    public void printMenu() {
        String title = "Roles Menu";
        String[] options = { "Customer", "Seller", "Supporter", "Manager", "Exit" };
        String message = "Choice your role";

        Printer.printMenu(title, options, message);
    }

    @Override
    public void handleOption() {
        switch (getOption(RoleMenuOption.class)) {
            case CUSTOMER -> new CustomerLoginOrSignUpPage().handle();
            case SELLER -> new SellerLoginOrSignUpPage().handle();
            case SUPPORTER -> new SupporterLoginPage().handle();
            case MANAGER -> new ManagerLoginPage().handle();
            case EXIT -> System.exit(0);
            default -> {
            }
        }
    }
}

enum RoleMenuOption {
    CUSTOMER, SELLER, SUPPORTER, MANAGER, EXIT
}
