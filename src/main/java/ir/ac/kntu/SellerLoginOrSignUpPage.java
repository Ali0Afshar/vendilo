package ir.ac.kntu;

import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.util.Printer;

public class SellerLoginOrSignUpPage extends MenuPage {
    @Override
    public void printMenu() {
        String title = "Main Menu";
        String[] options = { "Login", "Sign up", "Back", "Exit" };
        String message = "Choice an option";

        Printer.printMenu(title, options, message);
    }

    @Override
    public void handleOption() {
        switch (getOption(SellerLoginOrSignUpOption.class)) {
            case LOGIN -> new SellerLoginPage().handle();
            case SIGN_UP -> new SellerSignUpPage().handle();
            case BACK -> stopRunning();
            case EXIT -> System.exit(0);
            default -> {
            }
        }
    }
}

enum SellerLoginOrSignUpOption {
    LOGIN, SIGN_UP, BACK, EXIT
}
