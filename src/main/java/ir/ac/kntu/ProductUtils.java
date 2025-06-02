package ir.ac.kntu;

import java.util.Comparator;
import java.util.List;

public class ProductUtils {
    public static void sortProduct(List<Product> products, String sortBy) {
        switch (sortBy) {
            case "price" -> products.sort(Comparator.comparingDouble(product -> product.getPrice()));
            case "averageRating" ->
                products.sort(Comparator.comparingDouble((Product p) -> p.getAverageRating()).reversed());
            default -> {
                /* log */}
        }
    }
}
