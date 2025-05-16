package ir.ac.kntu;

public class CustomerLoginPage extends ActionPage{
    private String username;
    private String password;
    private final int STEP_COUNT = 2;

    @Override
    public String getPageTitle() {
        return "Login page";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter your email or phone number: ");
            case 1 -> Printer.typeText("Enter your password: ");
            default -> {}
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> handleUsername(input);
            case 1 -> handlePassword(input);
            default -> {}
        }
    }

    private void handleUsername(String input) {

    }

    private void handlePassword(String input) {

    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public void nextPage() {
        new CustomerMainMenuPage().handle();
    }
}
