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
    }

    public static void createUserTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute("""
                            CREATE TABLE IF NOT EXISTS users (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            type TEXT NOT NULL CHECK (type IN ('customer', 'seller', 'supporter')),
                            password TEXT NOT NULL);""");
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
                            CREATE TABLE IF NOT EXISTS customers (
                            user_id INTEGER PRIMARY KEY,
                            email TEXT NOT NULL UNIQUE,
                            first_name TEXT NOT NULL,
                            last_name TEXT NOT NULL,
                            phone TEXT NOT NULL UNIQUE,
                            FOREIGN KEY (user_id) REFERENCES users(id));""");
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
                            CREATE TABLE IF NOT EXISTS sellers (
                            user_id INTEGER PRIMARY KEY,
                            first_name TEXT NOT NULL,
                            last_name TEXT NOT NULL,
                            store_title TEXT NOT NULL UNIQUE,
                            national_code TEXT NOT NULL UNIQUE,
                            phone_number TEXT NOT NULL UNIQUE,
                            state TEXT NOT NULL,
                            store_code TEXT NOT NULL UNIQUE,
                            FOREIGN KEY (user_id) REFERENCES users(id));""");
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
                            CREATE TABLE IF NOT EXISTS supporters (
                            user_id INTEGER PRIMARY KEY,
                            name TEXT NOT NULL,
                            username TEXT NOT NULL UNIQUE,
                            FOREIGN KEY (user_id) REFERENCES users(id));""");
                }
            }
        } catch (SQLException e) {
            System.err.println("initializing database -> " + e.getMessage());
        }
    }
}
