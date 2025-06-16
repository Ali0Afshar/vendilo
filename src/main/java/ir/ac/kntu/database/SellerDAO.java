package ir.ac.kntu.database;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.enums.SellerStatus;
import ir.ac.kntu.models.Order;
import ir.ac.kntu.models.Product;
import ir.ac.kntu.models.Seller;
import ir.ac.kntu.util.Printer;

public class SellerDAO {
    public static String getStoreTitleById(int sellerId) {
        String sql = "SELECT store_title FROM seller WHERE user_id = ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, sellerId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getString("store_title");
            }

        } catch (SQLException e) {
            Printer.printError("getStoreTitleById -> " + e.getMessage());
        }

        return null;
    }

    public static String getStoreStateById(int sellerId) {
        String sql = "SELECT state FROM seller WHERE user_id = ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, sellerId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getString("state");
            }

        } catch (SQLException e) {
            Printer.printError("getStoreStateById -> " + e.getMessage());
        }

        return null;
    }

    public static String getSellerState(int sellerId) {
        String query = "SELECT state FROM seller WHERE user_id = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setInt(1, sellerId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getString("state");
            }

        } catch (SQLException e) {
            Printer.printError("getSellerState -> " + e.getMessage());
        }

        return null;
    }

    public static boolean isExistStoreTitle(String storeTitle) {
        String query = "SELECT 1 FROM seller WHERE store_title = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setString(1, storeTitle);
            ResultSet resultSet = statement.executeQuery();

            return resultSet.next();

        } catch (SQLException e) {
            Printer.printError("isExistStoreTitle -> " + e.getMessage());
        }

        return false;
    }

    public static boolean isExistNationalCode(String nationalCode) {
        String query = "SELECT 1 FROM seller WHERE national_code = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setString(1, nationalCode);
            ResultSet resultSet = statement.executeQuery();

            return resultSet.next();

        } catch (SQLException e) {
            Printer.printError("isExistNationalCode -> " + e.getMessage());
        }

        return false;
    }

    public static int addSeller(Seller seller) {
        int userId = UserDAO.addUser("seller", seller.getPassword());
        if (userId == -1) {
            Printer.printError("Failed to insert user.");
            return -1;
        }

        String sql = """
                INSERT INTO seller (user_id, first_name, last_name, store_title, national_code, phone_number, state, store_id, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setString(2, seller.getFirstName());
            statement.setString(3, seller.getLastName());
            statement.setString(4, seller.getStoreTitle());
            statement.setString(5, seller.getNationalCode());
            statement.setString(6, seller.getPhoneNumber());
            statement.setString(7, seller.getState());
            statement.setString(8, seller.getStoreId());
            statement.setString(9, seller.getStatus().name().toLowerCase());

            statement.executeUpdate();
            return userId;

        } catch (SQLException e) {
            Printer.printError("inserting customer: " + e.getMessage());
        }

        return -1;
    }

    public static boolean isExistStoreId(String storeId) {
        String sql = "SELECT COUNT(*) FROM seller WHERE store_id = ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, storeId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }

        } catch (SQLException e) {
            Printer.printError("checking store ID existence: " + e.getMessage());
        }

        return false;
    }

    public static Seller isValidSellerLogin(String storeId, String password) {
        String sql = """
                SELECT u.id, u.password, u.is_blocked, s.first_name, s.last_name, s.store_title,
                    s.national_code, s.phone_number, s.state, s.store_id, s.status, s.rejection_reason
                FROM user u
                JOIN seller s ON u.id = s.user_id
                WHERE s.store_id = ? AND u.password = ?""";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, storeId);
            statement.setString(2, password);

            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                Seller seller = new Seller(resultSet.getInt("id"), password, resultSet.getString("first_name"),
                        resultSet.getString("last_name"), resultSet.getString("store_title"),
                        resultSet.getString("national_code"), resultSet.getString("phone_number"),
                        resultSet.getString("state"), storeId,
                        SellerStatus.valueOf(resultSet.getString("status").toUpperCase()),
                        resultSet.getString("rejection_reason"), resultSet.getBoolean("is_blocked"));

                return seller;
            }

        } catch (SQLException e) {
            Printer.printError("Login -> " + e.getMessage());
        }

        return null;
    }

    public static String getRejectedReasonById(int sellerId) {
        String query = "SELECT rejection_reason FROM seller WHERE user_id = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setInt(1, sellerId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getString("rejection_reason");
            }

        } catch (SQLException e) {
            Printer.printError("getSellerState -> " + e.getMessage());
        }

        return null;
    }

    public static boolean updateSellerByObject(Seller seller) {
        String sql = """
                UPDATE seller SET
                    first_name = ?,
                    last_name = ?,
                    store_title = ?,
                    national_code = ?,
                    phone_number = ?,
                    state = ?,
                    status = ?
                WHERE user_id = ?""";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, seller.getFirstName());
            statement.setString(2, seller.getLastName());
            statement.setString(3, seller.getStoreTitle());
            statement.setString(4, seller.getNationalCode());
            statement.setString(5, seller.getPhoneNumber());
            statement.setString(6, seller.getState());
            statement.setString(7, seller.getStatus().name().toLowerCase());
            statement.setInt(8, seller.getId());

            int rowsUpdated = statement.executeUpdate();
            return rowsUpdated > 0;

        } catch (SQLException e) {
            Printer.printError("Update seller failed: " + e.getMessage());
        }

        return false;
    }

    public static List<Order> getOrdersBySellerId(int sellerId) {
        List<Order> orders = new ArrayList<>();
        String sql = """
                    SELECT DISTINCT o.* FROM "order" o
                    JOIN order_item oi ON o.id = oi.order_id
                    JOIN product p ON oi.product_id = p.id
                    WHERE p.seller_id = ?
                    ORDER BY o.created_at DESC
                """;

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, sellerId);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Order order = new Order(
                        resultSet.getInt("id"),
                        resultSet.getInt("customer_id"),
                        0,
                        resultSet.getDouble("shipping_cost"),
                        Instant.parse(resultSet.getString("created_at")),
                        resultSet.getString("address_title"),
                        resultSet.getString("address_state"),
                        resultSet.getString("address_city"),
                        resultSet.getString("address_description"));

                List<Product> products = ProductDAO.fetchOrderProductsBySeller(connection, order.getId(), sellerId);
                order.setProducts(products);

                double totalPriceForSeller = products.stream()
                        .mapToDouble(p -> p.getPrice() * p.getCount()).sum();

                order.setTotalPrice(totalPriceForSeller);

                orders.add(order);
            }

        } catch (SQLException e) {
            Printer.printError("Failed to fetch orders for seller: " + e.getMessage());
        }

        return orders;
    }

    public static Seller getSellerById(int sellerId) {
        String sql = """
                SELECT
                    u.password,
                    u.is_blocked,
                    s.first_name,
                    s.last_name,
                    s.store_title,
                    s.national_code,
                    s.phone_number,
                    s.state,
                    s.store_id,
                    s.status,
                    s.rejection_reason
                FROM seller s
                JOIN user u ON s.user_id = u.id
                WHERE s.user_id = ?""";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, sellerId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                Seller seller = new Seller(
                        sellerId,
                        resultSet.getString("password"),
                        resultSet.getString("first_name"),
                        resultSet.getString("last_name"),
                        resultSet.getString("store_title"),
                        resultSet.getString("national_code"),
                        resultSet.getString("phone_number"),
                        resultSet.getString("state"),
                        resultSet.getString("store_id"),
                        SellerStatus.valueOf(resultSet.getString("status").toUpperCase()),
                        resultSet.getString("rejection_reason"),
                        resultSet.getBoolean("is_blocked"));

                return seller;
            }

        } catch (SQLException e) {
            Printer.printError("getById -> " + e.getMessage());
        }

        return null;
    }

    public static boolean updateSellerStatus(int sellerId, String status, String rejectionReason) {
        String sql = """
                UPDATE seller
                SET status = ?,
                    rejection_reason = CASE WHEN ? IS NULL THEN rejection_reason ELSE ? END
                WHERE user_id = ?""";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status.toLowerCase());
            statement.setString(2, rejectionReason);
            statement.setString(3, rejectionReason);
            statement.setInt(4, sellerId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            Printer.printError("updateSellerStatus -> " + e.getMessage());
        }

        return false;
    }

    public static void updateSeller(Seller seller) {
        String updateUserSql = "UPDATE user SET password = ? WHERE id = ?";
        String updateSellerSql = "UPDATE seller SET first_name = ?, last_name = ?, store_title = ?, national_code = ?, phone_number = ?, state = ?, store_id = ? WHERE user_id = ?";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement updateUserStmt = connection.prepareStatement(updateUserSql);
             PreparedStatement updateSellerStmt = connection.prepareStatement(updateSellerSql)) {
    
            connection.setAutoCommit(false);
    
            updateUserStmt.setString(1, seller.getPassword());
            updateUserStmt.setInt(2, seller.getId());
            updateUserStmt.executeUpdate();
    
            updateSellerStmt.setString(1, seller.getFirstName());
            updateSellerStmt.setString(2, seller.getLastName());
            updateSellerStmt.setString(3, seller.getStoreTitle());
            updateSellerStmt.setString(4, seller.getNationalCode());
            updateSellerStmt.setString(5, seller.getPhoneNumber());
            updateSellerStmt.setString(6, seller.getState());
            updateSellerStmt.setString(7, seller.getStoreId());
            updateSellerStmt.setInt(8, seller.getId());
            updateSellerStmt.executeUpdate();
    
            connection.commit();
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            Printer.printError("updateSeller: " + e.getMessage());
        }
    }    
}
