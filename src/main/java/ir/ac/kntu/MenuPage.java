package ir.ac.kntu;

public abstract class MenuPage implements Page{
    @Override
    public final void handle() {
        do {
            if (!handleOption()) {
                return;
            }
        } while (true);
    }

    public abstract void printMenu();

    public abstract boolean handleOption();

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
