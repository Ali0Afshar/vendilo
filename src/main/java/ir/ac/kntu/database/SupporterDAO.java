package ir.ac.kntu.database;

import java.sql.*;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ir.ac.kntu.enums.RequestStatus;
import ir.ac.kntu.enums.SupportTicketType;
import ir.ac.kntu.models.Order;
import ir.ac.kntu.models.Product;
import ir.ac.kntu.models.SupportTicket;
import ir.ac.kntu.models.Supporter;
import ir.ac.kntu.util.Calendar;
import ir.ac.kntu.util.Printer;

public class SupporterDAO {
    public static boolean addSupporter(Supporter supporter) {
        int userId = UserDAO.addUser("supporter", supporter.getPassword());
        if (userId == -1) {
            Printer.printError("Failed to insert user.");
            return false;
        }
    
        String sql = "INSERT INTO supporter (user_id, name, username) VALUES (?, ?, ?)";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
    
            statement.setInt(1, userId);
            statement.setString(2, supporter.getName());
            statement.setString(3, supporter.getUsername());
    
            int rows = statement.executeUpdate();
            return rows > 0;
    
        } catch (SQLException e) {
            Printer.printError("addSupporter -> " + e.getMessage());
        }
        
        return false;
    }
    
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
                SELECT u.id, u.password, u.is_blocked, s.name, s.username
                FROM user u
                JOIN supporter s ON u.id = s.user_id
                WHERE s.username = ? AND u.password = ?""";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
    
            statement.setString(1, username);
            statement.setString(2, password);
    
            ResultSet resultSet = statement.executeQuery();
    
            if (resultSet.next()) {
                int supporterId = resultSet.getInt("id");
                String name = resultSet.getString("name");
                String pwd = resultSet.getString("password");
                boolean isBlocked = resultSet.getBoolean("is_blocked");
                List<SupportTicketType> allowedTicket = getAllowedTicketsForSupporter(connection, supporterId);
    
                Supporter supporter = new Supporter(supporterId, name, username, pwd, allowedTicket, isBlocked);
    
                return supporter;
            }
    
        } catch (SQLException e) {
            Printer.printError("Supporter isValidLogin -> " + e.getMessage());
        }
    
        return null;
    }

    public static List<SupportTicketType> getAllowedTicketsForSupporter(Connection connection, int supporterId) {
        List<SupportTicketType> allowedRequests = new ArrayList<>();
    
        String sql = """
            SELECT request_type
            FROM supporter_allowed_request
            WHERE supporter_id = ?""";
    
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, supporterId);
            ResultSet resultSet = statement.executeQuery();
    
            while (resultSet.next()) {
                String typeStr = resultSet.getString("request_type").toUpperCase();
                allowedRequests.add(SupportTicketType.valueOf(typeStr));
            }
    
        } catch (SQLException e) {
            Printer.printError("getAllowedRequestsForSupporter -> " + e.getMessage());
        }
    
        return allowedRequests;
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

    public static boolean answerTicket(int ticketId, int supporterId, String replyMessage, Instant answerAt) {
        String sql = """
                UPDATE support_ticket
                SET supporter_id = ?,
                    status = ?,
                    support_message = ?,
                    answer_at = ?
                WHERE id = ?""";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, supporterId);
            statement.setString(2, RequestStatus.IN_PROGRESS.name().toLowerCase());
            statement.setString(3, replyMessage);
            statement.setString(4, answerAt.toString());
            statement.setInt(5, ticketId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            Printer.printError("answerTicket -> " + e.getMessage());
        }

        return false;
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

    public static List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();

        String sql = """
                SELECT * FROM "order"
                ORDER BY created_at DESC""";

        try (Connection conn = Database.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int customerId = rs.getInt("customer_id");
                double totalPrice = rs.getDouble("total_price");
                double shippingCost = rs.getDouble("shipping_cost");
                Instant createdAt = Instant.parse(rs.getString("created_at"));

                String title = rs.getString("address_title");
                String state = rs.getString("address_state");
                String city = rs.getString("address_city");
                String desc = rs.getString("address_description");

                Order order = new Order(id, customerId, totalPrice, shippingCost, createdAt, title, state, city, desc);

                List<Product> products = ProductDAO.fetchOrderProducts(conn, id);
                order.setProducts(products);

                orders.add(order);
            }

        } catch (SQLException e) {
            Printer.printError("getAllOrders -> " + e.getMessage());
        }

        return orders;
    }

    public static List<Order> getFilteredOrders(Instant startDate, Instant endDate, String email) {
        List<Order> orders = new ArrayList<>();
    
        String sql = """
            SELECT o.* FROM "order" o
            JOIN customer c ON o.customer_id = c.user_id
            WHERE
                (? IS NULL OR c.email = ?) AND
                (? IS NULL OR o.created_at >= ?) AND
                (? IS NULL OR o.created_at <= ?)
            ORDER BY o.created_at DESC""";
    
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.setString(2, email);
            statement.setString(3, startDate != null ? startDate.toString() : null);
            statement.setString(4, startDate != null ? startDate.toString() : null);
            statement.setString(5, endDate != null ? endDate.toString() : null);
            statement.setString(6, endDate != null ? endDate.toString() : null);
    
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                int customerId = resultSet.getInt("customer_id");
                double totalPrice = resultSet.getDouble("total_price");
                double shippingCost = resultSet.getDouble("shipping_cost");
                Instant createdAt = Instant.parse(resultSet.getString("created_at"));

                String title = resultSet.getString("address_title");
                String state = resultSet.getString("address_state");
                String city = resultSet.getString("address_city");
                String desc = resultSet.getString("address_description");

                Order order = new Order(id, customerId, totalPrice, shippingCost, createdAt, title, state, city, desc);
    
                List<Product> products = ProductDAO.fetchOrderProducts(connection, id);
                order.setProducts(products);

                orders.add(order);
            }
        } catch (SQLException e) {
            Printer.printError("getFilteredOrders -> " + e.getMessage());
        }
    
        return orders;
    }

    public static void updateSupporter(Supporter supporter) {
        String updateUserSql = "UPDATE user SET password = ? WHERE id = ?";
        String updateSupporterSql = "UPDATE supporter SET name = ?, username = ? WHERE user_id = ?";
        String deleteOldRequestsSql = "DELETE FROM supporter_allowed_request WHERE supporter_id = ?";
        String insertRequestSql = "INSERT INTO supporter_allowed_request (supporter_id, request_type) VALUES (?, ?)";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement updateUserStmt = connection.prepareStatement(updateUserSql);
             PreparedStatement updateSupporterStmt = connection.prepareStatement(updateSupporterSql);
             PreparedStatement deleteOldRequestsStmt = connection.prepareStatement(deleteOldRequestsSql);
             PreparedStatement insertRequestStmt = connection.prepareStatement(insertRequestSql)) {
    
            connection.setAutoCommit(false);
    
            updateUserStmt.setString(1, supporter.getPassword());
            updateUserStmt.setInt(2, supporter.getId());
            updateUserStmt.executeUpdate();
    
            updateSupporterStmt.setString(1, supporter.getName());
            updateSupporterStmt.setString(2, supporter.getUsername());
            updateSupporterStmt.setInt(3, supporter.getId());
            updateSupporterStmt.executeUpdate();
    
            deleteOldRequestsStmt.setInt(1, supporter.getId());
            deleteOldRequestsStmt.executeUpdate();
    
            for (SupportTicketType type : supporter.getAllowedTicket()) {
                insertRequestStmt.setInt(1, supporter.getId());
                insertRequestStmt.setString(2, type.name().toLowerCase());
                insertRequestStmt.executeUpdate();
            }
    
            connection.commit();
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            Printer.printError("updateSupporter: " + e.getMessage());
        }
    }    

    public static void autoRespondToOldTickets() {
        String sql = """
            UPDATE support_ticket
            SET support_message = 'Our colleagues will contact you soon.',
                answer_at = ?,
                status = ?
            WHERE support_message IS NULL AND create_at <= ?;""";
    
        Instant now = Calendar.now();
        Instant deadline = now.minus(Duration.ofHours(24));
    
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
    
            stmt.setString(1, now.toString());
            stmt.setString(2, RequestStatus.IN_PROGRESS.name().toLowerCase());
            stmt.setString(3, deadline.toString());
    
            stmt.executeUpdate();
    
        } catch (SQLException e) {
            Printer.printError("autoRespondToOldTickets: " + e.getMessage());
        }
    }
}
