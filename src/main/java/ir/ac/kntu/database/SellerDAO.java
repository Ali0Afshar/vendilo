package ir.ac.kntu.database;

import java.sql.*;

import ir.ac.kntu.Printer;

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
}
