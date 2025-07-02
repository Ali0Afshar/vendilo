package ir.ac.kntu.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.Address;
import ir.ac.kntu.util.Printer;

public class AddressDAO {
    public static List<Address> getAddresses(int customerId) {
        String sql = "SELECT * FROM address WHERE user_id = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);
            ResultSet resultSet = statement.executeQuery();

            List<Address> addresses = new ArrayList<>();

            while (resultSet.next()) {
                addresses.add(new Address(resultSet.getInt("id"), customerId, resultSet.getString("title"),
                        resultSet.getString("state"), resultSet.getString("city"),
                        resultSet.getString("description")));
            }

            return addresses;

        } catch (SQLException e) {
            Printer.printError("fetching product count: " + e.getMessage());
        }

        return null;
    }

    public static boolean addAddress(Address address) {
        String sql = "INSERT INTO address (user_id, title, state, city, description) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, address.getUserId());
            statement.setString(2, address.getTitle());
            statement.setString(3, address.getState());
            statement.setString(4, address.getCity());
            statement.setString(5, address.getDescription());

            int rowsInserted = statement.executeUpdate();
            return rowsInserted > 0;

        } catch (SQLException e) {
            System.out.println("Error inserting address: " + e.getMessage());
            return false;
        }
    }

    public static void deleteAddress(int addressId) {
        String sql = "DELETE FROM address WHERE id = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, addressId);
            statement.executeUpdate();
        } catch (SQLException e) {
            Printer.printError("deleting address: " + e.getMessage());
        }
    }

    public static void updateAddress(int addressId, Address updatedAddress) {
        String sql = """
                UPDATE address
                SET title = ?, state = ?, city = ?, description = ?
                WHERE id = ?""";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, updatedAddress.getTitle());
            statement.setString(2, updatedAddress.getState());
            statement.setString(3, updatedAddress.getCity());
            statement.setString(4, updatedAddress.getDescription());
            statement.setInt(5, addressId);

            statement.executeUpdate();

        } catch (SQLException e) {
            Printer.printError("Error updating address: " + e.getMessage());
        }
    }
}
