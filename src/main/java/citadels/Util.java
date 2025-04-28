package citadels;

import processing.data.JSONArray;
import processing.data.JSONObject;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;

public class Util {
    private static final Scanner scanner = new Scanner(System.in);

    /* IO Methods */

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

    /* JSON Methods */

    /**
     * Converts an array of objects into a JSONArray.
     * @param objects the objects to be converted into a JSONArray.
     * @return the converted JSONArray.
     * @param <T> objects GameObject type.
     */
    static public <T extends GameObject> JSONArray toJSONArray(AbstractList<T> objects) {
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
     * @param <C> the type of the AbstractList<T> resultArray.
     */
    @SuppressWarnings("unchecked")
    static public <T extends GameObject, C extends AbstractList<T>> void loadJSONArray(JSONArray jsonArray, C resultArray, T stub) {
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
    static public String arrayStringify(ArrayList<String> strings) {
        return strings.toString();
    }

    /**
     * Converts a string into an array of strings.
     * @param string the string to be converted into an array of strings.
     * @return the converted array of strings.
     */
    static public ArrayList<String> arrayParse(String string) {
        return new ArrayList<>(Arrays.asList(string.substring(1, string.length() - 1).split(", ")));
    }
}