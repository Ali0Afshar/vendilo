package ir.ac.kntu;

import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.Page;

public class Main {

    public static void main(String[] args) {
        // clear terminal

        // Page roleMenuPage = new RolePage();
        // roleMenuPage.handle();

        // // clear terminal
        // InputScanner.closeScanner();

        Customer customer = new Customer(9, "Fatemeh", "Ebrahimi", "fatemeh.ebrahimi@example.com", "09136669911", "M@rket#C");
        Page customerMainMenuPage = new CustomerMainMenuPage(customer);
        customerMainMenuPage.handle();

        // Seller seller = new Seller(2, "S3ll#r2024", "Sara", "Mohammadi", "SaraStore",
        // "2345678901", "09129876543", "Isfahan", "D4E5F6", SellerStatus.APPROVED);
        // Page sellerMainMenuPage = new SellerMainMenuPage(seller);
        // sellerMainMenuPage.handle();

        // Supporter supporter = new Supporter(1, "Reza Ahmadi", "reza_support", "Supp0rt#123");
        // Page sellerMainMenuPage = new SupporterMainMenuPage(supporter);
        // sellerMainMenuPage.handle();

        // DatabaseInitializer.initialize();
    }

}
