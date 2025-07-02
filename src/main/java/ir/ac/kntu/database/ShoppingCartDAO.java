package ir.ac.kntu.database;

import java.sql.*;

import ir.ac.kntu.util.Printer;

public class ShoppingCartDAO {
    public static boolean addToShoppingCart(int customerId, int productId, int count) {
        String sql = "INSERT INTO shopping_cart (customer_id, product_id, count) VALUES (?, ?, ?)";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);
            statement.setInt(2, productId);
            statement.setInt(3, count);

            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.out.println("addToShoppingCart -> " + e.getMessage());
            return false;
        }
    }

    public static double getTotalPriceOfShoppingCart(int customerId) {
        String sql = """
                SELECT COALESCE(SUM(p.price * sc.count), 0) AS total_price
                FROM shopping_cart sc
                JOIN product p ON sc.product_id = p.id
                WHERE sc.customer_id = ?
                """;

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getDouble(1);
            }

        } catch (SQLException e) {
            Printer.printError("calculating total price: " + e.getMessage());
        }

        return 0.0;
    }

    public static int getProductCountInShoppingCart(int customerId, int productId) {
        String sql = """
                SELECT count FROM shopping_cart
                WHERE customer_id = ? AND product_id = ?
                """;

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);
            statement.setInt(2, productId);

            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getInt("count");
            }

        } catch (SQLException e) {
            Printer.printError("fetching product count: " + e.getMessage());
        }

        return 0;
    }

    public static boolean updateProductCountInShoppingCart(int customerId, int productId, int newCount) {
        String sql = """
                UPDATE shopping_cart
                SET count = ?
                WHERE customer_id = ? AND product_id = ?
                """;

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, newCount);
            statement.setInt(2, customerId);
            statement.setInt(3, productId);

            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated > 0) {
                return true;
            }
        } catch (SQLException e) {
            Printer.printError("updating shopping cart: " + e.getMessage());
        }

        return false;
    }

    public static boolean clearShoppingCart(int customerId) {
        String sql = "DELETE FROM shopping_cart WHERE customer_id = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            Printer.printError("clearing shopping cart: " + e.getMessage());
        }

        return false;
    }
}
