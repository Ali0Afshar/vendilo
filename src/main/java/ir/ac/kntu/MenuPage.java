package ir.ac.kntu;

public abstract class MenuPage implements Page{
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
}
