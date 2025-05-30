package ir.ac.kntu.database;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.Address;
import ir.ac.kntu.Customer;
import ir.ac.kntu.CustomerWallet;
import ir.ac.kntu.Order;
import ir.ac.kntu.OrderIssue;
import ir.ac.kntu.Printer;
import ir.ac.kntu.Product;
import ir.ac.kntu.RequestStatus;
import ir.ac.kntu.ShoppingCart;
import ir.ac.kntu.SupportTicket;
import ir.ac.kntu.util.Calendar;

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

    public static  boolean addCustomer(String firstName,String lastName, String email, String phoneNumber, String password) {
        int userId = UserDAO.addUser("customer", password);
        if (userId == -1) {
            Printer.printError("Failed to insert user.");
            return false;
        }

        String sql = "INSERT INTO customers (user_id, first_name, last_name, email, phone) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setString(2, firstName);
            statement.setString(3, lastName);
            statement.setString(4, email);
            statement.setString(5, phoneNumber);

            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            Printer.printError("inserting customer: " + e.getMessage());
            return false;
        }
    }

    public static  boolean isValidCustomerLogin(String username, String password) {
        String sql = "SELECT u.id " +
                     "FROM users u " +
                     "JOIN customers c ON u.id = c.user_id " +
                     "WHERE (c.email = ? OR c.phone = ?) AND u.password = ?";
    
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

    public static  boolean addToShoppingCart(int customerId, int productId, int count) {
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

    public static  Customer getCustomerByUsername(String username) {
        String sql = "SELECT user_id FROM customers WHERE email = ? OR phone_number = ?";
    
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
                String address = resultSet.getString("address");
                Customer customer = new Customer(userId, firstName, lastName, email, phoneNumber, address);

                return customer;
            }
    
        } catch (SQLException e) {
            System.out.println("Error fetching user ID: " + e.getMessage());
        }
    
        return null;
    }

    public static  double getTotalPriceOfShoppingCart(int customerId) {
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

    public static void addOrder(int customerId, ShoppingCart cart, Address address) {
        Connection conn = null;
        try {
            conn = Database.getConnection();
            conn.setAutoCommit(false);
    
            int orderId = insertOrder(conn, customerId, cart, address);
            if (orderId == -1) {
                conn.rollback();
                return;
            }
    
            insertOrderItems(conn, orderId, cart);
    
            conn.commit();
        } catch (SQLException e) {
            Printer.printError("addOrder -> " + e.getMessage());
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                Printer.printError("rollback -> " + ex.getMessage());
            }
        }
    }
    
    private static int insertOrder(Connection conn, int customerId, ShoppingCart cart, Address address) throws SQLException {
        String sql = """
            INSERT INTO `order` (
                customer_id, total_price, shipping_cost, created_at,
                address_title, address_state, address_city, address_description
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
    
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, customerId);
            stmt.setDouble(2, cart.getTotalPrice());
            stmt.setDouble(3, cart.getShippingCost(address));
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
                    orderRs.getString("address_description")
                );
    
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

        public static CustomerWallet createWalletIfNotExists(int userId) {
        CustomerWallet existing = findWalletByUserId(userId);

        if (existing != null) {
            return existing;
        }

        return createNewWallet(userId);
    }

    private static CustomerWallet findWalletByUserId(int userId) {
        String sql = "SELECT id, balance FROM wallet WHERE user_id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            ResultSet rs = statement.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("id");
                double balance = rs.getDouble("balance");
                return new CustomerWallet(id, userId, balance);
            }
        } catch (SQLException e) {
            Printer.printError("find wallet -> " + e.getMessage());
        }

        return null;
    }

    private static CustomerWallet createNewWallet(int userId) {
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
                    return new CustomerWallet(id, userId, 0);
                } else {
                    Printer.printError("Creating wallet failed, no ID obtained.");
                }
            }

        } catch (SQLException e) {
            Printer.printError("create wallet -> " + e.getMessage());
        }

        return null;
    }

    public static void increaseWalletBalance(int walletId, double amount) {
        String sql = "UPDATE wallet SET balance = balance + ? WHERE id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
    
            statement.setDouble(1, amount);
            statement.setInt(2, walletId);
            statement.executeUpdate();
        } catch (SQLException e) {
            Printer.printError("increase wallet balance: " + e.getMessage());
        }
    }

    public static void updateCustomerField(int customerId, String fieldName, String newValue) {
        String sql = "UPDATE customer SET " + fieldName + " = ? WHERE user_id = ?";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
    
            statement.setString(1, newValue);
            statement.setInt(2, customerId);
    
            statement.executeUpdate();
    
        } catch (SQLException e) {
            Printer.printError("updateField -> " + e.getMessage());
        }
    }
    
    public static List<SupportTicket> getTicketsByCustomerId(int customerId) {
        List<SupportTicket> tickets = new ArrayList<>();
    
        String query = "SELECT * FROM support_ticket WHERE customer_id = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
    
            statement.setInt(1, customerId);
            ResultSet resultSet = statement.executeQuery();
    
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                int supporterId = resultSet.getInt("supporter_id");
                boolean supporterIdIsNull = resultSet.wasNull();
                String statusStr = resultSet.getString("status");
                RequestStatus status = RequestStatus.valueOf(statusStr.toUpperCase());
                String titleStr = resultSet.getString("title");
                OrderIssue title = OrderIssue.valueOf(titleStr.toUpperCase());
                String userMessage = resultSet.getString("user_message");
                String supportMessage = resultSet.getString("support_message");    
                Instant createAt = Instant.parse(resultSet.getString("create_at"));
    
                String answerAtStr = resultSet.getString("answer_at");
                Instant answerAt = null;
                if (answerAtStr != null) {
                    answerAt = Instant.parse(answerAtStr);
                }
    
                SupportTicket ticket = new SupportTicket(id, customerId, supporterIdIsNull ? -1 : supporterId,
                        title, userMessage, status, createAt, answerAt, supportMessage
                );

                tickets.add(ticket);
            }
    
        } catch (SQLException | IllegalArgumentException e) {
            Printer.printError("getTicketsByCustomerId -> " + e.getMessage());
        }
    
        return tickets;
    }
    

    public static void addSupportTicket(int customerId, SupportTicket ticket) {
        String sql = "INSERT INTO support_ticket " +
                "(customer_id, supporter_id, status, create_at, answer_at, title, user_message, support_message) " +
                "VALUES (?, NULL, ?, ?, NULL, ?, ?, NULL)";

        try (Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);
            statement.setString(2, ticket.getStatus().name().toLowerCase());
            statement.setString(3, ticket.getCreateAt().toString());
            statement.setString(4, ticket.getTitle().name().toLowerCase());
            statement.setString(5, ticket.getDescription());

            statement.executeUpdate();

        } catch (SQLException e) {
            Printer.printError("inserting support ticket: " + e.getMessage());
        }
    }

}
