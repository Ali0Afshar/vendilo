package ir.ac.kntu;

public abstract class DigitalProduct extends Product{
    private DigitalProductType digitalProductType;
    private String brand;
	private String internalMemorySize;
	private String ramSize;

    public DigitalProduct(ProductType type, String name, float price, DigitalProductType digitalProductType, String brand,
            String internalMemorySize, String ramSize, int count, int sellerId) {

        super(type, name, price, count, sellerId);
        this.digitalProductType = digitalProductType;
        this.brand = brand;
        this.internalMemorySize = internalMemorySize;
        this.ramSize = ramSize;
    }


}

enum DigitalProductType {
    MOBILE, LAPTOP
}
