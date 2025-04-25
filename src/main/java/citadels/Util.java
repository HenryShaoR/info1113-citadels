package citadels;

import java.util.Scanner;

public class Util {
    private static final Scanner scanner = new Scanner(System.in);

    static public void print(String format, Object... args) {
        System.out.printf(format, args);
    }

    static public void println(String format, Object... args) {
        System.out.printf(format + "\n", args);
    }

    static public String input(String format, Object... args) {
        print(format, args);
        return scanner.nextLine();
    }

    static public String input(String prompt) {
        Util.print(prompt);
        return scanner.nextLine();
    }

    static public String input() {
        return input("> ");
    }
}
