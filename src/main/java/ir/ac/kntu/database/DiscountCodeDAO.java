package ir.ac.kntu.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.DiscountCode;
import ir.ac.kntu.models.FixAmountDiscount;
import ir.ac.kntu.models.PercentageDiscount;
import ir.ac.kntu.util.Printer;

public class DiscountCodeDAO {
    public static List<DiscountCode> getDiscountCodeByCustomerId(int customerId) {
        List<DiscountCode> discountCodes = new ArrayList<>();

        String sql = """
                SELECT * FROM discount_code dc
                LEFT JOIN eligible_customer ec ON dc.id = ec.discount_id
                WHERE dc.is_global = 1 OR ec.customer_id = ?;
                """;

        try (Connection connection = Database.getConnection();
                PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String code = rs.getString("code");
                int count = rs.getInt("count");
                boolean isGlobal = rs.getBoolean("is_global");
                boolean isUnlimited = rs.getBoolean("is_unlimited");
                String type = rs.getString("type");
                double amount = rs.getDouble("amount");

                List<Integer> eligibleCustomers = getEligibleCustomers(connection, rs.getInt("id"));

                if ("PERCENTAGE".equals(type)) {
                    discountCodes.add(new PercentageDiscount(code, count, isGlobal, isUnlimited, eligibleCustomers, amount));
                } else if ("FIXED_AMOUNT".equals(type)) {
                    discountCodes.add(new FixAmountDiscount(code, count, isGlobal, isUnlimited, eligibleCustomers, amount));
                }
            }
        } catch (SQLException e) {
            Printer.printError("getDiscountCodeByCustomerId -> " + e.getMessage());
        }

        return discountCodes;
    }

    public static DiscountCode getDiscountCodeByCode(String code) {
        String sql = "SELECT * FROM discount_code WHERE code = ?;";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
    
            stmt.setString(1, code);
            ResultSet rs = stmt.executeQuery();
    
            if (rs.next()) {
                int id = rs.getInt("id");
                int count = rs.getInt("count");
                boolean isGlobal = rs.getBoolean("is_global");
                boolean isUnlimited = rs.getBoolean("is_unlimited");
                String type = rs.getString("type");
                double amount = rs.getDouble("amount");
    
                List<Integer> eligibleCustomers = getEligibleCustomers(connection, id);
    
                if ("PERCENTAGE".equals(type)) {
                    return new PercentageDiscount(code, count, isGlobal, isUnlimited, eligibleCustomers, amount);
                } else if ("FIXED_AMOUNT".equals(type)) {
                    return new FixAmountDiscount(code, count, isGlobal, isUnlimited, eligibleCustomers, amount);
                }
            }
        } catch (SQLException e) {
            Printer.printError("getDiscountByCode -> " + e.getMessage());
        }
    
        return null;
    }

    public static DiscountCode getDiscountCodeById(int id) {
        String sql = "SELECT * FROM discount_code WHERE id = ?;";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
    
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
    
            if (rs.next()) {
                int count = rs.getInt("count");
                boolean isGlobal = rs.getBoolean("is_global");
                boolean isUnlimited = rs.getBoolean("is_unlimited");
                String type = rs.getString("type");
                String code = rs.getString("code");
                double amount = rs.getDouble("amount");
    
                List<Integer> eligibleCustomers = getEligibleCustomers(connection, id);
    
                if ("PERCENTAGE".equals(type)) {
                    return new PercentageDiscount(code, count, isGlobal, isUnlimited, eligibleCustomers, amount);
                } else if ("FIXED_AMOUNT".equals(type)) {
                    return new FixAmountDiscount(code, count, isGlobal, isUnlimited, eligibleCustomers, amount);
                }
            }
        } catch (SQLException e) {
            Printer.printError("getDiscountCodeById -> " + e.getMessage());
        }
    
        return null;
    }

    private static List<Integer> getEligibleCustomers(Connection connection, int discountId) {
        List<Integer> customers = new ArrayList<>();
        String sql = "SELECT customer_id FROM eligible_customer WHERE discount_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, discountId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                customers.add(rs.getInt("customer_id"));
            }
        } catch (SQLException e) {
            Printer.printError("getEligibleCustomers -> " + e.getMessage());
        }

        return customers;
    }

    public static void reduceCount(int id) {
        String sql = "UPDATE discount_code SET count = count - 1 WHERE id = ? AND count > 0";
        try (Connection connection = Database.getConnection();
                PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            Printer.printError("reduceCount -> " + e.getMessage());
        }
    }
}
