package ir.ac.kntu;

public class ProductDetailPage extends MenuPage{
    private Product product;

    public ProductDetailPage(Product product) {
        this.product = product;
    }

    @Override
    public void printMenu() {
        String title = "Product";
        String message = "Choice Option";
        String[] options = {"Add to shopping cart", "Back", "Exit"};
        String description = product.getProductDetail();

        Printer.printMenuWithDescription(title, description, options, message);
    }   
}
