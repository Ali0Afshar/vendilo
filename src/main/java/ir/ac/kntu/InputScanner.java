package ir.ac.kntu;

import java.util.Scanner;

public class InputScanner {

    private static final Scanner scanner = new Scanner(System.in);

    public static <E extends Enum<E>> E nextOption(Class<E> enumClass) {
        String choice = scanner.nextLine();

        try {
            int intChoice = Integer.parseInt(choice);
            E[] values = enumClass.getEnumConstants();

            if (intChoice < 1 || intChoice > values.length) {
                throw new IllegalArgumentException("Error: Entered number out of range.");
            }

            return values[intChoice - 1];
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Error: Just number allowed.");
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("Error: Unknown error.");
        }
    }

    public static String nextString() {
        return scanner.nextLine();
    }

    public static void closeScanner() {
        scanner.close();
    }

}
