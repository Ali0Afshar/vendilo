package ir.ac.kntu.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.Book;
import ir.ac.kntu.DigitalProduct;
import ir.ac.kntu.DigitalProductType;
import ir.ac.kntu.Laptop;
import ir.ac.kntu.Mobile;
import ir.ac.kntu.Printer;
import ir.ac.kntu.Product;
import ir.ac.kntu.ProductType;

public class ProductDAO {
    public static List<Product> searchProducts(String type, String name, double minPrice, double maxPrice) {
        List<Product> results = new ArrayList<>();

        String sql = """
                    SELECT * FROM product
                    WHERE (? IS NULL OR type = ?)
                    AND (? IS NULL OR name LIKE ?)
                    AND price >= ?
                    AND (? = -1 OR price <= ?)
                """;

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            type = findType(type);
            statement.setString(1, type);
            statement.setString(2, type);
            statement.setString(3, name);
            statement.setString(4, name != null ? "%" + name + "%" : null);
            statement.setDouble(5, minPrice);
            statement.setDouble(6, maxPrice);
            statement.setDouble(7, maxPrice);

            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                String productType = resultSet.getString("type");
                int productId = resultSet.getInt("id");

                Product product = null;

                if ("book".equalsIgnoreCase(productType)) {
                    product = fetchBook(connection, productId, resultSet);
                } else if ("digital".equalsIgnoreCase(productType)) {
                    product = fetchDigital(connection, productId, resultSet);
                }

                if (product != null) {
                    product.setId(productId);
                    product.setAverageRating(resultSet.getDouble("average_rating"));
                    product.setVoteCount(resultSet.getInt("vote_count"));
                    results.add(product);
                }
            }

        } catch (SQLException e) {
            Printer.printError("Search -> " + e.getMessage());
        }

        return results;
    }

    public static List<Product> getProductsBySellerId(int sellerId) {
        List<Product> results = new ArrayList<>();
    
        String sql = "SELECT * FROM product WHERE seller_id = ?";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
    
            statement.setInt(1, sellerId);
    
            ResultSet resultSet = statement.executeQuery();
    
            while (resultSet.next()) {
                String productType = resultSet.getString("type");
                int productId = resultSet.getInt("id");
    
                Product product = null;
    
                if ("book".equalsIgnoreCase(productType)) {
                    product = fetchBook(connection, productId, resultSet);
                } else if ("digital".equalsIgnoreCase(productType)) {
                    product = fetchDigital(connection, productId, resultSet);
                }
    
                if (product != null) {
                    product.setId(productId);
                    product.setAverageRating(resultSet.getDouble("average_rating"));
                    product.setVoteCount(resultSet.getInt("vote_count"));
                    results.add(product);
                }
            }
    
        } catch (SQLException e) {
            Printer.printError("Get products by seller ID failed: " + e.getMessage());
        }
    
        return results;
    }    

    public static List<Product> getShoppingCartProduct(int customerId) {
        List<Product> results = new ArrayList<>();

        String sql = """
                SELECT p.*, sc.count AS cart_count
                FROM shopping_cart sc
                JOIN product p ON sc.product_id = p.id
                WHERE sc.customer_id = ?
                """;

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                String productType = resultSet.getString("type");
                int productId = resultSet.getInt("id");

                Product product = null;

                if ("book".equalsIgnoreCase(productType)) {
                    product = fetchBook(connection, productId, resultSet);
                } else if ("digital".equalsIgnoreCase(productType)) {
                    product = fetchDigital(connection, productId, resultSet);
                }

                if (product != null) {
                    product.setId(productId);
                    product.setAverageRating(resultSet.getDouble("average_rating"));
                    product.setVoteCount(resultSet.getInt("vote_count"));
                    results.add(product);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error fetching shopping cart products: " + e.getMessage());
        }

        return results;
    }

    public static List<Product> fetchProductsForOrder(Connection conn, int orderId) throws SQLException {
        List<Product> products = new ArrayList<>();
    
        String sql = """
            SELECT p.*
            FROM order_item oi
            JOIN product p ON p.id = oi.product_id
            WHERE oi.order_id = ?
        """;
    
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();
    
            while (rs.next()) {
                String type = rs.getString("type");
                int productId = rs.getInt("id");
                int voteCount = rs.getInt("vote_count");
    
                Product product = null;
    
                if ("book".equalsIgnoreCase(type)) {
                    product = ProductDAO.fetchBook(conn, productId, rs);
                } else if ("digital".equalsIgnoreCase(type)) {
                    product = ProductDAO.fetchDigital(conn, productId, rs);
                }
    
                if (product != null) {
                    product.setId(productId);
                    product.setAverageRating(rs.getDouble("average_rating"));
                    product.setVoteCount(voteCount);
                    products.add(product);
                }
            }
        }
    
        return products;
    }
    
    private static String findType(String type) {
        if (type == null) {
            return null;
        }

        if (type.equalsIgnoreCase("laptop") || type.equalsIgnoreCase("mobile")) {
            return "digital";
        } else if (type.equalsIgnoreCase("book")) {
            return "book";
        }

        return null;
    }

    private static Book fetchBook(Connection connection, int productId, ResultSet base) throws SQLException {
        String sql = "SELECT * FROM book WHERE product_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                Book book = new Book(ProductType.BOOK, base.getString("name"), base.getDouble("price"),
                        resultSet.getString("author_name"),
                        resultSet.getInt("page_count"), resultSet.getString("genre"),
                        resultSet.getString("age_category"), resultSet.getString("isbn"),
                        base.getInt("count"), base.getInt("seller_id"));

                return book;
            }
        }

        return null;
    }

    private static DigitalProduct fetchDigital(Connection connection, int productId, ResultSet base) throws SQLException {
        String sql = "SELECT * FROM digital_product WHERE product_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                String digitalType = resultSet.getString("type");
                int digitalId = resultSet.getInt("id");

                if ("laptop".equalsIgnoreCase(digitalType)) {
                    return fetchLaptop(connection, digitalId, resultSet, base);
                } else if ("mobile".equalsIgnoreCase(digitalType)) {
                    return fetchMobile(connection, digitalId, resultSet, base);
                }
            }
        }
        return null;
    }

    private static Laptop fetchLaptop(Connection connection, int digitalId, ResultSet digitalRow, ResultSet base)
            throws SQLException {
        String sql = "SELECT * FROM laptop WHERE digital_product_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, digitalId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                Laptop laptop = new Laptop(ProductType.DIGITAL_PRODUCT, base.getString("name"), base.getDouble("price"),
                        DigitalProductType.LAPTOP,
                        digitalRow.getString("brand"), digitalRow.getString("internal_memory_size"),
                        digitalRow.getString("ram_size"),
                        resultSet.getString("gpu_model"), resultSet.getBoolean("has_bluetooth"),
                        resultSet.getBoolean("has_webcam"),
                        base.getInt("count"), base.getInt("seller_id"));

                return laptop;
            }
        }
        return null;
    }

    private static Mobile fetchMobile(Connection connection, int digitalId, ResultSet digitalRow, ResultSet base)
            throws SQLException {
        String sql = "SELECT * FROM mobile WHERE digital_product_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, digitalId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                Mobile mobile = new Mobile(ProductType.DIGITAL_PRODUCT, base.getString("name"), base.getDouble("price"),
                        DigitalProductType.LAPTOP,
                        digitalRow.getString("brand"), digitalRow.getString("internal_memory_size"),
                        digitalRow.getString("ram_size"),
                        resultSet.getString("rear_camera_resolution"), resultSet.getString("front_camera_resolution"),
                        resultSet.getString("network"),
                        base.getInt("count"), base.getInt("seller_id"));

                return mobile;
            }
        }
        return null;
    }

    public static void rateProduct(int customerId, int productId, int rate) {
        String insertSql = "INSERT INTO product_rating (customer_id, product_id, rating) VALUES (?, ?, ?)";
    
        String updateSql = """
            UPDATE product SET vote_count = vote_count + 1,
            average_rating = ((average_rating * vote_count + ?) / (vote_count + 1)) WHERE id = ?""";
    
        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);
    
            try (PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {
                insertStatement.setInt(1, customerId);
                insertStatement.setInt(2, productId);
                insertStatement.setInt(3, rate);
                insertStatement.executeUpdate();
            }
    
            try (PreparedStatement updateStatement = connection.prepareStatement(updateSql)) {
                updateStatement.setInt(1, rate);
                updateStatement.setInt(2, productId);
                updateStatement.executeUpdate();
            }
    
            connection.commit();    
        } catch (SQLException e) {
            Printer.printError("Rating failed -> " + e.getMessage());
            try {
                Database.getConnection().rollback();
            } catch (SQLException ex) {
                Printer.printError("Rollback failed -> " + ex.getMessage());
            }
        }
    }
    
    public static boolean hasCustomerRated(int customerId, int productId) {
        String sql = "SELECT 1 FROM product_rating WHERE customer_id = ? AND product_id = ? LIMIT 1";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
    
            statement.setInt(1, customerId);
            statement.setInt(2, productId);
    
            ResultSet resultSet = statement.executeQuery();
            return resultSet.next();
    
        } catch (SQLException e) {
            Printer.printError("hasCustomerRated failed -> " + e.getMessage());
            return false;
        }
    }
    
    public static void updateProductRating(Product product) {
        String sql = "SELECT vote_count, average_rating FROM product WHERE id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
    
            statement.setInt(1, product.getId());
            ResultSet resultSet = statement.executeQuery();
    
            if (resultSet.next()) {
                product.setVoteCount(resultSet.getInt("vote_count"));
                product.setAverageRating(resultSet.getDouble("average_rating"));
            }
    
        } catch (SQLException e) {
            Printer.printError("updateProductRatingFields -> " + e.getMessage());
        }
    }

    public static void updateProductStringField(int productId, String fieldName, String newValue) {
        String sql = "UPDATE product SET " + fieldName + " = ? WHERE id = ?";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, newValue);
            statement.setInt(2, productId);
    
            statement.executeUpdate();
    
        } catch (SQLException e) {
            Printer.printError("updateField -> " + e.getMessage());
        }
    }

    public static void updateProductIntField(int productId, String fieldName, int newValue) {
        String sql = "UPDATE product SET " + fieldName + " = ? WHERE id = ?";
    
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, newValue);
            statement.setInt(2, productId);
    
            statement.executeUpdate();
    
        } catch (SQLException e) {
            Printer.printError("updateField -> " + e.getMessage());
        }
    }
}
