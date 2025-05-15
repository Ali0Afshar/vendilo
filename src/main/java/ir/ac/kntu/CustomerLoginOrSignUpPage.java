package ir.ac.kntu;

public class CustomerLoginOrSignUpPage extends MenuPage{
    @Override
    public void printMenu() {
        String title = "Main Menu";
        String[] options = {"Login", "Sign up", "Back", "Exit"};
        String message = "Choice an option";
        
        Printer.printMenu(title, options, message);
    }

    @Override
    public boolean handleOption() {
        return switch (getOption(UserMainMenuOption.class)) {
            case LOGIN -> {
                new CustomerLoginPage().handle();
                yield true;
            }
            case SIGN_UP -> {
                new CustomerSignUpPage().handle();
                yield true;
            }
            case BACK -> false;
            case EXIT -> {
                System.exit(0);
                yield false;
            }
        };
    }
}

enum UserMainMenuOption {
    LOGIN, SIGN_UP, BACK, EXIT
}
