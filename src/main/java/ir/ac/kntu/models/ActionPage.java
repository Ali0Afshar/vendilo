package ir.ac.kntu.models;

import ir.ac.kntu.util.InputScanner;
import ir.ac.kntu.util.Printer;

public abstract class ActionPage implements Page {
    private int step = 0;
    private boolean running = true;
    private String message;

    @Override
    public final void handle() {
        try {
            startPage();

            while (running) {
                printPrompt();
                String input = InputScanner.nextString();

                if ("esc".equalsIgnoreCase(input)) {
                    return;
                }

                handleInput(input);

                if (isComplete()) {
                    if (onComplete()) {
                        step = 0;
                        nextPage();
                        if (running) {
                            startPage();
                        }
                    } else {
                        Printer.printError("Operation failed.");
                        return;
                    }
                }
            }
        } catch (Exception e) {
            Printer.printError(e.getMessage());
            return;
        }
    }

    public void stopRunning() {
        running = false;
    }

    public String getMessage() {
        return "";
    }

    public void nextStep() {
        step++;
    }

    public int getStep() {
        return step;
    }

    public void startPage() {
        message = getMessage();
        Printer.printTitle(getPageTitle());
        if (!message.isEmpty()) {
            Printer.printLine(message);
        }
    }

    public abstract String getPageTitle();

    public abstract void printPrompt();

    public abstract void handleInput(String input);

    public abstract boolean isComplete();

    public abstract boolean onComplete();

    public abstract void nextPage();
}
