package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.enums.DiscountCodeType;
import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.ActionPage;
import ir.ac.kntu.models.DiscountCode;
import ir.ac.kntu.models.FixAmountDiscount;
import ir.ac.kntu.models.Manager;
import ir.ac.kntu.models.PercentageDiscount;
import ir.ac.kntu.util.Printer;

public class CreateDiscountCodePage extends ActionPage {
    private Manager manager;
    private int customerId;
    private String code;
    private DiscountCodeType type;
    private double value;
    private int count;
    
    public CreateDiscountCodePage(Manager manager, int customerId) {
        this.manager = manager;
        this.customerId = customerId;
    }

    private final int STEP_COUNT = 4;

    @Override
    public String getPageTitle() {
        return "Create discount code";
    }

    @Override
    public void printPrompt() {
        switch (getStep()) {
            case 0 -> Printer.typeText("Enter discount code type (1. fix amount, 2. percentage): ");
            case 1 -> Printer.typeText("Enter discount code: ");
            case 2 -> Printer.typeText("Enter discount code value: ");
            case 3 -> Printer.typeText("Enter number of times it can be used: ");
            default -> {
            }
        }
    }

    @Override
    public void handleInput(String input) {
        switch (getStep()) {
            case 0 -> handleType(input);
            case 1 -> {
                code = input;
                nextStep();
            }
            case 2 -> handleValue(input);
            case 3 -> handleCount(input);
            default -> {
            }
        }
    }

    private void handleType(String input) {
        int typeIndex;

        try {
            typeIndex = Integer.parseInt(input);
        } catch (Exception e) {
            Printer.printError("Invalid input. just number allowed");
            return;
        }

        switch (typeIndex) {
            case 1 -> type = DiscountCodeType.FIXED_AMOUNT;
            case 2 -> type = DiscountCodeType.PERCENTAGE;
            default -> {
                Printer.printError("Invalid number");
                return;
            }
        }

        nextStep();
    }

    private void handleValue(String input) {
        try {
            value = Double.parseDouble(input);
        } catch (Exception e) {
            Printer.printError("Invalid input. just number allowed");
            return;
        }

        if (value < 0) {
            Printer.printError("Value can't be negative");
            return;
        }

        if (type.equals(DiscountCodeType.PERCENTAGE) && value > 100) {
            Printer.printError("Percentage can't be greater than 100");
            return;
        }

        nextStep();
    }

    private void handleCount(String input) {
        try {
            count = Integer.parseInt(input);
        } catch (Exception e) {
            Printer.printError("Invalid input. just number allowed");
            return;
        }

        if (count < 0) {
            Printer.printError("Discount code count can't be negative");
            return;
        }

        nextStep();
    }

    @Override
    public boolean isComplete() {
        return getStep() >= STEP_COUNT;
    }

    @Override
    public boolean onComplete() {
        DiscountCode discountCode;
        List<Integer> eligibleCustomer = new ArrayList<>();
        eligibleCustomer.add(customerId);

        if (type.equals(DiscountCodeType.FIXED_AMOUNT)) {
            discountCode = new FixAmountDiscount(-1, code, count, false, false, eligibleCustomer, value);
        } else if (type.equals(DiscountCodeType.PERCENTAGE)) {
            discountCode = new PercentageDiscount(-1, code, count, false, false, eligibleCustomer, value);
        } else {
            Printer.printError("Invalid discount code type");
            return false;
        }

        manager.addNewDiscountCode(discountCode);
        Printer.printColored("Discount code added successfully", TextColor.GREEN);
        return true;
    }

    @Override
    public void nextPage() {
        stopRunning();
    }
}
