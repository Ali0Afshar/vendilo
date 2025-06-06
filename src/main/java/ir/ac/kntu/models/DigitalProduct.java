package ir.ac.kntu.models;

import ir.ac.kntu.enums.DigitalProductType;
import ir.ac.kntu.enums.ProductType;

public abstract class DigitalProduct extends Product {
    private DigitalProductType digitalProductType;
    private String brand;
    private String internalMemorySize;
    private String ramSize;

    public DigitalProduct(ProductType type, String name, double price, DigitalProductType digitalProductType,
            String brand,
            String internalMemorySize, String ramSize, int count, int sellerId) {

        super(type, name, price, count, sellerId);
        this.digitalProductType = digitalProductType;
        this.brand = brand;
        this.internalMemorySize = internalMemorySize;
        this.ramSize = ramSize;
    }

    public DigitalProductType getDigitalProductType() {
        return digitalProductType;
    }

    public String getBrand() {
        return brand;
    }

    public String getInternalMemorySize() {
        return internalMemorySize;
    }

    public String getRamSize() {
        return ramSize;
    }

    @Override
    public String getProductDetail() {
        return super.getProductDetail() +
                "\nBrand: " + brand +
                "\nInternal memory size: " + internalMemorySize +
                "\nRAM size: " + ramSize;
    }

    @Override
    public String getProductDetailForSeller() {
        return super.getProductDetailForSeller() +
                "\nBrand: " + brand +
                "\nInternal memory size: " + internalMemorySize +
                "\nRAM size: " + ramSize;
    }
}
