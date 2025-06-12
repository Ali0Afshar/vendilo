package ir.ac.kntu.database;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.Transaction;
import ir.ac.kntu.models.Wallet;
import ir.ac.kntu.util.Calendar;
import ir.ac.kntu.util.Printer;

public class UserDAO {
    public static int addUser(String type, String password) {
        String sql = "INSERT INTO user (type, password) VALUES (?, ?)";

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

    public static void addTransaction(int walletId, double amount) {
        String sql = "INSERT INTO `transaction` (wallet_id, amount, date) VALUES (?, ?, ?)";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, walletId);
            statement.setDouble(2, amount);
            statement.setString(3, Calendar.now().toString());

            statement.executeUpdate();

        } catch (SQLException e) {
            Printer.printError("inserting transaction: " + e.getMessage());
        }
    }

    public static List<Transaction> getTransactions(int walletId) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT id, wallet_id, amount, date FROM `transaction` WHERE wallet_id = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, walletId);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                double amount = resultSet.getDouble("amount");
                String dateString = resultSet.getString("date");
                Instant createdAt = Instant.parse(dateString);

                Transaction transaction = new Transaction(id, walletId, amount, createdAt);

                transactions.add(transaction);
            }

        } catch (SQLException e) {
            Printer.printError("fetching transactions: " + e.getMessage());
        }

        return transactions;
    }

    public static double getWalletBalance(int userId) {
        String sql = "SELECT balance FROM wallet WHERE user_id = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getDouble("balance");
            }

        } catch (SQLException e) {
            Printer.printError("fetching wallet balance: " + e.getMessage());
        }

        return 0.0;
    }

    public static boolean reduceAmountFromWallet(int walletId, double amount) {
        String sql = "UPDATE wallet SET balance = balance - ? WHERE id = ? AND balance >= ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDouble(1, amount);
            statement.setInt(2, walletId);
            statement.setDouble(3, amount);

            int rowsUpdated = statement.executeUpdate();

            return rowsUpdated > 0;

        } catch (SQLException e) {
            Printer.printError("Error decreasing wallet balance: " + e.getMessage());
        }

        return false;
    }

    public static List<Transaction> getTransactionsBetweenDates(int walletId, Instant start, Instant end) {
        List<Transaction> transactions = new ArrayList<>();

        String sql = "SELECT id, amount, date FROM `transaction` WHERE date >= ? AND date <= ? AND wallet_id = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, start.toString());
            statement.setString(2, end.toString());
            statement.setInt(3, walletId);

            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                double amount = resultSet.getDouble("amount");
                String dateStr = resultSet.getString("date");
                Instant date = Instant.parse(dateStr);

                Transaction transaction = new Transaction(id, walletId, amount, date);
                transactions.add(transaction);
            }

        } catch (SQLException e) {
            Printer.printError("fetching transactions: " + e.getMessage());
        }

        return transactions;
    }

    public static void updateUserPassword(int userId, String newPassword) {
        String sql = "UPDATE user SET password = ? WHERE id = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, newPassword);
            statement.setInt(2, userId);

            statement.executeUpdate();

        } catch (SQLException e) {
            Printer.printError("updateUserPassword -> " + e.getMessage());
        }
    }

    public static Wallet createWalletIfNotExists(int userId) {
        Wallet existing = findWalletByUserId(userId);

        if (existing != null) {
            return existing;
        }

        return createNewWallet(userId);
    }

    private static Wallet findWalletByUserId(int userId) {
        String sql = "SELECT id, balance FROM wallet WHERE user_id = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            ResultSet rs = statement.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("id");
                double balance = rs.getDouble("balance");
                return new Wallet(id, userId, balance);
            }
        } catch (SQLException e) {
            Printer.printError("find wallet -> " + e.getMessage());
        }

        return null;
    }

    private static Wallet createNewWallet(int userId) {
        String sql = "INSERT INTO wallet (user_id, balance) VALUES (?, ?)";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, userId);
            statement.setDouble(2, 0);

            int affectedRows = statement.executeUpdate();
            if (affectedRows == 0) {
                Printer.printError("Creating wallet failed, no rows affected.");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    return new Wallet(id, userId, 0);
                } else {
                    Printer.printError("Creating wallet failed, no ID obtained.");
                }
            }

        } catch (SQLException e) {
            Printer.printError("create wallet -> " + e.getMessage());
        }

        return null;
    }

    public static void updateBlockStatus(int userId, boolean isBlocked) {
        String sql = "UPDATE user SET is_blocked = ? WHERE id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBoolean(1, isBlocked);
            statement.setInt(2, userId);

            statement.executeUpdate();
        } catch (SQLException e) {
            Printer.printError("updateBlockStatus -> " + e.getMessage());
        }
    }
}
