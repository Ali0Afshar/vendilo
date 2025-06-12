package ir.ac.kntu.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import ir.ac.kntu.models.Product;
import ir.ac.kntu.util.Printer;

public class HelperProductDAO {
    
    public static void rateProduct(int customerId, int productId, int rate) {
        String insertSql = "INSERT INTO product_rating (customer_id, product_id, rating) VALUES (?, ?, ?)";

        String updateSql = """
                UPDATE product SET vote_count = vote_count + 1,
                average_rating = ((average_rating * vote_count + ?) / (vote_count + 1)) WHERE id = ?""";

        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);

            try (PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {
                insertStatement.setInt(1, customerId);
                insertStatement.setInt(2, productId);
                insertStatement.setInt(3, rate);
                insertStatement.executeUpdate();
            }

            try (PreparedStatement updateStatement = connection.prepareStatement(updateSql)) {
                updateStatement.setInt(1, rate);
                updateStatement.setInt(2, productId);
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

    public static void updateProductRating(Product product) {
        String sql = "SELECT vote_count, average_rating FROM product WHERE id = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, product.getId());
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                product.setVoteCount(resultSet.getInt("vote_count"));
                product.setAverageRating(resultSet.getDouble("average_rating"));
            }

        } catch (SQLException e) {
            Printer.printError("updateProductRatingFields -> " + e.getMessage());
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
