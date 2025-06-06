package ir.ac.kntu.util;

import java.util.Comparator;
import java.util.List;

import ir.ac.kntu.enums.SortOrder;
import ir.ac.kntu.models.Product;

public class ProductUtils {
    public static SortOrder sortProduct(List<Product> products, String sortBy) {
        return switch (sortBy) {
            case "price" -> {
                products.sort(Comparator.comparingDouble(product -> product.getPrice()));
                yield SortOrder.ASCENDING;
            }
            case "averageRating" -> {
                products.sort(Comparator.comparingDouble((Product p) -> p.getAverageRating()).reversed());
                yield SortOrder.DESCENDING;
            }
            default -> SortOrder.UNKNOWN;
        };
    }
}
