package ir.ac.kntu.database;

import java.sql.*;
import java.time.Instant;

import ir.ac.kntu.enums.SubscriptionPlan;
import ir.ac.kntu.models.VendiloPlus;
import ir.ac.kntu.util.Calendar;
import ir.ac.kntu.util.Printer;

public class VendiloPlusDAO {
    public static VendiloPlus getSubscriptionById(int customerId) {
        try (Connection connection = Database.getConnection()) {
            return getSubscriptionById(connection, customerId);
        } catch (SQLException e) {
            Printer.printError("getSubscriptionById -> " + e.getMessage());
        }
    
        return null;
    }    

    public static VendiloPlus getSubscriptionById(Connection connection, int customerId) {
        String sql = "SELECT * FROM vendilo_plus WHERE customer_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, customerId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                String end = resultSet.getString("end_date");
                Instant endDate = Instant.parse(end);

                if (Calendar.now().isAfter(endDate)) {
                    return null;
                }

                String start = resultSet.getString("start_date");
                Instant startDate = Instant.parse(start);
                String planStr = resultSet.getString("subscription_plan").toUpperCase();
                SubscriptionPlan plan = SubscriptionPlan.valueOf(planStr);
                return new VendiloPlus(startDate, plan);
            }
        } catch (SQLException e) {
            Printer.printError("getSubscriptionById -> " + e.getMessage());
        }

        return null;
    }

    public static boolean addOrUpdateVendiloPlus(int customerId, VendiloPlus vendiloPlus) {
        String selectSql = "SELECT COUNT(*) FROM vendilo_plus WHERE customer_id = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement selectStmt = connection.prepareStatement(selectSql)) {

            selectStmt.setInt(1, customerId);
            try (ResultSet rs = selectStmt.executeQuery()) {
                rs.next();
                int count = rs.getInt(1);

                if (count > 0) {
                    return updateSubscription(connection, customerId, vendiloPlus);
                } else {
                    return insertSubscription(connection, customerId, vendiloPlus);
                }
            }
        } catch (SQLException e) {
            Printer.printError("addOrUpdateVendiloPlus -> " + e.getMessage());
        }

        return false;
    }

    private static boolean updateSubscription(Connection connection, int customerId, VendiloPlus vendiloPlus)
            throws SQLException {
        String updateSql = "UPDATE vendilo_plus SET start_date = ?, end_date = ?, subscription_plan = ? WHERE customer_id = ?";

        try (PreparedStatement updateStmt = connection.prepareStatement(updateSql)) {
            updateStmt.setString(1, vendiloPlus.getStartDate().toString());
            updateStmt.setString(2, vendiloPlus.getEndDate().toString());
            updateStmt.setString(3, vendiloPlus.getPlan().name().toLowerCase());
            updateStmt.setInt(4, customerId);
            return updateStmt.executeUpdate() > 0;
        }
    }

    private static boolean insertSubscription(Connection connection, int customerId, VendiloPlus vendiloPlus)
            throws SQLException {
        String insertSql = "INSERT INTO vendilo_plus (customer_id, start_date, end_date, subscription_plan) VALUES (?, ?, ?, ?)";

        try (PreparedStatement insertStmt = connection.prepareStatement(insertSql)) {
            insertStmt.setInt(1, customerId);
            insertStmt.setString(2, vendiloPlus.getStartDate().toString());
            insertStmt.setString(3, vendiloPlus.getEndDate().toString());
            insertStmt.setString(4, vendiloPlus.getPlan().name().toLowerCase());
            return insertStmt.executeUpdate() > 0;
        }
    }
}
