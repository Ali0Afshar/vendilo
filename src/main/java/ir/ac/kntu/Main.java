package ir.ac.kntu;

public class Main {

    public static void main(String[] args) {
        // clear terminal
        
        Page mainMenuPage = new RoleMenuPage();
        mainMenuPage.handle();

        // clear terminal
        InputScanner.closeScanner();
    }

}
