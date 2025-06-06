package ir.ac.kntu;

import java.util.ArrayList;
import java.util.List;

import ir.ac.kntu.models.MenuPage;
import ir.ac.kntu.models.Seller;
import ir.ac.kntu.models.Supporter;
import ir.ac.kntu.util.Printer;

public class SupporterAuthenticationPage extends MenuPage {
    private int index = 0;

    private List<Seller> requests;
    private List<String> options = new ArrayList<>();

    private final int MAX_REQUEST_COUNT_DISPLAY = 5;

    public SupporterAuthenticationPage(Supporter supporter) {
        requests = supporter.getAuthenticationRequests();
        fillOptions();
    }

    @Override
    public void printMenu() {
        String title = "Authentication";
        String message = "Choice Option";

        if (requests.size() == 0) {
            String description = "There are no authentication requests.";
            Printer.printMenuWithDescription(title, description, options.toArray(new String[0]), message);
        } else {
            Printer.printMenu(title, options.toArray(new String[0]), message);
        }
    }

    @Override
    public void handleOption() {
        int optionIndex = getIntOption(options.size()) - 1;

        switch (options.get(optionIndex)) {
            case "Previous" -> index -= MAX_REQUEST_COUNT_DISPLAY;
            case "Next" -> index += MAX_REQUEST_COUNT_DISPLAY;
            case "Back" -> stopRunning();
            case "Exit" -> System.exit(0);
            default -> {
                Seller selectedRequest = requests.get(index + optionIndex);
                new AuthenticationRequestDetailsPage(selectedRequest).handle();
            }
        }

        fillOptions();
    }

    private void fillOptions() {
        options.clear();

        if (requests.size() == 0) {
            options.add("Back");
            options.add("Exit");
            return;
        }

        for (int i = index; i < requests.size() && i < index + MAX_REQUEST_COUNT_DISPLAY; i++) {
            options.add(requests.get(i).display());
        }

        if (index > 0) {
            options.add("Previous");
        }
        if (index + MAX_REQUEST_COUNT_DISPLAY < requests.size()) {
            options.add("Next");
        }

        options.add("Back");
        options.add("Exit");
    }
}
