package at.pyte.helper;

import java.math.BigDecimal;
import java.util.Scanner;

public class InputHelper {
    static final Scanner input = new Scanner(System.in);

    public static int getIntRange(String message, int min, int max) { // does not allow 0
        while (true) {
            System.out.print(message);
            String line = input.nextLine();

            try {
                int parsed = Integer.parseInt(line);
                if (parsed < min || parsed > max)
                    throw new NumberFormatException();
                return parsed;
            } catch (NumberFormatException e) {
                System.out.println("Invalid Input!");
            }
        }
    }

    public static BigDecimal getBigDecimal(String message) {
        while (true) {
            System.out.print(message);
            String line = input.nextLine();

            try {
                return new BigDecimal(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid Input!");
            }
        }
    }

    public static String stringInput(String message) {
        while (true) {
            System.out.print(message);
            String line = input.nextLine();

            if (!line.isEmpty() && !line.isBlank())
                return line.trim();
            else
                System.out.println("Invalid Input");
        }
    }

    public static boolean askYesNo(String message) {
        String line;
        while (true) {
            System.out.println(message + " (y/n) ");
            line = input.nextLine();

            if (line.equals("y") || line.equals("yes"))
                return true;
            else if (line.equals("n") || line.equals("no"))
                return false;
            else
                System.out.println("Invalid Input!");
        }
    }

}