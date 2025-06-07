package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.DiscountCode;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Order;
import ir.ac.kntu.util.Printer;

public class CustomerDiscountCodePage extends MenuPage {
    private int index = 0;

    private List<DiscountCode> discountCodes;
    private List<String> options = new ArrayList<>();

    private final int MAX_CODE_COUNT_DISPLAY = 5;

    public CustomerDiscountCodePage(Customer customer) {
        discountCodes = customer.getDiscountCodes();
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Discount code";
        String message = "Choice Option";

        if (discountCodes.size() == 0) {
            String description = "You have no discount code";
            Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
        } else {
            Printer.printMenu(title, options.toArray(new String[0]), message);
        }
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Previous" -> index -= MAX_CODE_COUNT_DISPLAY;
            case "Next" -> index += MAX_CODE_COUNT_DISPLAY;
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {
                DiscountCode selectedCode = discountCodes.get(index + optionIndex);
                new DiscountCodeDetailPage(selectedCode).handle();
            }
        }

        fillOptions();
    }

    private void fillOptions() {
        options.clear();

        if (discountCodes.size() == 0) {
            options.add("Back");
            options.add("Exit");
            return;
        }

        for (int i = index; i < discountCodes.size() && i < index + MAX_CODE_COUNT_DISPLAY; i++) {
            options.add(discountCodes.get(i).display());
        }

        if (index > 0) {
            options.add("Previous");
        }
        if (index + MAX_CODE_COUNT_DISPLAY < discountCodes.size()) {
            options.add("Next");
        }

        options.add("Back");
        options.add("Exit");
    }
}
