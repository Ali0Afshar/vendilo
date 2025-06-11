package ir.ac.kntu;

import ir.ac.kntu.models.Manager;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.util.Printer;

public class ManagerMainMenuPage extends MenuPage {
    private Manager manager;

    public ManagerMainMenuPage(Manager manager) {
        this.manager = manager;
    }

    @Override
    public void printMenu() {
        String title = "Main Menu";
        String[] options = {"User management", "Customer management", "Seller management",
                "Global discount code", "Global message", "Back", "Exit"};
        String message = "Choice option";

        Printer.printMenu(title, options, message);
    }

    @Override
    public void handleOption() {
        switch (getOption(ManagerMainMenuOption.class)) {
            case USER_MANAGEMENT -> new ManagerUserManagementPage(manager).handle();
            case CUSTOMER_MANAGEMENT -> new ManagerCustomerManagementPage(manager).handle();
            case SELLER_MANAGEMENT -> new ManagerSellerManagementPage(manager).handle();
            case GLOBAL_DISCOUNT_CODE -> new ManagerGlobalDiscountCode(manager).handle();
            case GLOBAL_MESSAGE -> new ManagerGlobalMessage(manager).handle();
            case BACK -> stopRunning();
            case EXIT -> System.exit(0);
            default -> {
            }
        }
    }
}

enum ManagerMainMenuOption {
    USER_MANAGEMENT, CUSTOMER_MANAGEMENT, SELLER_MANAGEMENT, 
    GLOBAL_DISCOUNT_CODE, GLOBAL_MESSAGE, BACK, EXIT
}
