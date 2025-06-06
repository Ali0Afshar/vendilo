package ir.ac.kntu.models;

import ir.ac.kntu.enums.DigitalProductType;
import ir.ac.kntu.enums.ProductType;

public class Laptop extends DigitalProduct {
    private String gpuModel;
    private boolean hasBluetooth;
    private boolean hasWebcam;

    public Laptop(ProductType type, String name, double price, DigitalProductType digitalProductType, String brand,
            String internalMemorySize, String ramSize, String gpuModel, boolean hasBluetooth, boolean hasWebcam,
            int count, int sellerId) {

        super(type, name, price, digitalProductType, brand, internalMemorySize, ramSize, count, sellerId);
        this.gpuModel = gpuModel;
        this.hasBluetooth = hasBluetooth;
        this.hasWebcam = hasWebcam;
    }

    public String getGpuModel() {
        return gpuModel;
    }

    public boolean hasBluetooth() {
        return hasBluetooth;
    }

    public boolean hasWebcam() {
        return hasWebcam;
    }

    @Override
    public String getProductDetail() {
        String hasBluetooth;
        String hasWebcam;

        if (this.hasBluetooth) {
            hasBluetooth = "Yes";
        } else {
            hasBluetooth = "No";
        }
        if (this.hasWebcam) {
            hasWebcam = "Yes";
        } else {
            hasWebcam = "No";
        }

        return super.getProductDetail() +
                "\nGPU model: " + gpuModel +
                "\nBluetooth: " + hasBluetooth +
                "\nWebcam: " + hasWebcam;
    }

    @Override
    public String getProductDetailForSeller() {
        String hasBluetooth;
        String hasWebcam;

        if (this.hasBluetooth) {
            hasBluetooth = "Yes";
        } else {
            hasBluetooth = "No";
        }
        if (this.hasWebcam) {
            hasWebcam = "Yes";
        } else {
            hasWebcam = "No";
        }

        return super.getProductDetailForSeller() +
                "\nGPU model: " + gpuModel +
                "\nBluetooth: " + hasBluetooth +
                "\nWebcam: " + hasWebcam;
    }
}
