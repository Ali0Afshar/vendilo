package ir.ac.kntu;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import ir.ac.kntu.database.SupporterDAO;
import ir.ac.kntu.models.Page;
import ir.ac.kntu.util.InputScanner;

public class Main {
    private static final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public static void main(String[] args) {
        // clear terminal

        scheduler.scheduleAtFixedRate(() -> SupporterDAO.autoRespondToOldTickets(), 0, 1, TimeUnit.MINUTES);

        Page roleMenuPage = new RolePage();
        roleMenuPage.handle();

        // clear terminal
        InputScanner.closeScanner();
    }
}
