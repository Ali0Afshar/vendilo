package ir.ac.kntu.database;

import java.sql.*;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.enums.RequestStatus;
import ir.ac.kntu.enums.SupportTicketType;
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
