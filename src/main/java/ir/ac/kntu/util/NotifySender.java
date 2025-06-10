package ir.ac.kntu.util;

import java.util.List;

import ir.ac.kntu.database.NotificationDAO;
import ir.ac.kntu.enums.NotificationType;
import ir.ac.kntu.models.Notification;
import ir.ac.kntu.models.Product;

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
}
