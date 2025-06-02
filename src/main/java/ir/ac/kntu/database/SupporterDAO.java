package ir.ac.kntu.database;

import java.sql.*;

import ir.ac.kntu.Printer;
import ir.ac.kntu.Supporter;

public class SupporterDAO {
    public static boolean isExistUsername(String username) {
        String sql = "SELECT * FROM supporter WHERE username = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return true;
            }
        } catch (SQLException e) {
            Printer.printError("SupporterDAO isExistUsername -> " + e.getMessage());
        }

        return false;
    }

    public static Supporter isValidLogin(String username, String password) {
        String sql = """
            SELECT u.id, u.password, s.name, s.username
            FROM user u
            JOIN supporter s ON u.id = s.user_id
            WHERE s.username = ? AND u.password = ?""";

        try (Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            statement.setString(2, password);

            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                Supporter supporter = new Supporter(resultSet.getInt("id"), resultSet.getString("name"), username, password);

                return supporter;
            }

        } catch (SQLException e) {
            Printer.printError("Supporter isValidLogin -> " + e.getMessage());
        }

        return null;
    }
}
