package ir.ac.kntu.database;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.OrderIssue;
import ir.ac.kntu.Printer;
import ir.ac.kntu.RequestStatus;
import ir.ac.kntu.SupportTicket;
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

    public static List<SupportTicket> getAllTickets() {
        List<SupportTicket> tickets = new ArrayList<>();

        String sql = "SELECT * FROM support_ticket ORDER BY create_at DESC";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                int customerId = resultSet.getInt("customer_id");
                int supporterId = resultSet.getInt("supporter_id");
                String titleStr = resultSet.getString("title");
                String userMessage = resultSet.getString("user_message");
                String supportMessage = resultSet.getString("support_message");
                String statusStr = resultSet.getString("status");
                String createdAtStr = resultSet.getString("create_at");
                String answeredAtStr = resultSet.getString("answer_at");

                OrderIssue title = OrderIssue.valueOf(titleStr.toUpperCase());
                RequestStatus status = RequestStatus.valueOf(statusStr.toUpperCase());

                Instant createAt = Instant.parse(createdAtStr);
                Instant answerAt = (answeredAtStr != null) ? Instant.parse(answeredAtStr) : null;

                SupportTicket ticket = new SupportTicket(id, customerId, supporterId, title,
                    userMessage, status, createAt, answerAt, supportMessage);

                tickets.add(ticket);
            }

        } catch (SQLException e) {
            Printer.printError("getAllTickets -> " + e.getMessage());
        }

        return tickets;
    }
}
