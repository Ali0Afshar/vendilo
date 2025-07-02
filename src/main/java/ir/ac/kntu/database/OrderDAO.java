package ir.ac.kntu.database;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.Address;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.Order;
import ir.ac.kntu.models.Product;
import ir.ac.kntu.models.ShoppingCart;
import ir.ac.kntu.util.Calendar;
import ir.ac.kntu.util.Printer;

public class OrderDAO {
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

    public static List<Order> getOrdersBySellerId(int sellerId) {
        List<Order> orders = new ArrayList<>();
        String sql = """
                    SELECT DISTINCT o.* FROM "order" o
                    JOIN order_item oi ON o.id = oi.order_id
                    JOIN product p ON oi.product_id = p.id
                    WHERE p.seller_id = ?
                    ORDER BY o.created_at DESC
                """;

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, sellerId);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Order order = new Order(
                        resultSet.getInt("id"),
                        resultSet.getInt("customer_id"),
                        0,
                        resultSet.getDouble("shipping_cost"),
                        Instant.parse(resultSet.getString("created_at")),
                        resultSet.getString("address_title"),
                        resultSet.getString("address_state"),
                        resultSet.getString("address_city"),
                        resultSet.getString("address_description"));

                List<Product> products = ProductDAO.fetchOrderProductsBySeller(connection, order.getId(), sellerId);
                order.setProducts(products);

                double totalPriceForSeller = products.stream()
                        .mapToDouble(p -> p.getPrice() * p.getCount()).sum();

                order.setTotalPrice(totalPriceForSeller);

                orders.add(order);
            }

        } catch (SQLException e) {
            Printer.printError("Failed to fetch orders for seller: " + e.getMessage());
        }

        return orders;
    }

    public static List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();

        String sql = """
                SELECT * FROM "order"
                ORDER BY created_at DESC""";

        try (Connection conn = Database.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int customerId = rs.getInt("customer_id");
                double totalPrice = rs.getDouble("total_price");
                double shippingCost = rs.getDouble("shipping_cost");
                Instant createdAt = Instant.parse(rs.getString("created_at"));

                String title = rs.getString("address_title");
                String state = rs.getString("address_state");
                String city = rs.getString("address_city");
                String desc = rs.getString("address_description");

                Order order = new Order(id, customerId, totalPrice, shippingCost, createdAt, title, state, city, desc);

                List<Product> products = ProductDAO.fetchOrderProducts(conn, id);
                order.setProducts(products);

                orders.add(order);
            }

        } catch (SQLException e) {
            Printer.printError("getAllOrders -> " + e.getMessage());
        }

        return orders;
    }

    public static List<Order> getFilteredOrders(Instant startDate, Instant endDate, String email) {
        List<Order> orders = new ArrayList<>();
    
        String sql = """
            SELECT o.* FROM "order" o
            JOIN customer c ON o.customer_id = c.user_id
            WHERE
                (? IS NULL OR c.email = ?) AND
                (? IS NULL OR o.created_at >= ?) AND
                (? IS NULL OR o.created_at <= ?)
            ORDER BY o.created_at DESC""";
    
        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.setString(2, email);
            statement.setString(3, startDate != null ? startDate.toString() : null);
            statement.setString(4, startDate != null ? startDate.toString() : null);
            statement.setString(5, endDate != null ? endDate.toString() : null);
            statement.setString(6, endDate != null ? endDate.toString() : null);
    
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                int customerId = resultSet.getInt("customer_id");
                double totalPrice = resultSet.getDouble("total_price");
                double shippingCost = resultSet.getDouble("shipping_cost");
                Instant createdAt = Instant.parse(resultSet.getString("created_at"));

                String title = resultSet.getString("address_title");
                String state = resultSet.getString("address_state");
                String city = resultSet.getString("address_city");
                String desc = resultSet.getString("address_description");

                Order order = new Order(id, customerId, totalPrice, shippingCost, createdAt, title, state, city, desc);
    
                List<Product> products = ProductDAO.fetchOrderProducts(connection, id);
                order.setProducts(products);

                orders.add(order);
            }
        } catch (SQLException e) {
            Printer.printError("getFilteredOrders -> " + e.getMessage());
        }
    
        return orders;
    }
}
