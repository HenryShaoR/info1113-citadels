package citadels;

public class Util {
    static public void print(String format, Object... args) {
        System.out.printf(format, args);
    }
    static public void println(String format, Object... args) {
        System.out.printf(format + "\n", args);
    }
}
