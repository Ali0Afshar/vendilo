package ir.ac.kntu.util;

import java.util.List;

import ir.ac.kntu.database.CustomerDAO;
import ir.ac.kntu.database.NotificationDAO;
import ir.ac.kntu.enums.NotificationType;
import ir.ac.kntu.models.DiscountCode;
import ir.ac.kntu.models.ManagerMessage;
import ir.ac.kntu.models.Notification;
import ir.ac.kntu.models.Product;
import ir.ac.kntu.models.SupportTicket;

public class NotifySender {
    public static void notifyRestockProduct(Product product) {
        List<Integer> customerIds = NotificationDAO.findRestockRequested(product.getId());

        for (int customerId : customerIds) {
            NotificationDAO.addNotification(new Notification(
                customerId,
                NotificationType.PRODUCT_RESTOCK,
                "Product Back in Stock!",
                "Product '" + product.getName() + "' is available.",
                product.getId()
            ));
        }

        NotificationDAO.markProductRestockNotified(product.getId());
    }

    public static void notifyTicketReply(SupportTicket ticket) {
        NotificationDAO.addNotification(new Notification(
            ticket.getCustomerId(),
            NotificationType.TICKET_REPLY,
            "Support replied to your ticket",
            "Ticket '" + ticket.getTitle().name().toLowerCase() + "' has been answered by support",
            ticket.getId()));
    }

    public static void notifyGlobalDiscount(DiscountCode discountCode) {
        List<Integer> customerIds = CustomerDAO.getAllCustomerIds();

        for (int id : customerIds) {
            NotificationDAO.addNotification(new Notification(
                id,
                NotificationType.DISCOUNT_CODE,
                "New discount",
                "Discount code " + discountCode.getCode() + " is now available",
                discountCode.getId()));
        }
    }

    public static void notifyGlobalMessage(ManagerMessage message) {
        List<Integer> customerIds = CustomerDAO.getAllCustomerIds();

        for (int id : customerIds) {
            NotificationDAO.addNotification(new Notification(
                id,
                NotificationType.BROADCAST,
                message.getTitle(),
                message.getMessage(),
                message.getId()));
        }
    }
}
