package ir.ac.kntu;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.Manager;
import ir.ac.kntu.models.User;
import ir.ac.kntu.util.Printer;

public class FilterUsersPage extends ActionPage {
    private Manager manager;
    private List<String> types = new ArrayList<>();
    private String username;

    private List<User> filteredUsers;

    private final int STEP_COUNT = 2;

    public FilterUsersPage(Manager manager) {
        this.manager = manager;
    }

    @Override
    public String getPageTitle() {
        return "Filter users";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText(
                    "Please enter the type with this format customer-manager (customer, seller, supporter, manager): ");
            case 1 -> Printer.typeText("Please enter the user username (username, email, store id): ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> {
                if (input.isEmpty()) {
                    nextStep();
                    return;
                }

                String regex = "(?i)^(customer|seller|supporter|manager)(-(customer|seller|supporter|manager)){0,3}$";
                if (!input.matches(regex)) {
                    Printer.printError("Invalid input format");
                    return;
                }

                types = Arrays.asList(input.split("-"));
                Set<String> unique = new HashSet<>(types);
                if (types.size() != unique.size()) {
                    Printer.printError("You cannot enter a type multiple times");
                    return;
                }

                nextStep();
            }
            case 1 -> {
                if (input.isEmpty()) {
                    nextStep();
                    return;
                }

                username = input;
                nextStep();
            }
            default -> {}
        }
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public boolean onComplete() {
        filteredUsers = manager.getFilteredUsers(types, username);
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }

    public List<User> getFilteredUsers() {
        return filteredUsers;
    }
}
