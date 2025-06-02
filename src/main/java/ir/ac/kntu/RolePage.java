package ir.ac.kntu;

public class RolePage extends MenuPage {
    @Override
    public void printMenu() {
        String title = "Roles Menu";
        String[] options = { "User", "Seller", "Admin", "Exit" };
        String message = "Choice your role";

        Printer.printMenu(title, options, message);
    }

    @Override
    public void handleOption() {
        switch (getOption(RoleMenuOption.class)) {
            case USER -> new CustomerLoginOrSignUpPage().handle();
            case SELLER -> new SellerLoginOrSignUpPage().handle();
            case ADMIN -> new SupporterLoginPage().handle();
            case EXIT -> System.exit(0);
            default -> {
            }
        }
    }
}

enum RoleMenuOption {
    USER, SELLER, ADMIN, EXIT
}
