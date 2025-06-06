package ir.ac.kntu;

import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.util.Printer;

public class CustomerLoginOrSignUpPage extends MenuPage {
    @Override
    public void printMenu() {
        String title = "Main Menu";
        String[] options = { "Login", "Sign up", "Back", "Exit" };
        String message = "Choice an option";

        Printer.printMenu(title, options, message);
    }

    @Override
    public void handleOption() {
        switch (getOption(UserMainMenuOption.class)) {
            case LOGIN -> new CustomerLoginPage().handle();
            case SIGN_UP -> new CustomerSignUpPage().handle();
            case BACK -> stopRunning();
            case EXIT -> System.exit(0);
            default -> {
            }
        }
        ;
    }
}

enum UserMainMenuOption {
    LOGIN, SIGN_UP, BACK, EXIT
}
