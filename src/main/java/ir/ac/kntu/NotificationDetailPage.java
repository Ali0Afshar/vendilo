package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.database.DiscountCodeDAO;
import ir.ac.kntu.database.HelperCustomerDAO;
import ir.ac.kntu.database.ProductDAO;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.DiscountCode;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Notification;
import ir.ac.kntu.models.Product;
import ir.ac.kntu.models.SupportTicket;
import ir.ac.kntu.util.Printer;

public class NotificationDetailPage extends MenuPage {
    private Customer customer;
    private Notification notification;

    private List<String> options = new ArrayList<>();

    public NotificationDetailPage(Customer customer, Notification notification) {
        this.customer = customer;
        this.notification = notification;
        notification.setIsRead(true);
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Notification";
        String message = "Choice Option";
        String description = notification.getDetail();

        Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "See product" -> {
                Product target = ProductDAO.getProductByProductId(notification.getTargetId());
                new ProductDetailPage(customer, target).handle();
            }
            case "See discount code" -> {
                DiscountCode target = DiscountCodeDAO.getDiscountCodeById(notification.getTargetId());
                new DiscountCodeDetailPage(target).handle();
            }
            case "See ticket" -> {
                SupportTicket target = HelperCustomerDAO.getTicketById(notification.getTargetId());
                new TicketDetailPage(target).handle();;
            }
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {}
        }
    }

    private void fillOptions() {
        options.clear();

        switch (notification.getType()) {
            case PRODUCT_RESTOCK -> options.add("See product");
            case DISCOUNT_CODE -> options.add("See discount code");
            case TICKET_REPLY -> options.add("See ticket");
            default -> {}
        }

        options.add("Back");
        options.add("Exit");
    }
}
