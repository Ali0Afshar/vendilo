package ir.ac.kntu.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.enums.RequestStatus;
import ir.ac.kntu.enums.SupportTicketType;
import ir.ac.kntu.models.SupportTicket;
import ir.ac.kntu.util.Printer;

public class HelperCustomerDAO {
    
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

    public static List<SupportTicket> getTicketsByCustomerId(int customerId) {
        List<SupportTicket> tickets = new ArrayList<>();

        String query = "SELECT * FROM support_ticket WHERE customer_id = ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setInt(1, customerId);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                int supporterId = resultSet.getInt("supporter_id");
                boolean supporterIdIsNull = resultSet.wasNull();
                String statusStr = resultSet.getString("status");
                RequestStatus status = RequestStatus.valueOf(statusStr.toUpperCase());
                String titleStr = resultSet.getString("title");
                SupportTicketType title = SupportTicketType.valueOf(titleStr.toUpperCase());
                String userMessage = resultSet.getString("user_message");
                String supportMessage = resultSet.getString("support_message");
                Instant createAt = Instant.parse(resultSet.getString("create_at"));

                String answerAtStr = resultSet.getString("answer_at");
                Instant answerAt = null;
                if (answerAtStr != null) {
                    answerAt = Instant.parse(answerAtStr);
                }

                SupportTicket ticket = new SupportTicket(id, customerId, supporterIdIsNull ? -1 : supporterId,
                        title, userMessage, status, createAt, answerAt, supportMessage);

                tickets.add(ticket);
            }

        } catch (SQLException | IllegalArgumentException e) {
            Printer.printError("getTicketsByCustomerId -> " + e.getMessage());
        }

        return tickets;
    }

    public static SupportTicket getTicketById(int id) {
        String query = "SELECT * FROM support_ticket WHERE id = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setInt(1, id);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                int supporterId = resultSet.getInt("supporter_id");
                int customerId = resultSet.getInt("customer_id");
                boolean supporterIdIsNull = resultSet.wasNull();
                String statusStr = resultSet.getString("status");
                RequestStatus status = RequestStatus.valueOf(statusStr.toUpperCase());
                String titleStr = resultSet.getString("title");
                SupportTicketType title = SupportTicketType.valueOf(titleStr.toUpperCase());
                String userMessage = resultSet.getString("user_message");
                String supportMessage = resultSet.getString("support_message");
                Instant createAt = Instant.parse(resultSet.getString("create_at"));

                String answerAtStr = resultSet.getString("answer_at");
                Instant answerAt = null;
                if (answerAtStr != null) {
                    answerAt = Instant.parse(answerAtStr);
                }

                return new SupportTicket(id, customerId, supporterIdIsNull ? -1 : supporterId,
                        title, userMessage, status, createAt, answerAt, supportMessage);
            }

        } catch (SQLException | IllegalArgumentException e) {
            Printer.printError("getTicketById -> " + e.getMessage());
        }

        return null;
    }

    public static void addSupportTicket(int customerId, SupportTicket ticket) {
        String sql = "INSERT INTO support_ticket " +
                "(customer_id, supporter_id, status, create_at, answer_at, title, user_message, support_message) " +
                "VALUES (?, NULL, ?, ?, NULL, ?, ?, NULL)";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);
            statement.setString(2, ticket.getStatus().name().toLowerCase());
            statement.setString(3, ticket.getCreateAt().toString());
            statement.setString(4, ticket.getTitle().name().toLowerCase());
            statement.setString(5, ticket.getDescription());

            statement.executeUpdate();

        } catch (SQLException e) {
            Printer.printError("inserting support ticket: " + e.getMessage());
        }
    }

}
