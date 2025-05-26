package ir.ac.kntu.database;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.Printer;
import ir.ac.kntu.Transaction;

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

    public static void addTransaction(int userId, double amount) {
        String sql = "INSERT INTO `transaction` (user_id, amount, date) VALUES (?, ?, ?)";
    
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
    
            statement.setInt(1, userId);
            statement.setDouble(2, amount);
            statement.setString(3, Instant.now().toString());
    
            statement.executeUpdate();
    
        } catch (SQLException e) {
            System.out.println("inserting transaction: " + e.getMessage());
        }
    }

    public static List<Transaction> getTransactions(int userId) {
    List<Transaction> transactions = new ArrayList<>();
    String sql = "SELECT id, user_id, amount, date FROM `transaction` WHERE user_id = ?";

    try (Connection connection = Database.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setInt(1, userId);
        ResultSet resultSet = statement.executeQuery();

        while (resultSet.next()) {
            int id = resultSet.getInt("id");
            double amount = resultSet.getDouble("amount");
            String dateString = resultSet.getString("date");
            Instant createdAt = Instant.parse(dateString);

            Transaction transaction = new Transaction(id, userId, amount, createdAt);

            transactions.add(transaction);
        }

    } catch (SQLException e) {
        System.out.println("fetching transactions: " + e.getMessage());
    }

    return transactions;
}

}
