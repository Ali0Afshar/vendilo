package ir.ac.kntu;

public class Book extends Product {
    private String authorName;
	private String pageCount;
    private String genre;
	private String ageCategory;
	private String isbn;

    public Book(ProductType type, String name, float price, String authorName, String pageCount, String genre,
            String ageCategory, String isbn, int count, int sellerId) {

        super(type, name, price, count, sellerId);
        this.authorName = authorName;
        this.pageCount = pageCount;
        this.genre = genre;
        this.ageCategory = ageCategory;
        this.isbn = isbn;
    }
    
}
