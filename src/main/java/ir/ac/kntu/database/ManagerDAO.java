package ir.ac.kntu.database;

import java.sql.*;

import ir.ac.kntu.models.Manager;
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
}
