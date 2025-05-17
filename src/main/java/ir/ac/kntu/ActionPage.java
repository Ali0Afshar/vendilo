package ir.ac.kntu;

public abstract class ActionPage implements Page{
    private int step = 0;
    private String message = getMessage();
    
    @Override
    public final void handle() {
        try {
            Printer.printTitle(getPageTitle());
            if (!message.isEmpty()) {
                Printer.printLine(message);
            }
            
            while (true) {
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

    public String getMessage() {
        return "";
    }

    public void nextStep() {
        step++;
    }

    public int getStep() {
        return step;
    }

    public abstract String getPageTitle();

    public abstract void printPrompt();

    public abstract void handleInput(String input);

    public abstract boolean isComplete();

    public abstract boolean onComplete();

    public abstract void nextPage(); 
}
