package ir.ac.kntu.models;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import ir.ac.kntu.enums.SubscriptionPlan;
import ir.ac.kntu.util.Calendar;

public class VendiloPlus {
    private Instant startDate;
    private Instant endDate;
    private SubscriptionPlan plan;

    private final static double PRODUCT_DISCOUNTS_PERCENTAGE = 5;
    private final static double SAME_STATE_SHIPPING_COST = 0;
    private final static double NORMAL_SHIPPING_COST_FACTOR = (double) 1 / 3;

    public VendiloPlus(Instant startDate, SubscriptionPlan plan) {
        this.startDate = startDate;
        this.plan = plan;

        LocalDateTime startLocalDate = LocalDateTime.ofInstant(startDate, ZoneId.systemDefault());
        LocalDateTime endLocalDate = startLocalDate.plusMonths(plan.getDurationInMonths());

        this.endDate = endLocalDate.atZone(ZoneId.systemDefault()).toInstant();
    }

    public static double getPRODUCT_DISCOUNTS_PERCENTAGE() {
        return PRODUCT_DISCOUNTS_PERCENTAGE;
    }

    public static double getSAME_STATE_SHIPPING_COST() {
        return SAME_STATE_SHIPPING_COST;
    }

    public static double getNORMAL_SHIPPING_COST_FACTOR() {
        return NORMAL_SHIPPING_COST_FACTOR;
    }

    public Instant getStartDate() {
        return startDate;
    }

    public Instant getEndDate() {
        return endDate;
    }

    public SubscriptionPlan getPlan() {
        return plan;
    }

    public boolean isActive() {
        return Calendar.now().isBefore(endDate);
    }

    public String display() {
        if (isActive()) {
            return "Your subscription starts on " + Calendar.formatReadable(startDate) +
                    " and ends on " + Calendar.formatReadable(endDate) +
                    "\nPlan: " + plan.getFormattedDuration();
        }

        return "You are not subscribed";
    }
}
