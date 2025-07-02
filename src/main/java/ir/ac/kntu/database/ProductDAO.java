package ir.ac.kntu.database;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import ir.ac.kntu.enums.DigitalProductType;
import ir.ac.kntu.enums.ProductType;
import ir.ac.kntu.models.Book;
import ir.ac.kntu.models.Comment;
import ir.ac.kntu.models.DigitalProduct;
import ir.ac.kntu.models.Laptop;
import ir.ac.kntu.models.Mobile;
import ir.ac.kntu.models.Product;
import ir.ac.kntu.models.ProductRating;
import ir.ac.kntu.util.Calendar;
import ir.ac.kntu.util.Printer;

public class ProductDAO {
    public static List<Product> searchProducts(Map<String, Object> params) {
        List<Product> results = new ArrayList<>();

        String sql = """
                    SELECT * FROM product
                    WHERE (? IS NULL OR type = ?)
                    AND (? IS NULL OR name LIKE ?)
                    AND price >= ?
                    AND (? = -1 OR price <= ?)
                    AND average_rating >= ?
                    AND (? = -1 OR average_rating <= ?)
                """;

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            String type = findType((String) params.get("type"));
            String name = (String) params.get("name");
            double minPrice = (double) params.get("minPrice");
            double maxPrice = (double) params.get("maxPrice");
            double minAverageRating = (double) params.get("minAverageRating");
            double maxAverageRating = (double) params.get("maxAverageRating");
            statement.setString(1, type);
            statement.setString(2, type);
            statement.setString(3, name);
            statement.setString(4, name != null ? "%" + name + "%" : null);
            statement.setDouble(5, minPrice);
            statement.setDouble(6, maxPrice);
            statement.setDouble(7, maxPrice);
            statement.setDouble(8, minAverageRating);
            statement.setDouble(9, maxAverageRating);
            statement.setDouble(10, maxAverageRating);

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

    public static Product getProductByProductId(int productId) {
        String sql = "SELECT * FROM product WHERE id = ?";

        try (Connection connection = Database.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, productId);

            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                String productType = resultSet.getString("type");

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

                    return product;
                }
            }

        } catch (SQLException e) {
            Printer.printError("getProductByProductId -> " + e.getMessage());
        }

        return null;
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
                    product.setCount(resultSet.getInt("cart_count"));
                    results.add(product);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error fetching shopping cart products: " + e.getMessage());
        }

        return results;
    }

    public static List<Product> fetchOrderProductsBySeller(Connection connection, int orderId, int sellerId)
            throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = """
                    SELECT p.*, oi.count as order_count FROM product p
                    JOIN order_item oi ON oi.product_id = p.id
                    WHERE oi.order_id = ? AND p.seller_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            statement.setInt(2, sellerId);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                int productId = resultSet.getInt("id");
                String type = resultSet.getString("type");

                Product product = null;
                if ("book".equalsIgnoreCase(type)) {
                    product = fetchBook(connection, productId, resultSet);
                } else if ("digital".equalsIgnoreCase(type)) {
                    product = fetchDigital(connection, productId, resultSet);
                }

                if (product != null) {
                    product.setId(productId);
                    product.setAverageRating(resultSet.getDouble("average_rating"));
                    product.setVoteCount(resultSet.getInt("vote_count"));
                    product.setCount(resultSet.getInt("order_count"));
                    products.add(product);
                }
            }
        }

        return products;
    }

    public static List<Product> fetchOrderProducts(Connection connection, int orderId) throws SQLException {
        List<Product> products = new ArrayList<>();

        String sql = """
                SELECT p.*, oi.count as order_count
                FROM product p
                JOIN order_item oi ON oi.product_id = p.id
                WHERE oi.order_id = ?""";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int productId = rs.getInt("id");
                String type = rs.getString("type");

                Product product = null;
                if ("book".equalsIgnoreCase(type)) {
                    product = fetchBook(connection, productId, rs);
                } else if ("digital".equalsIgnoreCase(type)) {
                    product = fetchDigital(connection, productId, rs);
                }

                if (product != null) {
                    product.setId(productId);
                    product.setAverageRating(rs.getDouble("average_rating"));
                    product.setVoteCount(rs.getInt("vote_count"));
                    product.setCount(rs.getInt("order_count"));
                    products.add(product);
                }
            }
        }

        return products;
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

    private static DigitalProduct fetchDigital(Connection connection, int productId, ResultSet base)
            throws SQLException {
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
                Laptop laptop = new Laptop(ProductType.DIGITAL, base.getString("name"), base.getDouble("price"),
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
                Mobile mobile = new Mobile(ProductType.DIGITAL, base.getString("name"), base.getDouble("price"),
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

    public static boolean insertProduct(Product product) {
        if (product instanceof Book book) {
            return insertBook(book);
        } else if (product instanceof Laptop laptop) {
            return insertLaptop(laptop);
        } else if (product instanceof Mobile mobile) {
            return insertMobile(mobile);
        } else {
            Printer.printError("Unsupported product type: " + product.getClass().getSimpleName());
            return false;
        }
    }

    private static int insertBaseProduct(Connection connection, Product product) throws SQLException {
        String sql = "INSERT INTO product (seller_id, type, count, price, name, average_rating, vote_count) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, product.getSellerId());
            statement.setString(2, product.getType().name().toLowerCase());
            statement.setInt(3, product.getCount());
            statement.setDouble(4, product.getPrice());
            statement.setString(5, product.getName());
            statement.setDouble(6, product.getAverageRating());
            statement.setInt(7, product.getVoteCount());

            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Failed to insert base product");
    }

    private static int insertDigitalProduct(Connection connection, DigitalProduct product, int productId)
            throws SQLException {
        String sql = "INSERT INTO digital_product (product_id, type, brand, internal_memory_size, ram_size) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, productId);
            statement.setString(2, product.getDigitalProductType().name().toLowerCase());
            statement.setString(3, product.getBrand());
            statement.setString(4, product.getInternalMemorySize());
            statement.setString(5, product.getRamSize());

            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to insert digital product");
    }

    public static boolean insertLaptop(Laptop laptop) {
        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);

            int productId = insertBaseProduct(connection, laptop);
            laptop.setId(productId);
            int digitalId = insertDigitalProduct(connection, laptop, productId);

            String sql = "INSERT INTO laptop (digital_product_id, gpu_model, has_bluetooth, has_webcam) VALUES (?, ?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, digitalId);
                statement.setString(2, laptop.getGpuModel());
                statement.setBoolean(3, laptop.hasBluetooth());
                statement.setBoolean(4, laptop.hasWebcam());
                statement.executeUpdate();
            }

            connection.commit();
            connection.setAutoCommit(true);
            return true;
        } catch (SQLException e) {
            Printer.printError("Insert laptop failed: " + e.getMessage());
        }
        
        return false;
    }

    public static boolean insertMobile(Mobile mobile) {
        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);

            int productId = insertBaseProduct(connection, mobile);
            mobile.setId(productId);
            int digitalId = insertDigitalProduct(connection, mobile, productId);

            String sql = "INSERT INTO mobile (digital_product_id, rear_camera_resolution, front_camera_resolution, network) VALUES (?, ?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, digitalId);
                statement.setString(2, mobile.getRearCameraResolution());
                statement.setString(3, mobile.getFrontCameraResolution());
                statement.setString(4, mobile.getNetwork());
                statement.executeUpdate();
            }

            connection.commit();
            connection.setAutoCommit(true);
            return true;

        } catch (SQLException e) {
            Printer.printError("Insert mobile failed: " + e.getMessage());
        }
        return false;
    }

    public static boolean insertBook(Book book) {
        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);

            int productId = insertBaseProduct(connection, book);
            book.setId(productId);

            String sql = "INSERT INTO book (product_id, author_name, page_count, genre, age_category, isbn) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, productId);
                statement.setString(2, book.getAuthorName());
                statement.setInt(3, book.getPageCount());
                statement.setString(4, book.getGenre());
                statement.setString(5, book.getAgeCategory());
                statement.setString(6, book.getIsbn());
                statement.executeUpdate();
            }

            connection.commit();
            connection.setAutoCommit(true);
            return true;

        } catch (SQLException e) {
            Printer.printError("Insert book failed: " + e.getMessage());
        }
        return false;
    }

    public static List<Comment> getProductCommentsById(int productId) {
        List<Comment> comments = new ArrayList<>();
        String sql = """
            SELECT
                pr.customer_id, pr.product_id,
                c.first_name || ' ' || c.last_name AS customerName,
                pr.rating, pr.comment, pr.create_at
            FROM product_rating pr
            JOIN customer c ON pr.customer_id = c.user_id
            JOIN user u ON c.user_id = u.id
            WHERE pr.product_id = ? AND comment NOT NULL
            ORDER BY pr.create_at DESC""";

        try (Connection conn = Database.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int customerId = rs.getInt("customer_id");
                    int pId = rs.getInt("product_id");
                    String customerName = rs.getString("customerName");
                    int rating = rs.getInt("rating");
                    String commentText = rs.getString("comment");
                    String createdAtStr = rs.getString("create_at");

                    Instant createdAt = Instant.parse(createdAtStr);
                    Comment comment = new Comment(customerId, pId, customerName, rating, commentText, createdAt);
                    comments.add(comment);
                }
            }
        } catch (SQLException e) {
            Printer.printError("getProductCommentsById: " + e.getMessage());
        }

        return comments;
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

    public static void rateProduct(ProductRating productRating) {
        String insertSql = "INSERT INTO product_rating (customer_id, product_id, rating, comment, create_at) VALUES (?, ?, ?, ?, ?)";

        String updateSql = """
                UPDATE product SET vote_count = vote_count + 1,
                average_rating = ((average_rating * vote_count + ?) / (vote_count + 1)) WHERE id = ?""";

        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);

            try (PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {
                insertStatement.setInt(1, productRating.getCustomerId());
                insertStatement.setInt(2, productRating.getProductId());
                insertStatement.setInt(3, productRating.getRating());
                insertStatement.setString(4, productRating.getComment());
                insertStatement.setString(5, Calendar.now().toString());
                insertStatement.executeUpdate();
            }

            try (PreparedStatement updateStatement = connection.prepareStatement(updateSql)) {
                updateStatement.setInt(1, productRating.getRating());
                updateStatement.setInt(2, productRating.getProductId());
                updateStatement.executeUpdate();
            }

            connection.commit();
            connection.setAutoCommit(true);
        } catch (SQLException e) {
            Printer.printError("Rating failed -> " + e.getMessage());
            try {
                Database.getConnection().rollback();
            } catch (SQLException ex) {
                Printer.printError("Rollback failed -> " + ex.getMessage());
            }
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
