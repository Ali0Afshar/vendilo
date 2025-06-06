package ir.ac.kntu.models;

import ir.ac.kntu.enums.DigitalProductType;
import ir.ac.kntu.enums.ProductType;

public class Mobile extends DigitalProduct {
    private String rearCameraResolution;
    private String frontCameraResolution;
    private String network;

    public Mobile(ProductType type, String name, double price, DigitalProductType digitalProductType, String brand,
            String internalMemorySize, String ramSize, String rearCameraResolution, String frontCameraResolution,
            String network, int count, int sellerId) {

        super(type, name, price, digitalProductType, brand, internalMemorySize, ramSize, count, sellerId);
        this.rearCameraResolution = rearCameraResolution;
        this.frontCameraResolution = frontCameraResolution;
        this.network = network;
    }

    public String getRearCameraResolution() {
        return rearCameraResolution;
    }

    public String getFrontCameraResolution() {
        return frontCameraResolution;
    }

    public String getNetwork() {
        return network;
    }

    @Override
    public String getProductDetail() {
        return super.getProductDetail() +
                "\nRear camera resolution: " + rearCameraResolution +
                "\nFront camera resolution: " + frontCameraResolution +
                "\nNetwork: " + network;
    }

    @Override
    public String getProductDetailForSeller() {
        return super.getProductDetailForSeller() +
                "\nRear camera resolution: " + rearCameraResolution +
                "\nFront camera resolution: " + frontCameraResolution +
                "\nNetwork: " + network;
    }
}
