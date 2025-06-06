package ir.ac.kntu.models;

import ir.ac.kntu.enums.ProductType;

public class Book extends Product {
    private String authorName;
    private int pageCount;
    private String genre;
    private String ageCategory;
    private String isbn;

    public Book(ProductType type, String name, double price, String authorName, int pageCount, String genre,
            String ageCategory, String isbn, int count, int sellerId) {

        super(type, name, price, count, sellerId);
        this.authorName = authorName;
        this.pageCount = pageCount;
        this.genre = genre;
        this.ageCategory = ageCategory;
        this.isbn = isbn;
    }

    public String getAuthorName() {
        return authorName;
    }

    public int getPageCount() {
        return pageCount;
    }

    public String getGenre() {
        return genre;
    }

    public String getAgeCategory() {
        return ageCategory;
    }

    public String getIsbn() {
        return isbn;
    }

    @Override
    public String getProductDetail() {
        return super.getProductDetail() +
                "\nAuthor name: " + authorName +
                "\nNumber of page: " + pageCount +
                "\nGenre: " + genre +
                "\nAge group: " + ageCategory +
                "\nISBN: " + isbn;
    }

    @Override
    public String getProductDetailForSeller() {
        return super.getProductDetailForSeller() +
                "\nAuthor name: " + authorName +
                "\nNumber of page: " + pageCount +
                "\nGenre: " + genre +
                "\nAge group: " + ageCategory +
                "\nISBN: " + isbn;
    }
}
