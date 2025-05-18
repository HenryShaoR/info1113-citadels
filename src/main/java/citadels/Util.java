package citadels;

import processing.data.JSONArray;
import processing.data.JSONObject;

import java.io.ByteArrayInputStream;
import java.util.*;

/**
 * Utility class providing common functionality for I/O operations, random number generation,
 * and JSON data manipulation used throughout the Citadels game.
 */
public class Util {
    private static Scanner scanner = new Scanner(System.in);
    private static Random rand = new Random();

    /**
     * Private constructor to prevent instantiation and bypass testing instantiation of this utility class.
     */
    private Util() {
    }

    /* IO Methods */

    /**
     * Prints formatted text to standard output without a newline.
     *
     * @param format The format string
     * @param args   Arguments referenced by the format specifiers
     */
    public static void print(String format, Object... args) {
        System.out.printf(format, args);
    }

    /**
     * Prints formatted text to standard output with a newline.
     *
     * @param format The format string
     * @param args   Arguments referenced by the format specifiers
     */
    public static void println(String format, Object... args) {
        System.out.printf(format + "\n", args);
    }

    /**
     * Prompts for user input with a formatted message.
     *
     * @param format The format string for the prompt
     * @param args   Arguments referenced by the format specifiers
     * @return The user's input as a string
     */
    public static String input(String format, Object... args) {
        print(format, args);
        return scanner.nextLine();
    }

    /**
     * Prompts for user input with a simple message.
     *
     * @param prompt The prompt message to display
     * @return The user's input as a string
     */
    public static String input(String prompt) {
        print(prompt);
        return scanner.nextLine();
    }

    /**
     * Prompts for user input with a default prompt ("> ").
     *
     * @return The user's input as a string
     */
    public static String input() {
        return input("> ");
    }

    /**
     * Gets the random number generator instance.
     *
     * @return The Random instance used for generating random numbers
     */
    public static Random getRand() {
        return rand;
    }

    /* For Testing */

    /**
     * Sets a custom input stream for testing purposes.
     *
     * @param inputStream The ByteArrayInputStream to use for input
     */
    public static void setIn(ByteArrayInputStream inputStream) {
        scanner = new Scanner(inputStream);
    }

    /**
     * Resets the random number generator with a specific seed for testing purposes.
     *
     * @param seed The seed value to initialize the random number generator
     */
    public static void resetRand(long seed) {
        rand = new Random(seed);
    }

    /* JSON Methods */

    /**
     * Converts an array of objects into a JSONArray.
     *
     * @param objects the objects to be converted into a JSONArray.
     * @param <T>     objects GameObject type.
     * @return the converted JSONArray.
     */
    public static <T extends GameObject> JSONArray toJSONArray(AbstractList<T> objects) {
        JSONArray array = new JSONArray();
        for (GameObject obj : objects) {
            array.append(obj.exportJSON());
        }
        return array;
    }

    /**
     * Converts a JSONArray into an array of GameObject's.
     *
     * @param jsonArray   the JSON array to be loaded into the resultArray.
     * @param resultArray the result array that the jsonArray will be loaded into.
     * @param stub        the stub object to be used to generate objects if the resultArray is smaller than the jsonArray.
     * @param <T>         the type of the GameObject in the resultArray.
     */
    @SuppressWarnings("unchecked")
    public static <T extends GameObject> void loadJSONArray(JSONArray jsonArray, AbstractList<T> resultArray, T stub) {
        while (jsonArray.size() > resultArray.size()) {
            resultArray.add((T) stub.generateStub());
        }
        while (jsonArray.size() < resultArray.size()) {
            resultArray.remove(resultArray.size() - 1);
        }

        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject obj = jsonArray.getJSONObject(i);
            resultArray.get(i).loadJSON(obj);
        }
    }

    /**
     * Converts an array of strings into a string.
     *
     * @param strings the strings to be converted into a string.
     * @return the converted string.
     */
    public static String arrayStringify(ArrayList<String> strings) {
        return strings.toString();
    }

    /**
     * Converts a string into an array of strings.
     *
     * @param string the string to be converted into an array of strings.
     * @return the converted array of strings.
     */
    public static ArrayList<String> arrayParse(String string) {
        return new ArrayList<>(Arrays.asList(string.substring(1, string.length() - 1).split(", ")));
    }
}