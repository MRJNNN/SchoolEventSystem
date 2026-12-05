// ==============================================
// FILE 5: InputHelper.java
// ==============================================
import java.util.Scanner;

class InputHelper {

    public static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number. Try again.");
            }
        }
    }

    public static String readText(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println(" Please enter something. Cannot be empty.");
        }
    }

    public static int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            int number = readInt(scanner, prompt);
            if (number > 0) {
                return number;
            }
            System.out.println("Number must be greater than zero. Try again.");
        }
    }
}
