package ir.ac.kntu.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import ir.ac.kntu.models.ProductRating;
import ir.ac.kntu.util.Calendar;
import ir.ac.kntu.util.Printer;

public class HelperProductDAO {
    
    public static void rateProduct(ProductRating productRating) {
        String insertSql = "INSERT INTO product_rating (customer_id, product_id, rating, comment, create_at) VALUES (?, ?, ?, ?, ?)";

        String updateSql = """
                UPDATE product SET vote_count = vote_count + 1,
                average_rating = ((average_rating * vote_count + ?) / (vote_count + 1)) WHERE id = ?""";

        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);

            try (PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {
                insertStatement.setInt(1, productRating.getCustomerId());
                insertStatement.setInt(2, productRating.getProductId());
                insertStatement.setInt(3, productRating.getRating());
                insertStatement.setString(4, productRating.getComment());
                insertStatement.setString(5, Calendar.now().toString());
                insertStatement.executeUpdate();
            }

            try (PreparedStatement updateStatement = connection.prepareStatement(updateSql)) {
                updateStatement.setInt(1, productRating.getRating());
                updateStatement.setInt(2, productRating.getProductId());
                updateStatement.executeUpdate();
            }

            connection.commit();
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            Printer.printError("Rating failed -> " + e.getMessage());
            try {
                Database.getConnection().rollback();
            } catch (SQLException ex) {
                Printer.printError("Rollback failed -> " + ex.getMessage());
            }
        }
    }

    public static boolean hasCustomerRated(int customerId, int productId) {
        String sql = "SELECT 1 FROM product_rating WHERE customer_id = ? AND product_id = ? LIMIT 1";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);
            statement.setInt(2, productId);

            ResultSet resultSet = statement.executeQuery();
            return resultSet.next();

        } catch (SQLException e) {
            Printer.printError("hasCustomerRated failed -> " + e.getMessage());
            return false;
        }
    }

    public static void updateProductStringField(int productId, String fieldName, String newValue) {
        String sql = "UPDATE product SET " + fieldName + " = ? WHERE id = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, newValue);
            statement.setInt(2, productId);

            statement.executeUpdate();

        } catch (SQLException e) {
            Printer.printError("updateField -> " + e.getMessage());
        }
    }

    public static void updateProductIntField(int productId, String fieldName, int newValue) {
        String sql = "UPDATE product SET " + fieldName + " = ? WHERE id = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, newValue);
            statement.setInt(2, productId);

            statement.executeUpdate();

        } catch (SQLException e) {
            Printer.printError("updateField -> " + e.getMessage());
        }
    }
}
