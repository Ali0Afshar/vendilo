package ir.ac.kntu;

public class RoleMenuPage extends MenuPage {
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
                new UserMainMenuPage().handle();
                yield true;
            }
            case SELLER -> {
                new SellerMainMenuPage().handle();
                yield true;
            }
            case ADMIN -> {
                new AdminLoginAction().handle();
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
