package citadels;

import processing.data.JSONArray;
import processing.data.JSONObject;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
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

    static public <T extends GameObject> JSONArray toJSONArray(AbstractList<T> objects) {
        JSONArray array = new JSONArray();
        for (GameObject obj : objects) {
            array.append(obj.exportJSON());
        }
        return array;
    }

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

    static public String arrayStringify(ArrayList<String> strings) {
        return strings.toString();
    }

    static public ArrayList<String> arrayParse(String string) {
        return new ArrayList<>(Arrays.asList(string.substring(1, string.length() - 1).split(", ")));
    }
}