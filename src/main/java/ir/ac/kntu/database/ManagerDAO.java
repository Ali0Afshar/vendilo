package ir.ac.kntu.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.enums.SellerStatus;
import ir.ac.kntu.enums.SupportTicketType;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.CustomerSummary;
import ir.ac.kntu.models.Manager;
import ir.ac.kntu.models.ManagerMessage;
import ir.ac.kntu.models.Seller;
import ir.ac.kntu.models.SellerSummary;
import ir.ac.kntu.models.Supporter;
import ir.ac.kntu.models.User;
import ir.ac.kntu.models.VendiloPlus;
import ir.ac.kntu.util.Printer;

public class ManagerDAO {
    public static boolean addManager(Manager manager) {
        int userId = UserDAO.addUser("manager", manager.getPassword());
        if (userId == -1) {
            Printer.printError("Failed to insert user.");
            return false;
        }
    
        String sql = "INSERT INTO manager (user_id, username, created_by) VALUES (?, ?, ?)";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
    
            statement.setInt(1, userId);
            statement.setString(2, manager.getUsername());
            if (manager.getCreatedBy() != null) {
                statement.setInt(3, manager.getCreatedBy());
            } else {
                statement.setNull(3, java.sql.Types.INTEGER);
            }
    
            int rows = statement.executeUpdate();
            return rows > 0;
    
        } catch (SQLException e) {
            Printer.printError("addManager -> " + e.getMessage());
        }

        return false;
    }
    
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
                SELECT u.id, u.is_blocked, m.created_by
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
                boolean isBlocked = resultSet.getBoolean("is_blocked");
    
                Manager manager = new Manager(managerId, username, password, createBy, isBlocked);
    
                return manager;
            }
    
        } catch (SQLException e) {
            Printer.printError("isValidLogin -> " + e.getMessage());
        }
    
        return null;
    }

    public static List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
    
        String sql = "SELECT id, type, password FROM user";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
    
            while (rs.next()) {
                int userId = rs.getInt("id");
                String type = rs.getString("type");
                String password = rs.getString("password");
    
                switch (type.toLowerCase()) {
                    case "customer" -> users.add(loadCustomer(connection, userId, password));
                    case "seller" -> users.add(loadSeller(connection, userId, password));
                    case "supporter" -> users.add(loadSupporter(connection, userId, password));
                    case "manager" -> users.add(loadManager(connection, userId, password));
                    default -> {}
                }
            }
        } catch (SQLException e) {
            Printer.printError("getAllUsers -> " + e.getMessage());
        }
    
        return users;
    }

    private static Customer loadCustomer(Connection connection, int userId, String password) throws SQLException {
        String sql = """
                SELECT c.email, c.first_name, c.last_name, c.phone_number, u.is_blocked
                FROM customer c
                JOIN user u ON c.user_id = u.id
                WHERE c.user_id = ?;""";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Customer(userId, rs.getString("first_name"), rs.getString("last_name"),
                        rs.getString("email"), rs.getString("phone_number"), password, rs.getBoolean("is_blocked"));
            }
        }
        return null;
    }

    private static Seller loadSeller(Connection connection, int userId, String password) throws SQLException {
        String sql = """
                SELECT s.*, u.is_blocked
                FROM seller s
                JOIN user u ON s.user_id = u.id
                WHERE s.user_id = ?;""";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Seller(userId, password,
                        rs.getString("first_name"), rs.getString("last_name"),
                        rs.getString("store_title"), rs.getString("national_code"),
                        rs.getString("phone_number"), rs.getString("state"),
                        rs.getString("store_id"), SellerStatus.valueOf(rs.getString("status").toUpperCase()),
                        rs.getString("rejection_reason"), rs.getBoolean("is_blocked"));
            }
        }
        return null;
    }

    private static Supporter loadSupporter(Connection connection, int userId, String password) throws SQLException {
        String sql = """
                SELECT s.name, s.username, u.is_blocked
                FROM supporter s
                JOIN user u ON s.user_id = u.id
                WHERE s.user_id = ?;""";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                List<SupportTicketType> allowedTicket = SupporterDAO.getAllowedTicketsForSupporter(connection, userId);
                return new Supporter(userId, rs.getString("name"), rs.getString("username"),
                        password, allowedTicket, rs.getBoolean("is_blocked"));
            }
        }
        return null;
    }

    private static Manager loadManager(Connection connection, int userId, String password) throws SQLException {
        String sql = """
                SELECT u.is_blocked, m.created_by, m.username
                FROM user u
                JOIN manager m ON u.id = m.user_id
                WHERE m.user_id = ?""";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Manager(userId, password,
                        rs.getString("username"), rs.getInt("created_by"), rs.getBoolean("is_blocked"));
            }
        }
        return null;
    }

    public static List<User> getFilteredUsers(List<String> types, String username) {
        List<User> users = new ArrayList<>();
    
        boolean filterByType = types != null && !types.isEmpty();
        boolean filterByUsername = username != null && !username.isEmpty();
    
        if (!filterByType && !filterByUsername) {
            return getAllUsers();
        }
    
        try (Connection connection = Database.getConnection()) {
            if (!filterByType || types.contains("customer")) {
                queryCustomers(connection, users, filterByUsername ? username : null);
            }
            if (!filterByType || types.contains("seller")) {
                querySellers(connection, users, filterByUsername ? username : null);
            }
            if (!filterByType || types.contains("supporter")) {
                querySupporters(connection, users, filterByUsername ? username : null);
            }
            if (!filterByType || types.contains("manager")) {
                queryManagers(connection, users, filterByUsername ? username : null);
            }
        } catch (SQLException e) {
            Printer.printError("getFilteredUsers -> " + e.getMessage());
        }
    
        return users;
    }
    
    private static void queryCustomers(Connection conn, List<User> users, String emailFilter) throws SQLException {
        String sql = """
            SELECT u.id, u.password, u.is_blocked, c.email, c.first_name, c.last_name, c.phone_number
            FROM user u
            JOIN customer c ON u.id = c.user_id
            """ + (emailFilter != null ? "WHERE c.email = ?" : "");
    
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (emailFilter != null) {
                stmt.setString(1, emailFilter);
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                users.add(new Customer(rs.getInt("id"),
                        rs.getString("first_name"), rs.getString("last_name"),
                        rs.getString("email"), rs.getString("phone_number"),
                        rs.getString("password"), rs.getBoolean("is_blocked")));
            }
        }
    }

    private static void querySellers(Connection conn, List<User> users, String storeIdFilter) throws SQLException {
        String sql = """
            SELECT u.id, u.password, u.is_blocked, s.*
            FROM user u
            JOIN seller s ON u.id = s.user_id
            """ + (storeIdFilter != null ? "WHERE s.store_id = ?" : "");
    
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (storeIdFilter != null) stmt.setString(1, storeIdFilter);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                users.add(new Seller(rs.getInt("id"), rs.getString("password"),
                rs.getString("first_name"), rs.getString("last_name"),
                rs.getString("store_title"), rs.getString("national_code"),
                rs.getString("phone_number"), rs.getString("state"),
                rs.getString("store_id"), SellerStatus.valueOf(rs.getString("status").toUpperCase()),
                rs.getString("rejection_reason"), rs.getBoolean("is_blocked")));
            }
        }
    }
    
    private static void querySupporters(Connection conn, List<User> users, String usernameFilter) throws SQLException {
        String sql = """
            SELECT u.id, u.password, u.is_blocked, s.name, s.username
            FROM user u
            JOIN supporter s ON u.id = s.user_id
            """ + (usernameFilter != null ? "WHERE s.username = ?" : "");

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (usernameFilter != null) stmt.setString(1, usernameFilter);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int supportId = rs.getInt("id");
                List<SupportTicketType> allowedTicket = SupporterDAO.getAllowedTicketsForSupporter(conn, supportId);
                users.add(new Supporter(
                    supportId, rs.getString("name"), rs.getString("username"),
                    rs.getString("password"), allowedTicket, rs.getBoolean("is_blocked")));
            }
        }
    }
    
    private static void queryManagers(Connection conn, List<User> users, String usernameFilter) throws SQLException {
        String sql = """
            SELECT u.id, u.password, u.is_blocked, m.username, m.created_by
            FROM user u
            JOIN manager m ON u.id = m.user_id
            """ + (usernameFilter != null ? "WHERE m.username = ?" : "");
    
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (usernameFilter != null) stmt.setString(1, usernameFilter);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                users.add(new Manager(rs.getInt("id"),
                    rs.getString("password"),rs.getString("username"),
                    rs.getInt("created_by"), rs.getBoolean("is_blocked")));
            }
        }
    }    

    public static void updateManager(Manager manager) {
        String updateUserSql = "UPDATE user SET password = ? WHERE id = ?";
        String updateManagerSql = "UPDATE manager SET username = ? WHERE user_id = ?";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement updateUserStmt = connection.prepareStatement(updateUserSql);
             PreparedStatement updateManagerStmt = connection.prepareStatement(updateManagerSql)) {

            connection.setAutoCommit(false);
    
            updateUserStmt.setString(1, manager.getPassword());
            updateUserStmt.setInt(2, manager.getId());
            updateUserStmt.executeUpdate();
    
            updateManagerStmt.setString(1, manager.getUsername());
            updateManagerStmt.setInt(2, manager.getId());
            updateManagerStmt.executeUpdate();
    
            connection.commit();
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            Printer.printError("updateManager: " + e.getMessage());
        }
    }

    public static Integer getCreatorOfManager(int managerId) {
        String sql = "SELECT created_by FROM manager WHERE user_id = ?";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
    
            statement.setInt(1, managerId);
            ResultSet resultSet = statement.executeQuery();
    
            if (resultSet.next()) {
                int createdBy = resultSet.getInt("created_by");
                return resultSet.wasNull() ? null : createdBy;
            }
    
        } catch (SQLException e) {
            Printer.printError("getCreatorOfManager -> " + e.getMessage());
        }
    
        return null;
    }    

    public static List<CustomerSummary> getCustomerSummaries() {
        String sql = """
            SELECT 
                c.user_id, c.first_name, c.last_name, c.email, c.phone_number,
                ABS(IFNULL(SUM(CASE 
                    WHEN t.amount < 0 AND datetime(t.date) >= datetime('now', '-1 month') 
                    THEN t.amount ELSE 0 END), 0)) AS total_negative_abs
            FROM customer c
            LEFT JOIN wallet w ON c.user_id = w.user_id
            LEFT JOIN `transaction` t ON w.id = t.wallet_id
            GROUP BY c.user_id""";

        List<CustomerSummary> result = new ArrayList<>();

        try (Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                int userId = rs.getInt("user_id");
                String firstName = rs.getString("first_name");
                String lastName = rs.getString("last_name");
                String email = rs.getString("email");
                String phoneNumber = rs.getString("phone_number");
                double totalNegativeAbs = rs.getDouble("total_negative_abs");

                CustomerSummary summary = new CustomerSummary(userId, firstName, lastName, email, phoneNumber, totalNegativeAbs);

                VendiloPlus plus = VendiloPlusDAO.getSubscriptionById(connection, userId);
                if (plus != null) {
                    summary.setVendiloPlus(plus);
                }

                result.add(summary);
            }

        } catch (SQLException e) {
            Printer.printError("getCustomerSummaries -> " + e.getMessage());
        }

        return result;
    }

    public static List<SellerSummary> getSellerSummaries() {
        String sql = """
            SELECT s.*, u.password, u.is_blocked,
                IFNULL(SUM(CASE 
                    WHEN t.amount > 0 AND datetime(t.date) >= datetime('now', '-1 month') 
                    THEN t.amount ELSE 0 END), 0) AS total_positive
            FROM seller s
            JOIN user u ON s.user_id = u.id
            LEFT JOIN wallet w ON s.user_id = w.user_id
            LEFT JOIN `transaction` t ON w.id = t.wallet_id
            GROUP BY s.user_id""";
    
        List<SellerSummary> result = new ArrayList<>();
    
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
    
            while (rs.next()) {
                int userId = rs.getInt("user_id");
                String password = rs.getString("password");
                boolean isBlocked = rs.getBoolean("is_blocked");
                String firstName = rs.getString("first_name");
                String lastName = rs.getString("last_name");
                String storeTitle = rs.getString("store_title");
                String nationalCode = rs.getString("national_code");
                String phoneNumber = rs.getString("phone_number");
                String state = rs.getString("state");
                String storeId = rs.getString("store_id");
                String statusStr = rs.getString("status");
                String rejectionReason = rs.getString("rejection_reason");
                SellerStatus status = SellerStatus.valueOf(statusStr.toUpperCase());
    
                Seller seller = new Seller(
                    userId, password, firstName, lastName, storeTitle, nationalCode,
                    phoneNumber, state, storeId, status, rejectionReason, isBlocked);
    
                double totalPositive = rs.getDouble("total_positive");
                SellerSummary summary = new SellerSummary(seller, totalPositive);
    
                result.add(summary);
            }
        } catch (SQLException e) {
            Printer.printError("getSellerSummaries -> " + e.getMessage());
        }
    
        return result;
    }    

    public static int insertManagerMessage(ManagerMessage msg) {
        String sql = "INSERT INTO manager_message (manager_id, title, message) VALUES (?, ?, ?)";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
    
            stmt.setInt(1, msg.getManagerId());
            stmt.setString(2, msg.getTitle());
            stmt.setString(3, msg.getMessage());
            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    throw new SQLException("Inserting manager message failed, no ID obtained.");
                }
            }
    
        } catch (SQLException e) {
            Printer.printError("insertManagerMessage: " + e.getMessage());
        }

        return -1;
    }    
}
