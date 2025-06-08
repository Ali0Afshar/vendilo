package ir.ac.kntu.enums;

public enum SubscriptionPlan {
    ONE_MONTH(10, 1, "1 Month"),
    THREE_MONTHS(28, 3, "3 Months"),
    ONE_YEAR(100, 12, "1 Year");

    private final double price;
    private final int durationInMonths;
    private final String formattedDuration;

    SubscriptionPlan(double price, int durationInMonths, String formattedDuration) {
        this.price = price;
        this.durationInMonths = durationInMonths;
        this.formattedDuration = formattedDuration;
    }

    public double getPrice() {
        return price;
    }

    public int getDurationInMonths() {
        return durationInMonths;
    }

    public String getFormattedDuration() {
        return formattedDuration;
    }
}
