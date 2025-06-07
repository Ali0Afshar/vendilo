package ir.ac.kntu;

import ir.ac.kntu.models.DiscountCode;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.util.Printer;

public class DiscountCodeDetailPage extends MenuPage {
    private DiscountCode discountCode;

    public DiscountCodeDetailPage(DiscountCode discountCode) {
        this.discountCode = discountCode;
    }

    @Override
    public void printMenu() {
        String title = "Discount code";
        String description = discountCode.getDetail();
        String[] options = {"Back", "Exit"};
        String message = "Choice Option";

        Printer.printMenuWithDescription(title, description, options, message);
    }

    @Override
    public void handleOption() {
        switch (getOption(DiscountCodeDetailPageOptions.class)) {
            case BACK -> stopRunning();
            case EXIT -> System.exit(0);
            default -> {}
        }
    }
}

enum DiscountCodeDetailPageOptions {
    BACK, EXIT
}
