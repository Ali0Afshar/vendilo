package ir.ac.kntu;

public class CustomerSignUpPage extends ActionPage{
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String password;

    private final int STEP_COUNT = 5;

    @Override
    public String getPageTitle() {
        return "Sign up page";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter your first name: ");
            case 1 -> Printer.typeText("Enter your last name: ");
            case 2 -> Printer.typeText("Enter your email: ");
            case 3 -> Printer.typeText("Enter your phone number: ");
            case 4 -> Printer.typeText("Enter your password: ");
        }
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public void nextPage() {
        new CustomerMainMenuPage();
    }

}
