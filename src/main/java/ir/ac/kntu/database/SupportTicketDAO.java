package ir.ac.kntu.database;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ir.ac.kntu.enums.RequestStatus;
import ir.ac.kntu.enums.SupportTicketType;
import ir.ac.kntu.models.SupportTicket;
import ir.ac.kntu.util.Printer;

public class SupportTicketDAO {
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

    public static List<SupportTicket> getAllTickets(List<SupportTicketType> allowedTickets) {
        List<SupportTicket> tickets = new ArrayList<>();
        getAuthenticationRequests(tickets);

        if (allowedTickets == null || allowedTickets.isEmpty()) {
            return tickets;
        }

        String placeholders = allowedTickets.stream().map(t -> "?")
                .collect(Collectors.joining(", "));
        String sql = "SELECT * FROM support_ticket WHERE title IN (" + placeholders + ") ORDER BY create_at DESC";

        try (Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            for (int i = 0; i < allowedTickets.size(); i++) {
                statement.setString(i + 1, allowedTickets.get(i).name().toLowerCase());
            }

            ResultSet resultSet = statement.executeQuery();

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
                SupportTicketType title = SupportTicketType.valueOf(titleStr.toUpperCase());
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

    public static List<SupportTicket> getTicketsByFilters(List<SupportTicketType> allowedTickets, String status, String title) {
        List<SupportTicket> tickets = new ArrayList<>();
        getAuthenticationRequests(tickets);

        if (allowedTickets == null || allowedTickets.isEmpty()) {
            return tickets;
        }

        String placeholders = allowedTickets.stream().map(t -> "?").collect(Collectors.joining(", "));
        String sql = """
                SELECT * FROM support_ticket
                WHERE (? IS NULL OR status = ?) AND (? IS NULL OR title = ?) AND (title IN (""" + placeholders + """
                )) ORDER BY create_at DESC""";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setString(2, status);
            statement.setString(3, title);
            statement.setString(4, title);
            for (int i = 0; i < allowedTickets.size(); i++) {
                statement.setString(i + 5, allowedTickets.get(i).name().toLowerCase());
            }
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                int customerId = resultSet.getInt("customer_id");
                int supporterId = resultSet.getInt("supporter_id");
                String statusStr = resultSet.getString("status");
                String titleStr = resultSet.getString("title");
                String userMessage = resultSet.getString("user_message");
                String supportMessage = resultSet.getString("support_message");
                String createAtStr = resultSet.getString("create_at");
                String answerAtStr = resultSet.getString("answer_at");

                SupportTicket ticket = new SupportTicket(
                        id, customerId, supporterId,
                        SupportTicketType.valueOf(titleStr.toUpperCase()), userMessage,
                        RequestStatus.valueOf(statusStr.toUpperCase()),
                        Instant.parse(createAtStr),
                        answerAtStr != null ? Instant.parse(answerAtStr) : null, supportMessage);

                tickets.add(ticket);
            }

        } catch (SQLException e) {
            Printer.printError("getTicketsByFilters -> " + e.getMessage());
        }

        return tickets;
    }

    private static void getAuthenticationRequests(List<SupportTicket> tickets) {
        String sql = "SELECT * FROM seller WHERE status = 'registered'";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                int id = resultSet.getInt("user_id");
                String description = "First name: " + resultSet.getString("first_name") +
                "\nLast name: " + resultSet.getString("last_name") +
                "\nStore name: " + resultSet.getString("store_title") +
                "\nNational code" + resultSet.getString("national_code") +
                "\nPhone number: " + resultSet.getString("phone_number") +
                "\nState: " + resultSet.getString("state") +
                "\nStore id: " + resultSet.getString("store_id");
                SupportTicket ticket = new SupportTicket(id, SupportTicketType.AUTHENTICATION, description);

                tickets.add(ticket);
            }
        } catch (SQLException e) {
            Printer.printError("getAuthenticationRequests -> " + e.getMessage());
        }
    }

    public static boolean updateTicketStatus(int ticketId, String status) {
        String sql = """
                UPDATE support_ticket SET status = ? WHERE id = ?""";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status.toLowerCase());
            statement.setInt(2, ticketId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            Printer.printError("updateTicketStatus -> " + e.getMessage());
        }

        return false;
    }
}
