package ir.ac.kntu;

import java.sql.Statement;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import ir.ac.kntu.database.Database;
import ir.ac.kntu.database.SupporterDAO;
import ir.ac.kntu.models.Page;
import ir.ac.kntu.util.InputScanner;
import ir.ac.kntu.util.Printer;

public class Main {
    private static final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public static void main(String[] args) {
        setupDatabase();
        // clear terminal

        scheduler.scheduleAtFixedRate(() -> SupporterDAO.autoRespondToOldTickets(), 0, 1, TimeUnit.HOURS);

        Page roleMenuPage = new RolePage();
        roleMenuPage.handle();

        // clear terminal
        InputScanner.closeScanner();
    }

    private static void setupDatabase() {
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement()) {
    
            stmt.execute("PRAGMA journal_mode=WAL;");
            stmt.execute("PRAGMA busy_timeout = 5000;");    
        } catch (SQLException e) {
            Printer.printError("Database setup failed: " + e.getMessage());
        }
    }
}
