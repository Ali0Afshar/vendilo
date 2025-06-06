package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Product;
import ir.ac.kntu.models.Seller;
import ir.ac.kntu.util.Printer;
import ir.ac.kntu.util.ProductUtils;

public class SellerProductPage extends MenuPage {
    private Seller seller;
    private int index = 0;
    private boolean ascending = true;
    private final int MAX_PRODUCT_COUNT_DISPLAY = 5;

    private List<Product> products;
    private List<String> options = new ArrayList<>();

    public SellerProductPage(Seller seller) {
        this.seller = seller;
        products = seller.getProducts();
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Search";
        String message = "Choice Option";

        if (products.size() == 0) {
            String description = "You have no products.";
            Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
        } else {
            Printer.printMenu(title, options.toArray(new String[0]), message);
        }
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Add new product" -> {
                new AddNewProductPage(seller).handle();
                products = seller.getProducts();
                index = 0;
            }
            case "Sort by price" -> {
                ProductUtils.sortProduct(products, "price");
                index = 0;
            }
            case "Sort by rating" -> {
                ProductUtils.sortProduct(products, "averageRating");
                index = 0;
            }
            case "Ascending" -> {
                index = 0;
                if (!ascending) {
                    products = products.reversed();
                    ascending = false;
                }
            }
            case "Descending" -> {
                index = 0;
                if (ascending) {
                    products = products.reversed();
                    ascending = true;
                }
            }
            case "Previous" -> index -= MAX_PRODUCT_COUNT_DISPLAY;
            case "Next" -> index += MAX_PRODUCT_COUNT_DISPLAY;
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {
                Product selectedProduct = products.get(index + optionIndex);
                new SellerProductDetailPage(selectedProduct).handle();
            }
        }

        fillOptions();
    }

    private void fillOptions() {
        if (products.size() == 0) {
            options.add("Add new product");
            options.add("Back");
            options.add("Exit");
            return;
        }

        options.clear();

        for (int i = index; i < products.size() && i < index + MAX_PRODUCT_COUNT_DISPLAY; i++) {
            options.add(products.get(i).displayProduct());
        }

        options.add("Add new product");
        options.add("Sort by price");
        options.add("Sort by rating");
        options.add("Ascending");
        options.add("Descending");

        if (index > 0) {
            options.add("Previous");
        }
        if (index + MAX_PRODUCT_COUNT_DISPLAY < products.size()) {
            options.add("Next");
        }

        options.add("Back");
        options.add("Exit");
    }

}
