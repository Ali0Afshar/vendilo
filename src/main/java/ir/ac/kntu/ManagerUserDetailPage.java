package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.Manager;
import ir.ac.kntu.models.MenuPage;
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
            case "Edit user" -> new ManagerEditUserPage(manager, user).handle();
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {}
        }

        fillOptions();
    }

    private void fillOptions() {
        options.clear();

        options.add("Edit user");
        options.add("Back");
        options.add("Exit");
    }
}
