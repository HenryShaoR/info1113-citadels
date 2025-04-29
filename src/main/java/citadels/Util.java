package citadels;

import processing.data.JSONArray;
import processing.data.JSONObject;

import java.io.ByteArrayInputStream;
import java.util.*;

public class Util {
    private static Scanner scanner = new Scanner(System.in);
    private static Random rand = new Random();

    /* IO Methods */

    public static void print(String format, Object... args) {
        System.out.printf(format, args);
    }

    public static void println(String format, Object... args) {
        System.out.printf(format + "\n", args);
    }

    public static String input(String format, Object... args) {
        print(format, args);
        String input = scanner.nextLine();
        if (input.equals("exit") || input.equals("quit")) {
            throw new ExitException();
        }
        println(input);
        return input;
    }

    public static String input(String prompt) {
        print(prompt);
        String input = scanner.nextLine();
        if (input.equals("exit") || input.equals("quit")) {
            throw new ExitException();
        }
        println(input);
        return input;
    }

    public static String input() {
        return input("> ");
    }

    public static Random getRand() {
        return rand;
    }

    /* For Testing */

    public static void setIn(ByteArrayInputStream inputStream) {
        scanner = new Scanner(inputStream);
    }

    public static void resetRand(long seed) {
        rand = new Random(seed);
    }

    /* JSON Methods */

    /**
     * Converts an array of objects into a JSONArray.
     * @param objects the objects to be converted into a JSONArray.
     * @return the converted JSONArray.
     * @param <T> objects GameObject type.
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
     * @param jsonArray the JSON array to be loaded into the resultArray.
     * @param resultArray the result array that the jsonArray will be loaded into.
     * @param stub the stub object to be used to generate objects if the resultArray is smaller than the jsonArray.
     * @param <T> the type of the GameObject in the resultArray.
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
     * @param strings the strings to be converted into a string.
     * @return the converted string.
     */
    public static String arrayStringify(ArrayList<String> strings) {
        return strings.toString();
    }

    /**
     * Converts a string into an array of strings.
     * @param string the string to be converted into an array of strings.
     * @return the converted array of strings.
     */
    public static ArrayList<String> arrayParse(String string) {
        return new ArrayList<>(Arrays.asList(string.substring(1, string.length() - 1).split(", ")));
    }
}