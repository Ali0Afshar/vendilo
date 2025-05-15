package ir.ac.kntu;

public class Main {

    public static void main(String[] args) {
        // clear terminal

        Page roleMenuPage = new RolePage();
        roleMenuPage.handle();

        // clear terminal
        InputScanner.closeScanner();
    }

}
