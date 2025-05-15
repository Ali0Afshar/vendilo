package ir.ac.kntu;

public class RolePage extends MenuPage {
    @Override
    public void printMenu() {
        String title = "Roles Menu";
        String[] options = {"User", "Seller", "Admin", "Exit"};
        String message = "Choice your role";
        
        Printer.printMenu(title, options, message);
    }

    @Override
    public boolean handleOption() {
        return switch (getOption(RoleMenuOption.class)) {
            case USER -> {
                new CustomerLoginOrSignUpPage().handle();
                yield true;
            }
            case SELLER -> {
                new SellerLoginOrSignUpPage().handle();
                yield true;
            }
            case ADMIN -> {
                new SupporterLoginPage().handle();
                yield true;
            }
            case EXIT -> {
                System.exit(0);
                yield false;
            }
        };
    }
}

enum RoleMenuOption {
    USER, SELLER, ADMIN, EXIT
}
