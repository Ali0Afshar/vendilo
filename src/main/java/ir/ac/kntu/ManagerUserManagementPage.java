package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.Manager;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.User;
import ir.ac.kntu.util.Printer;

public class ManagerUserManagementPage extends MenuPage {
    private Manager manager;
    private int index = 0;

    private List<User> users;
    private List<String> options = new ArrayList<>();

    private final int MAX_USER_COUNT_DISPLAY = 5;

    public ManagerUserManagementPage(Manager manager) {
        this.manager = manager;
        users = manager.getUsers();
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Users";
        String message = "Choice Option";

        if (users.isEmpty()) {
            String description = "There are no users.";
            Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
        } else {
            Printer.printMenu(title, options.toArray(new String[0]), message);
        }
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Filter users" -> {
                FilterUsersPage filterPage = new FilterUsersPage(manager);
                filterPage.handle();
                if (filterPage.getFilteredUsers() != null) {
                    users = filterPage.getFilteredUsers();
                    index = 0;
                }
            }
            case "Add users" -> new ManagerAddUsersPage(manager).handle();
            case "Previous" -> index -= MAX_USER_COUNT_DISPLAY;
            case "Next" -> index += MAX_USER_COUNT_DISPLAY;
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {
                User user = users.get(index + optionIndex);
                new ManagerUserDetailPage(manager, user).handle();
            }
        }

        fillOptions();
    }

    private void fillOptions() {
        options.clear();

        if (users.isEmpty()) {
            options.add("Filter users");
            options.add("Add users");
            options.add("Back");
            options.add("Exit");
            return;
        }

        for (int i = index; i < users.size() && i < index + MAX_USER_COUNT_DISPLAY; i++) {
            options.add(users.get(i).display());
        }

        options.add("Filter users");
        options.add("Add users");

        if (index > 0) {
            options.add("Previous");
        }
        if (index + MAX_USER_COUNT_DISPLAY < users.size()) {
            options.add("Next");
        }

        options.add("Back");
        options.add("Exit");
    }
}
