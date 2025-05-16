package ir.ac.kntu.database;

import java.sql.*;

import ir.ac.kntu.Customer;
import ir.ac.kntu.Printer;
import ir.ac.kntu.Seller;
import ir.ac.kntu.Supporter;
import ir.ac.kntu.User;

public class UserDAO {
    public static int addUser(User user) {
        String sql = "INSERT INTO users (type, password) VALUES (?, ?)";
        String type;

        if (user instanceof Customer) {
            type = "customer";
        } else if (user instanceof Seller) {
            type = "seller";
        } else if (user instanceof Supporter) {
            type = "supporter";
        } else {
            throw new IllegalArgumentException("Unknown user type");
        }

        try (Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, type);
            statement.setString(2, user.getPassword());

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating user failed, no rows affected.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    throw new SQLException("Creating user failed, no ID obtained.");
                }
            }

        } catch (SQLException e) {
            Printer.printError("inserting user -> " + e.getMessage());
            return -1;
        }
    }
}
