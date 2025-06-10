package ir.ac.kntu.database;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.enums.NotificationType;
import ir.ac.kntu.models.Notification;
import ir.ac.kntu.util.Calendar;
import ir.ac.kntu.util.Printer;

public class NotificationDAO {
    public static List<Notification> getAllByCustomer(int customerId) {
        List<Notification> notifications = new ArrayList<>();

        String sql = """
                SELECT id, customer_id, type, title, body, target_id, created_at, is_read
                FROM notification
                WHERE customer_id = ?
                ORDER BY created_at DESC""";

        try (Connection conn = Database.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, customerId);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Notification notification = new Notification(
                        rs.getInt("id"),
                        rs.getInt("customer_id"),
                        NotificationType.valueOf(rs.getString("type").toUpperCase()),
                        rs.getString("title"),
                        rs.getString("body"),
                        rs.wasNull() ? null : rs.getInt("target_id"),
                        Instant.parse(rs.getString("created_at")),
                        rs.getBoolean("is_read"));

                notifications.add(notification);
            }
        } catch (SQLException e) {
            Printer.printError("getAllByCustomer -> " + e.getMessage());
        }

        return notifications;
    }

    public static int countUnread(int customerId) {
        String sql = """
                SELECT COUNT(*) AS unread_count
                FROM notification
                WHERE customer_id = ? AND is_read = 0""";

        try (Connection conn = Database.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, customerId);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("unread_count");
            }
        } catch (SQLException e) {
            Printer.printError("countUnread -> " + e.getMessage());
        }

        return 0;
    }

    public static void updateReadStatus(int notificationId, boolean isRead) {
        String sql = "UPDATE notification SET is_read = ? WHERE id = ?";

        try (Connection conn = Database.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, isRead);
            stmt.setInt(2, notificationId);

            stmt.executeUpdate();
        } catch (SQLException e) {
            Printer.printError("updateReadStatus -> " + e.getMessage());
        }
    }

    public static void addRestockNotification(int customerId, int productId) {
        String sql = """
                INSERT OR IGNORE INTO restock_notification
                (customer_id, product_id, created_at)
                VALUES (?, ?, ?)""";

        try (Connection conn = Database.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, customerId);
            stmt.setInt(2, productId);
            stmt.setString(3, Calendar.now().toString());

            stmt.executeUpdate();
        } catch (SQLException e) {
            Printer.printError("addRestockNotification -> " + e.getMessage());
        }
    }

    public static boolean hasRestockRequest(int customerId, int productId) {
        String sql = """
                SELECT 1 FROM restock_notification
                WHERE customer_id = ? AND product_id = ? AND notified = 0 LIMIT 1""";

        try (Connection conn = Database.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, customerId);
            stmt.setInt(2, productId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            Printer.printError("hasRestockRequest -> " + e.getMessage());
        }

        return false;
    }

    public static void markProductRestockNotified(int productId) {
        String sql = "UPDATE restock_notification SET notified = 1 WHERE product_id = ? AND notified = 0";

        try (Connection conn = Database.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            Printer.printError("markProductRestockNotified -> " + e.getMessage());
        }
    }

    public static void addNotification(Notification notification) {
        String sql = "INSERT INTO notification (customer_id, type, title, body, target_id, created_at, is_read) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, notification.getCustomerId());
            stmt.setString(2, notification.getType().name().toLowerCase());
            stmt.setString(3, notification.getTitle());
            stmt.setString(4, notification.getBody());
            stmt.setObject(5, notification.getTargetId());
            stmt.setString(6, Calendar.now().toString());
            stmt.setBoolean(7, false);

            stmt.executeUpdate();
        } catch (SQLException e) {
            Printer.printError("addNotification -> " + e.getMessage());
        }
    }

    public static List<Integer> findRestockRequested(int productId) {
        List<Integer> customerIds = new ArrayList<>();
        String sql = "SELECT customer_id FROM restock_notification WHERE product_id = ? AND notified = 0";

        try (Connection conn = Database.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    customerIds.add(rs.getInt("customer_id"));
                }
            }
        } catch (SQLException e) {
            Printer.printError("findRestockRequested -> " + e.getMessage());
        }

        return customerIds;
    }
}
