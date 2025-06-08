package ir.ac.kntu.database;

import java.sql.*;
import java.time.Instant;

import ir.ac.kntu.enums.SubscriptionPlan;
import ir.ac.kntu.models.VendiloPlus;
import ir.ac.kntu.util.Calendar;
import ir.ac.kntu.util.Printer;

public class VendiloPlusDAO {
    public static VendiloPlus getSubscriptionById(int customerId) {
        String sql = "SELECT * FROM vendilo_plus WHERE customer_id = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            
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
}
