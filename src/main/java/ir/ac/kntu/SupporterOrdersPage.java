package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Order;
import ir.ac.kntu.models.Supporter;
import ir.ac.kntu.util.Printer;

public class SupporterOrdersPage extends MenuPage {
    private Supporter supporter;
    private int index = 0;

    private List<Order> orders;
    private List<String> options = new ArrayList<>();

    private final int MAX_ORDER_COUNT_DISPLAY = 5;

    public SupporterOrdersPage(Supporter supporter) {
        this.supporter = supporter;
        orders = supporter.getOrders();
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Orders";
        String message = "Choice Option";

        if (orders.size() == 0) {
            String description = "There are no orders";
            Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
        } else {
            Printer.printMenu(title, options.toArray(new String[0]), message);
        }
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Filter orders" -> {
                FilterSupporterOrdersPage filterPage = new FilterSupporterOrdersPage(supporter);
                filterPage.handle();
                if (filterPage.getFilteredOrders() != null) {
                    orders = filterPage.getFilteredOrders();
                }
            }
            case "Previous" -> index -= MAX_ORDER_COUNT_DISPLAY;
            case "Next" -> index += MAX_ORDER_COUNT_DISPLAY;
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {
                Order selectedOrder = orders.get(index + optionIndex);
                new SupporterOrderDetailPage(selectedOrder).handle();
            }
        }

        fillOptions();
    }

    private void fillOptions() {
        options.clear();

        if (orders.size() == 0) {
            options.add("Back");
            options.add("Exit");
            return;
        }

        for (int i = index; i < orders.size() && i < index + MAX_ORDER_COUNT_DISPLAY; i++) {
            options.add(orders.get(i).display());
        }

        options.add("Filter orders");

        if (index > 0) {
            options.add("Previous");
        }
        if (index + MAX_ORDER_COUNT_DISPLAY < orders.size()) {
            options.add("Next");
        }

        options.add("Back");
        options.add("Exit");
    }
}
