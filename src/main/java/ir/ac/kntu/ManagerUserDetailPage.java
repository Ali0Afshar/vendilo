package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.Manager;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Seller;
import ir.ac.kntu.models.Supporter;
import ir.ac.kntu.models.User;
import ir.ac.kntu.util.Printer;

public class ManagerUserDetailPage extends MenuPage {
    private Manager manager;
    private User user;

    private List<String> options = new ArrayList<>();

    public ManagerUserDetailPage(Manager manager, User user) {
        this.manager = manager;
        this.user = user;
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "User";
        String message = "Choice Option";
        String description = user.getDetails();

        Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Edit user" -> {
                if (user instanceof Customer customer) {
                    new ManagerEditCustomerPage(customer).handle();
                } else if (user instanceof Seller seller) {
                    new ManagerEditSellerPage(seller).handle();
                } else if (user instanceof Supporter supporter) {
                    new ManagerEditSupporterPage(supporter).handle();
                } else if (user instanceof Manager managerUser) {
                    new ManagerEditManagerPage(managerUser).handle();
                }
            }
            case "Unblock user" -> {
                user.updateBlockStatus(false);
                Printer.printColored("User successfully unblocked", TextColor.GREEN);
            }
            case "Block user" -> {
                user.updateBlockStatus(true);
                Printer.printColored("User successfully blocked", TextColor.GREEN);
            }
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {}
        }

        fillOptions();
    }

    private void fillOptions() {
        options.clear();

        if (!(user instanceof Manager managerUser) || manager.isManagerAbove(managerUser.getId())) {
            options.add("Edit user");
            if (user.isBlocked()) {
                options.add("Unblock user");
            } else {
                options.add("Block user");
            }
        }

        options.add("Back");
        options.add("Exit");
    }
}
