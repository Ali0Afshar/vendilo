package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Seller;
import ir.ac.kntu.util.Printer;

public class SellerMainMenuPage extends MenuPage {
    private Seller seller;

    private List<String> options = new ArrayList<>();

    public SellerMainMenuPage(Seller seller) {
        this.seller = seller;
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Main Menu";
        String message = "Choice option";
        String description;

        if (seller.isBlocked()) {
            description = "You blocked by manager";
            Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
            return;
        }

        switch (seller.getStatus()) {
            case APPROVED -> Printer.printMenu(title, options.toArray(new String[0]), message);
            case REJECTED -> {
                description = "Your registration request rejected because:\n" + seller.getRejectedReason();
                Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
            }
            case REGISTERED, IN_PROGRESS -> {
                description = "Your registration request has not yet been approved and is in stage " +
                        seller.getStatus() + ".";
                Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
            }
            default -> {
            }
        }
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Edit info" -> new EditSellerInfoPage(seller).handle();
            case "Products" -> new SellerProductPage(seller).handle();
            case "Wallet" -> new SellerWalletPage(seller).handle();
            case "Orders" -> new SellerOrdersPage(seller).handle();
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {
            }
        }

        fillOptions();
    }

    private void fillOptions() {
        options.clear();

        if (seller.isBlocked()) {
            options.add("Back");
            options.add("Exit");
            return;    
        }

        switch (seller.getStatus()) {
            case APPROVED -> {
                options.add("Products");
                options.add("Wallet");
                options.add("Orders");
            }
            case REJECTED -> options.add("Edit info");
            default -> {
            }
        }

        options.add("Back");
        options.add("Exit");
    }
}

enum SellerMainMenuOption {
    SEARCH, SHOPPING_CART, ADDRESSES, WALLET, ORDERS, SETTING, SUPPORT, BACK, EXIT
}
