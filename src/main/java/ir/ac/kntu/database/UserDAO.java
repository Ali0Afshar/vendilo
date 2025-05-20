package ir.ac.kntu.database;

import java.sql.*;

import ir.ac.kntu.Printer;

public class UserDAO {
    public static int addUser(String type, String password) {
        String sql = "INSERT INTO users (type, password) VALUES (?, ?)";

        try (Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, type);
            statement.setString(2, password);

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
