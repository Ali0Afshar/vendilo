package ir.ac.kntu;

public class SellerMainMenuPage extends MenuPage{
    @Override
    public void printMenu() {
        String title = "Main Menu";
        String[] options = {"Login", "Sign up", "Back", "Exit"};
        String message = "Choice an option";
        
        Printer.printMenu(title, options, message);
    }

    @Override
    public boolean handleOption() {
        return switch (getOption(SellerMainMenuOption.class)) {
            case LOGIN -> {
                new SellerLoginActionPage().handle();
                yield true;
            }
            case SIGN_UP -> {
                new SellerSignUpActionPage().handle();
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

enum SellerMainMenuOption {
    LOGIN, SIGN_UP, BACK, EXIT
}
