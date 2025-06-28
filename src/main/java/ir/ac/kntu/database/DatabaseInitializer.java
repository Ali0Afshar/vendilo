package ir.ac.kntu.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {
    private static final String DB_URL = "jdbc:sqlite:data/database.db";

    public static void initialize() {
        createUserTable();
        createCustomerTable();
        createSellerTable();
        createSupporterTable();
        createProductTable();
        createDigitalProductTable();
        createLaptopTable();
        createMobileTable();
        createBookTable();
        createShoppingCartTable();
        createAddressTable();
    }

    public static void createUserTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                            CREATE TABLE IF NOT EXISTS user (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            type TEXT NOT NULL CHECK (type IN ('customer', 'seller', 'supporter')),
                            password TEXT NOT NULL,
                            is_blocked BOOLEAN NOT NULL DEFAULT FALSE);""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createCustomerTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                            CREATE TABLE IF NOT EXISTS customer (
                            user_id INTEGER PRIMARY KEY,
                            email TEXT NOT NULL UNIQUE,
                            first_name TEXT NOT NULL,
                            last_name TEXT NOT NULL,
                            phone_number TEXT NOT NULL UNIQUE,
                            FOREIGN KEY (user_id) REFERENCES user(id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createSellerTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                            CREATE TABLE IF NOT EXISTS seller (
                            user_id INTEGER PRIMARY KEY,
                            first_name TEXT NOT NULL,
                            last_name TEXT NOT NULL,
                            store_title TEXT NOT NULL UNIQUE,
                            national_code TEXT NOT NULL UNIQUE,
                            phone_number TEXT NOT NULL UNIQUE,
                            state TEXT NOT NULL,
                            store_id TEXT NOT NULL UNIQUE,
                            status TEXT NOT NULL DEFAULT 'registered'
                            CHECK (status IN ('registered', 'pending', 'approved', 'rejected')),
                            rejection_reason TEXT;
                            FOREIGN KEY (user_id) REFERENCES user(id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createSupporterTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                            CREATE TABLE IF NOT EXISTS supporter (
                            user_id INTEGER PRIMARY KEY,
                            name TEXT NOT NULL,
                            username TEXT NOT NULL UNIQUE,
                            FOREIGN KEY (user_id) REFERENCES user(id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createManagerTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                            CREATE TABLE IF NOT EXISTS manager (
                            user_id INTEGER PRIMARY KEY,
                            username TEXT NOT NULL UNIQUE,
                            created_by INTEGER,
                            FOREIGN KEY (user_id) REFERENCES user(id)),
                            FOREIGN KEY (created_by) REFERENCES manager(user_id);""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createProductTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                            CREATE TABLE IF NOT EXISTS product (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            seller_id INTEGER NOT NULL,
                            type TEXT CHECK(type IN ('digital', 'book')) NOT NULL,
                            count INTEGER NOT NULL,
                            price REAL NOT NULL,
                            name TEXT NOT NULL,
                            average_rating  DOUBLE,
                            vote_count INTEGER DEFAULT 0,
                            FOREIGN KEY (seller_id) REFERENCES seller(user_id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createDigitalProductTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                            CREATE TABLE IF NOT EXISTS digital_product (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            product_id INTEGER UNIQUE NOT NULL,
                            type TEXT CHECK(type IN ('laptop', 'mobile')) NOT NULL,
                            brand TEXT NOT NULL,
                            internal_memory_size TEXT NOT NULL,
                            ram_size TEXT NOT NULL,
                            FOREIGN KEY (product_id) REFERENCES product(id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createLaptopTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                            CREATE TABLE IF NOT EXISTS laptop (
                            digital_product_id INTEGER PRIMARY KEY,
                            gpu_model TEXT NOT NULL,
                            has_bluetooth BOOLEAN NOT NULL,
                            has_webcam BOOLEAN NOT NULL,
                            FOREIGN KEY (digital_product_id) REFERENCES digital_product(id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createMobileTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                            CREATE TABLE IF NOT EXISTS mobile (
                            digital_product_id INTEGER PRIMARY KEY,
                            rear_camera_resolution TEXT NOT NULL,
                            front_camera_resolution TEXT NOT NULL,
                            network TEXT NOT NULL,
                            FOREIGN KEY (digital_product_id) REFERENCES digital_product(id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createBookTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                            CREATE TABLE IF NOT EXISTS book (
                            product_id INTEGER PRIMARY KEY,
                            author_name TEXT NOT NULL,
                            page_count INTEGER NOT NULL,
                            genre TEXT NOT NULL,
                            age_category TEXT NOT NULL,
                            isbn TEXT UNIQUE NOT NULL,
                            FOREIGN KEY (product_id) REFERENCES product(id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createShoppingCartTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                            CREATE TABLE IF NOT EXISTS shopping_cart (
                            customer_id INTEGER,
                            product_id INTEGER,
                            count INTEGER NOT NULL,

                            PRIMARY KEY (customer_id, product_id),
                            FOREIGN KEY (customer_id) REFERENCES customer(user_id),
                            FOREIGN KEY (product_id) REFERENCES product(id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createAddressTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                            CREATE TABLE IF NOT EXISTS address (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            user_id INTEGER NOT NULL,
                            title TEXT NOT NULL,
                            state TEXT NOT NULL,
                            city TEXT NOT NULL,
                            description TEXT NOT NULL,
                            FOREIGN KEY (user_id) REFERENCES user(id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createOrderTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                            CREATE TABLE "order" (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            customer_id INTEGER NOT NULL,
                            total_price REAL NOT NULL,
                            shipping_cost REAL NOT NULL,
                            created_at TEXT NOT NULL,
                            address_title TEXT NOT NULL,
                            address_state TEXT NOT NULL,
                            address_city TEXT NOT NULL,
                            address_description TEXT NOT NULL,

                            FOREIGN KEY (customer_id) REFERENCES customer(user_id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createOrderItemTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                            CREATE TABLE order_item (
                            order_id INTEGER NOT NULL,
                            product_id INTEGER NOT NULL,
                            count INTEGER NOT NULL,
                            FOREIGN KEY (order_id) REFERENCES "order"(id),
                            FOREIGN KEY (product_id) REFERENCES product(id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createWalletTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                            CREATE TABLE wallet (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            user_id INTEGER UNIQUE,
                            balance REAL NOT NULL DEFAULT 0,
                            FOREIGN KEY (user_id) REFERENCES user(id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createTransactionTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                            CREATE TABLE IF NOT EXISTS `transaction` (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            wallet_id INTEGER NOT NULL,
                            amount REAL NOT NULL,
                            date TEXT NOT NULL,
                            FOREIGN KEY (wallet_id) REFERENCES wallet(id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createProductRatingTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                            CREATE TABLE IF NOT EXISTS product_rating (
                            customer_id INTEGER NOT NULL,
                            product_id INTEGER NOT NULL,
                            rating INTEGER NOT NULL CHECK (rating BETWEEN 1 AND 5),
                            comment TEXT,
                            created_at TEXT NOT NULL,
                            PRIMARY KEY (customer_id, product_id),
                            FOREIGN KEY (customer_id) REFERENCES customer(user_id),
                            FOREIGN KEY (product_id) REFERENCES product(id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createSupportTicketTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                            CREATE TABLE IF NOT EXISTS support_ticket (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            customer_id INTEGER NOT NULL,
                            supporter_id INTEGER,
                            status TEXT NOT NULL CHECK (status IN ('registered', 'in_progress', 'closed')),
                            create_at TEXT NOT NULL,
                            answer_at TEXT,
                            title TEXT NOT NULL,
                            user_message TEXT NOT NULL,
                            support_message TEXT,
                            FOREIGN KEY (customer_id) REFERENCES customer(user_id),
                            FOREIGN KEY (supporter_id) REFERENCES supporter(user_id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createDiscountCodeTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                                CREATE TABLE discount_code (
                                id INTEGER PRIMARY KEY AUTOINCREMENT,
                                code TEXT UNIQUE NOT NULL,
                                count INTEGER DEFAULT 0,
                                is_global BOOLEAN NOT NULL DEFAULT 0,
                                is_unlimited BOOLEAN NOT NULL DEFAULT 0,
                                type TEXT CHECK(type IN ('PERCENTAGE', 'FIXED_AMOUNT')) NOT NULL,
                                amount REAL NOT NULL);""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createEligibleCustomersTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                                CREATE TABLE eligible_customer (
                                discount_id INTEGER,
                                customer_id INTEGER,
                                FOREIGN KEY (discount_id) REFERENCES discount_code(id),
                                FOREIGN KEY (customer_id) REFERENCES customer(user_id),
                                PRIMARY KEY (discount_id, customer_id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createVendiloPlusTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                                CREATE TABLE vendilo_plus (
                                id INTEGER PRIMARY KEY AUTOINCREMENT,
                                customer_id INTEGER NOT NULL,
                                start_date TEXT NOT NULL,
                                end_date TEXT NOT NULL,
                                subscription_plan TEXT NOT NULL,
                                FOREIGN KEY (customer_id) REFERENCES customer(user_id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createNotificationTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                                CREATE TABLE IF NOT EXISTS notification (
                                id INTEGER PRIMARY KEY AUTOINCREMENT,
                                customer_id INTEGER NOT NULL,
                                type TEXT NOT NULL,
                                title TEXT NOT NULL,
                                body TEXT,
                                target_id INTEGER,
                                created_at TEXT NOT NULL,
                                is_read BOOLEAN NOT NULL DEFAULT 0,
                                FOREIGN KEY (customer_id) REFERENCES customer(user_id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createRestockNotificationTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                                CREATE TABLE IF NOT EXISTS restock_notification (
                                id INTEGER PRIMARY KEY AUTOINCREMENT,
                                customer_id INTEGER NOT NULL,
                                product_id INTEGER NOT NULL,
                                created_at TEXT NOT NULL,
                                notified BOOLEAN NOT NULL DEFAULT 0,

                                FOREIGN KEY (customer_id) REFERENCES customer(user_id),
                                FOREIGN KEY (product_id) REFERENCES product(id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createSupporterAllowedRequestTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                                CREATE TABLE "supporter_allowed_request" (
                                supporter_id INTEGER NOT NULL,
                                request_type TEXT NOT NULL CHECK (
                                request_type IN (
                                    'authentication', 
                                    'quality_report', 
                                    'order_discrepancy', 
                                    'order_not_received', 
                                    'setting')),
                                PRIMARY KEY (supporter_id, request_type),
                                FOREIGN KEY (supporter_id) REFERENCES supporter(user_id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }

    public static void createManagerMessageTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                                CREATE TABLE IF NOT EXISTS manager_message (
                                id INTEGER PRIMARY KEY AUTOINCREMENT,
                                manager_id INTEGER NOT NULL,
                                title TEXT NOT NULL,
                                message TEXT NOT NULL,
                                FOREIGN KEY (manager_id) REFERENCES manager(user_id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }
}
