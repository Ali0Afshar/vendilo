package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.enums.TextColor;
import ir.ac.kntu.models.Address;
import ir.ac.kntu.models.Customer;
import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Product;
import ir.ac.kntu.util.Printer;

public class ShoppingPage extends MenuPage {
    private Customer customer;
    private Address selectedAddress;
    private double cartPrice;
    private double shippingPrice;

    private List<Product> products;
    private List<String> options = new ArrayList<>();

    public ShoppingPage(Customer customer, Address selectedAddress) {
        this.customer = customer;
        this.selectedAddress = selectedAddress;
        products = customer.getShoppingCart().getProducts();
        cartPrice = customer.getShoppingCart().getTotalPrice(customer.isSubscription());
        shippingPrice = customer.getShoppingCart().getShippingCost(selectedAddress, customer.isSubscription());
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Shopping";
        String message = "Choice Option";
        String description = "";

        if (products.isEmpty()) {
            description = "Cart is empty";
        } else {
            for (Product product : products) {
                description += product.displayProductWithCountInShoppingCart(customer.getId()) +
                        "\n------------------------------\n";
            }

            description += "cart price: " + cartPrice +
                    "\nShipping cost: " + shippingPrice +
                    "\nTotal price: " + (shippingPrice + cartPrice);
        }

        Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
    }

    @Override
    public void handleOption() {
        int optionsIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionsIndex)) {
            case "Add discount code" -> {
                ApplyDiscountPage applyDiscountPage = new ApplyDiscountPage(customer, cartPrice);
                applyDiscountPage.handle();
                cartPrice = applyDiscountPage.getAmount();
                customer.getShoppingCart().setTotalPrice(cartPrice);
            }
            case "Buy" -> {
                handleBuyOption();
                fillOptions();
            }
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {}
        }
    }

    private void handleBuyOption() {
        boolean canBuy = true;

        for (Product product : products) {
            if (product.getCount() < customer.getShoppingCart().getProductCount(product.getId())) {
                Printer.printError("This quantity of product " + product.getName() + " is not available");
                canBuy = false;
            }
        }

        if (customer.getWallet().getBalance() < cartPrice + shippingPrice) {
            Printer.printError("Insufficient funds. You have $" + customer.getWallet().getBalance() +
                    " in your account, but your cart is $" + cartPrice + shippingPrice + ".");
            canBuy = false;
        }

        if (canBuy) {
            customer.buy(selectedAddress, cartPrice + shippingPrice);
            products.clear();
            Printer.printColored("The purchase was successful.", TextColor.GREEN);
        }
    }

    private void fillOptions() {
        options.clear();

        if (!products.isEmpty()) {
            options.add("Add discount code");
            options.add("Buy");
        }

        options.add("Back");
        options.add("Exit");
    }
}
