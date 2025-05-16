package ir.ac.kntu.database;

import java.sql.*;

import ir.ac.kntu.Customer;
import ir.ac.kntu.Printer;

public class CustomerDAO {
    public static boolean addCustomer(Customer customer) {
        int userId = UserDAO.addUser(customer);
        if (userId == -1) {
            Printer.printError("Failed to insert user.");
            return false;
        }

        customer.setId(userId);

        String sql = "INSERT INTO customers (user_id, first_name, last_name, email, phone) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customer.getId());
            statement.setString(2, customer.getFirstName());
            statement.setString(3, customer.getLastName());
            statement.setString(4, customer.getEmail());
            statement.setString(5, customer.getPhoneNumber());

            int rows = statement.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            Printer.printError("inserting customer: " + e.getMessage());
            return false;
        }
    }
}
