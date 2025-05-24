package ir.ac.kntu.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.Address;
import ir.ac.kntu.Customer;
import ir.ac.kntu.Printer;
import ir.ac.kntu.Product;
import ir.ac.kntu.ShoppingCart;
import ir.ac.kntu.util.Calendar;

public class CustomerDAO {
    public boolean isExistEmail(String email) {
        String sql = "SELECT * FROM customers WHERE email = ?";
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

    public boolean isExistPhoneNumber(String phoneNumber) {
        String sql = "SELECT * FROM customers WHERE phone = ?";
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

    public boolean addCustomer(String firstName,String lastName, String email, String phoneNumber, String password) {
        int userId = UserDAO.addUser("customer", password);
        if (userId == -1) {
            Printer.printError("Failed to insert user.");
            return false;
        }

        String sql = "INSERT INTO customers (user_id, first_name, last_name, email, phone) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setString(2, firstName);
            statement.setString(3, lastName);
            statement.setString(4, email);
            statement.setString(5, phoneNumber);

            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            Printer.printError("inserting customer: " + e.getMessage());
            return false;
        }
    }

    public boolean isValidCustomerLogin(String username, String password) {
        String sql = "SELECT u.id " +
                     "FROM users u " +
                     "JOIN customers c ON u.id = c.user_id " +
                     "WHERE (c.email = ? OR c.phone = ?) AND u.password = ?";
    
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

    public boolean addToShoppingCart(int customerId, int productId, int count) {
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

    public Customer getCustomerByUsername(String username) {
        String sql = "SELECT user_id FROM customers WHERE email = ? OR phone_number = ?";
    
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
                String address = resultSet.getString("address");
                Customer customer = new Customer(userId, firstName, lastName, email, phoneNumber, address);

                return customer;
            }
    
        } catch (SQLException e) {
            System.out.println("Error fetching user ID: " + e.getMessage());
        }
    
        return null;
    }

    public double getTotalPriceOfShoppingCart(int customerId) {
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
    
    public int getProductCountInShoppingCart(int customerId, int productId) {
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
    

    public boolean updateProductCountInShoppingCart(int customerId, int productId, int newCount) {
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
    
    public List<Address> getAddresses(int customerId) {
        String sql = "SELECT * FROM address WHERE user_id = ?";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
    
            statement.setInt(1, customerId);    
            ResultSet resultSet = statement.executeQuery();

            List<Address> addresses = new ArrayList<>();
    
            while (resultSet.next()) {
                addresses.add(new Address(resultSet.getInt("id"), customerId, resultSet.getString("title"), 
                resultSet.getString("state"), resultSet.getString("city"), 
                resultSet.getString("description")));
            }

            return addresses;
    
        } catch (SQLException e) {
            Printer.printError("fetching product count: " + e.getMessage());
        }
    
        return null;
    }

    public boolean reduceProductCount(int productId, int countToReduce) {
        String checkSql = "SELECT count FROM product WHERE id = ?";
        String updateSql = "UPDATE product SET count = count - ? WHERE id = ?";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement checkStatement = connection.prepareStatement(checkSql);
             PreparedStatement updateStatement = connection.prepareStatement(updateSql)) {
    
            checkStatement.setInt(1, productId);
            ResultSet rs = checkStatement.executeQuery();
    
            if (rs.next()) {
                updateStatement.setInt(1, countToReduce);
                updateStatement.setInt(2, productId);

                int rowsAffected = updateStatement.executeUpdate();
                return rowsAffected > 0;
            }
    
        } catch (SQLException e) {
            Printer.printError("reducing product count: " + e.getMessage());
        }
    
        return false;
    }
    
    public boolean clearShoppingCart(int customerId) {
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
