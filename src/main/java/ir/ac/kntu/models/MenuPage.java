package ir.ac.kntu.models;

import ir.ac.kntu.util.InputScanner;
import ir.ac.kntu.util.Printer;

public abstract class MenuPage implements Page {
    private boolean running = true;

    @Override
    public final void handle() {
        while (running) {
            handleOption();
        }
    }

    public abstract void printMenu();

    public abstract void handleOption();

    public void stopRunning() {
        running = false;
    }

    public <E extends Enum<E>> E getOption(Class<E> enumClass) {
        E option;

        do {
            try {
                printMenu();
                option = InputScanner.nextOption(enumClass);
                return option;
            } catch (Exception e) {
                Printer.printError(e.getMessage());
            }
        } while (true);
    }

    public int getIntOption(int max) {
        int option;

        do {
            try {
                printMenu();
                option = InputScanner.nextInt();
                if (option >= 1 && option <= max) {
                    return option;
                } else {
                    Printer.printError("Entered number out of range.");
                }
            } catch (Exception e) {
                Printer.printError(e.getMessage());
            }
        } while (true);
    }
}
