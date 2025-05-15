package ir.ac.kntu;

public class Laptop extends DigitalProduct{
    private String gpuModel;
    private String hasBluetooth;
    private String hasWebcam;

    public Laptop(ProductType type, String name, float price, DigitalProductType digitalProductType, String brand,
            String internalMemorySize, String ramSize, String gpuModel, String hasBluetooth, String hasWebcam, int count, int sellerId) {

        super(type, name, price, digitalProductType, brand, internalMemorySize, ramSize, count, sellerId);
        this.gpuModel = gpuModel;
        this.hasBluetooth = hasBluetooth;
        this.hasWebcam = hasWebcam;
    }
}
