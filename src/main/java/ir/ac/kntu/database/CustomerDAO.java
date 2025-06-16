package ir.ac.kntu.database;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.Address;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.HelperCustomer;
import ir.ac.kntu.models.Order;
import ir.ac.kntu.models.Product;
import ir.ac.kntu.models.ShoppingCart;
import ir.ac.kntu.util.Calendar;
import ir.ac.kntu.util.Printer;

public class CustomerDAO {
    public static boolean isExistEmail(String email) {
        String sql = "SELECT * FROM customer WHERE email = ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return true;
            }
        } catch (SQLException e) {
            Printer.printError("customer -> " + e.getMessage());
        }

        return false;
    }

    public static boolean isExistPhoneNumber(String phoneNumber) {
        String sql = "SELECT * FROM customer WHERE phone_number = ?";
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, phoneNumber);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return true;
            }
        } catch (SQLException e) {
            Printer.printError("customer -> " + e.getMessage());
        }

        return false;
    }

    public static boolean addCustomer(HelperCustomer helperCustomer) {
        int userId = UserDAO.addUser("customer", helperCustomer.getPassword());
        if (userId == -1) {
            Printer.printError("Failed to insert user.");
            return false;
        }

        String sql = "INSERT INTO customer (user_id, first_name, last_name, email, phone_number) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setString(2, helperCustomer.getFirstName());
            statement.setString(3, helperCustomer.getLastName());
            statement.setString(4, helperCustomer.getEmail());
            statement.setString(5, helperCustomer.getPhoneNumber());

            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            Printer.printError("inserting customer: " + e.getMessage());
            return false;
        }
    }

    public static boolean isValidCustomerLogin(String username, String password) {
        String sql = "SELECT u.id " +
                "FROM user u " +
                "JOIN customer c ON u.id = c.user_id " +
                "WHERE (c.email = ? OR c.phone_number = ?) AND u.password = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            statement.setString(2, username);
            statement.setString(3, password);

            ResultSet resultSet = statement.executeQuery();

            return resultSet.next();

        } catch (SQLException e) {
            Printer.printError("Login -> " + e.getMessage());
        }

        return false;
    }

    public static boolean addToShoppingCart(int customerId, int productId, int count) {
        String sql = "INSERT INTO shopping_cart (customer_id, product_id, count) VALUES (?, ?, ?)";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);
            statement.setInt(2, productId);
            statement.setInt(3, count);

            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.out.println("addToShoppingCart -> " + e.getMessage());
            return false;
        }
    }

    public static Customer getCustomerByUsername(String username) {
        String sql = """
                SELECT
                    c.user_id,
                    c.email,
                    c.phone_number,
                    c.first_name,
                    c.last_name,
                    u.password,
                    u.is_blocked
                FROM customer c
                JOIN user u ON c.user_id = u.id
                WHERE c.email = ? OR c.phone_number = ?""";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            statement.setString(2, username);

            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                int userId = resultSet.getInt("user_id");
                String email = resultSet.getString("email");
                String phoneNumber = resultSet.getString("phone_number");
                String firstName = resultSet.getString("first_name");
                String lastName = resultSet.getString("last_name");
                String password = resultSet.getString("password");
                boolean isBlocked = resultSet.getBoolean("is_blocked");

                return new Customer(userId, firstName, lastName, email, phoneNumber, password, isBlocked);
            }

        } catch (SQLException e) {
            System.out.println("Error fetching customer: " + e.getMessage());
        }

        return null;
    }

    public static double getTotalPriceOfShoppingCart(int customerId) {
        String sql = """
                SELECT COALESCE(SUM(p.price * sc.count), 0) AS total_price
                FROM shopping_cart sc
                JOIN product p ON sc.product_id = p.id
                WHERE sc.customer_id = ?
                """;

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getDouble(1);
            }

        } catch (SQLException e) {
            Printer.printError("calculating total price: " + e.getMessage());
        }

        return 0.0;
    }

    public static int getProductCountInShoppingCart(int customerId, int productId) {
        String sql = """
                SELECT count FROM shopping_cart
                WHERE customer_id = ? AND product_id = ?
                """;

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);
            statement.setInt(2, productId);

            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getInt("count");
            }

        } catch (SQLException e) {
            Printer.printError("fetching product count: " + e.getMessage());
        }

        return 0;
    }

    public static boolean updateProductCountInShoppingCart(int customerId, int productId, int newCount) {
        String sql = """
                UPDATE shopping_cart
                SET count = ?
                WHERE customer_id = ? AND product_id = ?
                """;

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, newCount);
            statement.setInt(2, customerId);
            statement.setInt(3, productId);

            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated > 0) {
                return true;
            }
        } catch (SQLException e) {
            Printer.printError("updating shopping cart: " + e.getMessage());
        }

        return false;
    }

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

    public static boolean reduceProductCount(int productId, int countToReduce) {
        String checkSql = "SELECT count FROM product WHERE id = ?";
        String updateSql = "UPDATE product SET count = count - ? WHERE id = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement checkStatement = connection.prepareStatement(checkSql);
                PreparedStatement updateStatement = connection.prepareStatement(updateSql)) {

            checkStatement.setInt(1, productId);
            ResultSet rs = checkStatement.executeQuery();

            if (rs.next()) {
                updateStatement.setInt(1, countToReduce);
                updateStatement.setInt(2, productId);

                int rowsAffected = updateStatement.executeUpdate();
                return rowsAffected > 0;
            }

        } catch (SQLException e) {
            Printer.printError("reducing product count: " + e.getMessage());
        }

        return false;
    }

    public static boolean clearShoppingCart(int customerId) {
        String sql = "DELETE FROM shopping_cart WHERE customer_id = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            Printer.printError("clearing shopping cart: " + e.getMessage());
        }

        return false;
    }

    public static void addOrder(Customer customer, Address address) {
        Connection conn = null;
        try {
            conn = Database.getConnection();
            conn.setAutoCommit(false);

            int orderId = insertOrder(conn, customer, address);
            if (orderId == -1) {
                conn.rollback();
                return;
            }

            insertOrderItems(conn, orderId, customer.getShoppingCart());

            conn.commit();
        } catch (SQLException e) {
            Printer.printError("addOrder -> " + e.getMessage());
            e.printStackTrace();
            try {
                if (conn != null)
                    conn.rollback();
            } catch (SQLException ex) {
                Printer.printError("rollback -> " + ex.getMessage());
            }
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (Exception e) {
                Printer.printError("setAutoCommit -> " + e.getMessage());
            }
        }
    }

    private static int insertOrder(Connection conn, Customer customer, Address address)
            throws SQLException {
        String sql = """
                INSERT INTO `order` (
                    customer_id, total_price, shipping_cost, created_at,
                    address_title, address_state, address_city, address_description
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, customer.getId());
            stmt.setDouble(2, customer.getShoppingCart().getTotalPrice(customer.isSubscription()));
            stmt.setDouble(3, customer.getShoppingCart().getShippingCost(address, customer.isSubscription()));
            stmt.setString(4, Calendar.now().toString());

            stmt.setString(5, address.getTitle());
            stmt.setString(6, address.getState());
            stmt.setString(7, address.getCity());
            stmt.setString(8, address.getDescription());

            if (stmt.executeUpdate() == 0) {
                Printer.printError("No rows added");
                return -1;
            }

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                } else {
                    Printer.printError("Can't get order id");
                    return -1;
                }
            }
        }
    }

    private static void insertOrderItems(Connection conn, int orderId, ShoppingCart cart) throws SQLException {
        String sql = "INSERT INTO order_item (order_id, product_id, count) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (Product p : cart.getProducts()) {
                stmt.setInt(1, orderId);
                stmt.setInt(2, p.getId());
                stmt.setInt(3, p.getCount());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    public static List<Order> getOrdersByCustomerId(int customerId) {
        List<Order> orders = new ArrayList<>();

        String orderSql = """
                    SELECT id, total_price, shipping_cost, created_at,
                           address_title, address_state, address_city, address_description
                    FROM `order`
                    WHERE customer_id = ?
                    ORDER BY created_at DESC
                """;

        try (Connection conn = Database.getConnection();
                PreparedStatement orderStmt = conn.prepareStatement(orderSql)) {

            orderStmt.setInt(1, customerId);
            ResultSet orderRs = orderStmt.executeQuery();

            while (orderRs.next()) {
                int orderId = orderRs.getInt("id");

                Order order = new Order(
                        orderId,
                        customerId,
                        orderRs.getDouble("total_price"),
                        orderRs.getDouble("shipping_cost"),
                        Instant.parse(orderRs.getString("created_at")),
                        orderRs.getString("address_title"),
                        orderRs.getString("address_state"),
                        orderRs.getString("address_city"),
                        orderRs.getString("address_description"));

                List<Product> products = ProductDAO.fetchProductsForOrder(conn, orderId);
                order.setProducts(products);

                orders.add(order);
            }

        } catch (SQLException e) {
            Printer.printError("getOrdersByCustomerId -> " + e.getMessage());
        }

        return orders;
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

    public static void updateCustomer(Customer customer) {
        String updateUserSql = "UPDATE user SET password = ? WHERE id = ?";
        String updateCustomerSql = "UPDATE customer SET first_name = ?, last_name = ?, email = ?, phone_number = ? WHERE user_id = ?";
    
        try (Connection connection = Database.getConnection();
            PreparedStatement updateUserStmt = connection.prepareStatement(updateUserSql);
            PreparedStatement updateCustomerStmt = connection.prepareStatement(updateCustomerSql)) {
                connection.setAutoCommit(false);
    
            updateUserStmt.setString(1, customer.getPassword());
            updateUserStmt.setInt(2, customer.getId());
            updateUserStmt.executeUpdate();
    
            updateCustomerStmt.setString(1, customer.getFirstName());
            updateCustomerStmt.setString(2, customer.getLastName());
            updateCustomerStmt.setString(3, customer.getEmail());
            updateCustomerStmt.setString(4, customer.getPhoneNumber());
            updateCustomerStmt.setInt(5, customer.getId());
            updateCustomerStmt.executeUpdate();
    
            connection.commit();
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            Printer.printError("updateCustomer: " + e.getMessage());
        }
    }    
    
    public static List<Integer> getAllCustomerIds() {
        List<Integer> ids = new ArrayList<>();
    
        String sql = "SELECT id FROM user WHERE type = 'customer'";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
    
            while (rs.next()) {
                ids.add(rs.getInt("id"));
            }
    
        } catch (SQLException e) {
            Printer.printError("getAllCustomerIds: " + e.getMessage());
        }
    
        return ids;
    }
}
