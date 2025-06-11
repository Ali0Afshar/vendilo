package ir.ac.kntu.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.enums.SellerStatus;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.Manager;
import ir.ac.kntu.models.Seller;
import ir.ac.kntu.models.Supporter;
import ir.ac.kntu.models.User;
import ir.ac.kntu.util.Printer;

public class ManagerDAO {
    public static boolean isExistUsername(String username) {
        String sql = "SELECT * FROM manager WHERE username = ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return true;
            }
        } catch (SQLException e) {
            Printer.printError("isExistUsername -> " + e.getMessage());
        }

        return false;
    }

    public static Manager isValidLogin(String username, String password) {
        String sql = """
                SELECT u.id, m.created_by
                FROM user u
                JOIN manager m ON u.id = m.user_id
                WHERE m.username = ? AND u.password = ?""";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
    
            statement.setString(1, username);
            statement.setString(2, password);
    
            ResultSet resultSet = statement.executeQuery();
    
            if (resultSet.next()) {
                int managerId = resultSet.getInt("id");
                int createBy = resultSet.getInt("created_by");
    
                Manager manager = new Manager(managerId, username, password, createBy);
    
                return manager;
            }
    
        } catch (SQLException e) {
            Printer.printError("isValidLogin -> " + e.getMessage());
        }
    
        return null;
    }

    public static List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
    
        String sql = "SELECT id, type, password FROM user";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
    
            while (rs.next()) {
                int userId = rs.getInt("id");
                String type = rs.getString("type");
                String password = rs.getString("password");
    
                switch (type.toLowerCase()) {
                    case "customer" -> users.add(loadCustomer(connection, userId, password));
                    case "seller" -> users.add(loadSeller(connection, userId, password));
                    case "supporter" -> users.add(loadSupporter(connection, userId, password));
                    case "manager" -> users.add(loadManager(connection, userId, password));
                    default -> {}
                }
            }
        } catch (SQLException e) {
            Printer.printError("getAllUsers -> " + e.getMessage());
        }
    
        return users;
    }

    private static Customer loadCustomer(Connection connection, int userId, String password) throws SQLException {
        String sql = "SELECT email, first_name, last_name, phone_number FROM customer WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Customer(userId, rs.getString("first_name"), rs.getString("last_name"),
                        rs.getString("email"), rs.getString("phone_number"), password);
            }
        }
        return null;
    }

    private static Seller loadSeller(Connection connection, int userId, String password) throws SQLException {
        String sql = "SELECT * FROM seller WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Seller(userId, password,
                        rs.getString("first_name"), rs.getString("last_name"),
                        rs.getString("store_title"), rs.getString("national_code"),
                        rs.getString("phone_number"), rs.getString("state"),
                        rs.getString("store_id"), SellerStatus.valueOf(rs.getString("status").toUpperCase()),
                        rs.getString("rejection_reason"));
            }
        }
        return null;
    }

    private static Supporter loadSupporter(Connection connection, int userId, String password) throws SQLException {
        String sql = "SELECT name, username FROM supporter WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Supporter(userId, rs.getString("name"), rs.getString("username"), password);
            }
        }
        return null;
    }

    private static Manager loadManager(Connection connection, int userId, String password) throws SQLException {
        String sql = "SELECT username, created_by FROM manager WHERE user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Manager(userId, password,
                        rs.getString("username"), rs.getInt("created_by"));
            }
        }
        return null;
    }
}
