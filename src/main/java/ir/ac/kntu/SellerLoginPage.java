package ir.ac.kntu;

import ir.ac.kntu.database.SellerDAO;

public class SellerLoginPage extends ActionPage {
    private Seller seller;
    private String storeId;
    private final int STEP_COUNT = 2;

    @Override
    public String getPageTitle() {
        return "Login page";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter your store id: ");
            case 1 -> Printer.typeText("Enter your password: ");
            default -> {}
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> handleStoreId(input);
            case 1 -> handlePassword(input);
            default -> {}
        }
    }

    private void handleStoreId(String input) {
        if (!SellerDAO.isExistStoreId(input)) {
            Printer.printError("This store id does not exist.");
            return;
        }

        storeId = input;
        nextStep();
    }

    private void handlePassword(String input) {
        seller = SellerDAO.isValidSellerLogin(storeId, input);
        if (seller == null) {
            Printer.printError("Invalid store id or password.");
            return;
        }

        nextStep();
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public boolean onComplete() {
        if (!seller.getStatus().equals(SellerStatus.APPROVED)) {
            Printer.printError("Your registration request has not yet been approved and is in stage " +
            seller.getStatus() + ".");
            return false;
        }
        
        Printer.printColored("Login successfully", TextColor.GREEN);
        return true;
    }

    @Override
    public void nextPage() {
        new SellerMainMenuPage(seller).handle();
    }

}
