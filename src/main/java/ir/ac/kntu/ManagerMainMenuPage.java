package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.Manager;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.util.Printer;

public class ManagerMainMenuPage extends MenuPage {
    private Manager manager;

    private List<String> options = new ArrayList<>();

    public ManagerMainMenuPage(Manager manager) {
        this.manager = manager;
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Main Menu";
        String message = "Choice option";

        if (manager.isBlocked()) {
            Printer.printMenuWithDescription(title, "You blocked by manager", options.toArray(new String[0]), message);
        } else {
            Printer.printMenu(title, options.toArray(new String[0]), message);
        }
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "User management" -> new ManagerUserManagementPage(manager).handle();
            case "Customer management" -> new ManagerCustomerManagementPage(manager).handle();
            case "Seller management" -> new ManagerSellerManagementPage(manager).handle();
            case "Global discount code" -> new ManagerGlobalDiscountCode(manager).handle();
            case "Global message" -> new ManagerGlobalMessage(manager).handle();
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {
            }
        }

        fillOptions();
    }

    private void fillOptions() {
        options.clear();

        if (manager.isBlocked()) {
            options.add("Back");
            options.add("Exit");
            return;
        }

        options.add("User management");
        options.add("Customer management");
        options.add("Seller management");
        options.add("Global discount code");
        options.add("Global message");
        options.add("Back");
        options.add("Exit");
    }
}
