package ir.ac.kntu.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.Customer;
import ir.ac.kntu.util.Printer;

public class CustomerDAO {
    public static boolean isExistEmail(String email) {
        String sql = "SELECT * FROM customer WHERE email = ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return true;
            }
        } catch (SQLException e) {
            Printer.printError("customer -> " + e.getMessage());
        }

        return false;
    }

    public static boolean isExistPhoneNumber(String phoneNumber) {
        String sql = "SELECT * FROM customer WHERE phone_number = ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, phoneNumber);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return true;
            }
        } catch (SQLException e) {
            Printer.printError("customer -> " + e.getMessage());
        }

        return false;
    }

    public static boolean addCustomer(Customer customer) {
        int userId = UserDAO.addUser("customer", customer.getPassword());
        if (userId == -1) {
            Printer.printError("Failed to insert user.");
            return false;
        }

        String sql = "INSERT INTO customer (user_id, first_name, last_name, email, phone_number) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setString(2, customer.getFirstName());
            statement.setString(3, customer.getLastName());
            statement.setString(4, customer.getEmail());
            statement.setString(5, customer.getPhoneNumber());

            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            Printer.printError("inserting customer: " + e.getMessage());
            return false;
        }
    }

    public static boolean isValidCustomerLogin(String username, String password) {
        String sql = "SELECT u.id " +
                "FROM user u " +
                "JOIN customer c ON u.id = c.user_id " +
                "WHERE (c.email = ? OR c.phone_number = ?) AND u.password = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            statement.setString(2, username);
            statement.setString(3, password);

            ResultSet resultSet = statement.executeQuery();

            return resultSet.next();

        } catch (SQLException e) {
            Printer.printError("Login -> " + e.getMessage());
        }

        return false;
    }

    public static Customer getCustomerByUsername(String username) {
        String sql = """
                SELECT
                    c.user_id,
                    c.email,
                    c.phone_number,
                    c.first_name,
                    c.last_name,
                    u.password,
                    u.is_blocked
                FROM customer c
                JOIN user u ON c.user_id = u.id
                WHERE c.email = ? OR c.phone_number = ?""";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            statement.setString(2, username);

            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                int userId = resultSet.getInt("user_id");
                String email = resultSet.getString("email");
                String phoneNumber = resultSet.getString("phone_number");
                String firstName = resultSet.getString("first_name");
                String lastName = resultSet.getString("last_name");
                String password = resultSet.getString("password");
                boolean isBlocked = resultSet.getBoolean("is_blocked");

                return new Customer(userId, firstName, lastName, email, phoneNumber, password, isBlocked);
            }

        } catch (SQLException e) {
            System.out.println("Error fetching customer: " + e.getMessage());
        }

        return null;
    }

    public static void updateCustomer(Customer customer) {
        String updateUserSql = "UPDATE user SET password = ? WHERE id = ?";
        String updateCustomerSql = "UPDATE customer SET first_name = ?, last_name = ?, email = ?, phone_number = ? WHERE user_id = ?";
    
        try (Connection connection = Database.getConnection();
            PreparedStatement updateUserStmt = connection.prepareStatement(updateUserSql);
            PreparedStatement updateCustomerStmt = connection.prepareStatement(updateCustomerSql)) {
                connection.setAutoCommit(false);
    
            updateUserStmt.setString(1, customer.getPassword());
            updateUserStmt.setInt(2, customer.getId());
            updateUserStmt.executeUpdate();
    
            updateCustomerStmt.setString(1, customer.getFirstName());
            updateCustomerStmt.setString(2, customer.getLastName());
            updateCustomerStmt.setString(3, customer.getEmail());
            updateCustomerStmt.setString(4, customer.getPhoneNumber());
            updateCustomerStmt.setInt(5, customer.getId());
            updateCustomerStmt.executeUpdate();
    
            connection.commit();
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            Printer.printError("updateCustomer: " + e.getMessage());
        }
    }    
    
    public static List<Integer> getAllCustomerIds() {
        List<Integer> ids = new ArrayList<>();
    
        String sql = "SELECT id FROM user WHERE type = 'customer'";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
    
            while (rs.next()) {
                ids.add(rs.getInt("id"));
            }
    
        } catch (SQLException e) {
            Printer.printError("getAllCustomerIds: " + e.getMessage());
        }
    
        return ids;
    }
        
    public static void increaseWalletBalance(int walletId, double amount) {
        String sql = "UPDATE wallet SET balance = balance + ? WHERE id = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDouble(1, amount);
            statement.setInt(2, walletId);
            statement.executeUpdate();
        } catch (SQLException e) {
            Printer.printError("increase wallet balance: " + e.getMessage());
        }
    }

    public static void updateCustomerField(int customerId, String fieldName, String newValue) {
        String sql = "UPDATE customer SET " + fieldName + " = ? WHERE user_id = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, newValue);
            statement.setInt(2, customerId);

            statement.executeUpdate();

        } catch (SQLException e) {
            Printer.printError("updateField -> " + e.getMessage());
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
}
