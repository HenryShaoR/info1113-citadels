package citadels;

import processing.data.JSONObject;

/**
 * Interface representing a game object that can be serialized to and from JSON format.
 * This interface provides methods for JSON serialization and object generation.
 */
public interface GameObject {
    /**
     * Exports the current object state to a JSON representation.
     *
     * @return JSONObject containing the serialized state of the game object
     */
    JSONObject exportJSON();

    /**
     * Loads the object state from a JSON representation.
     *
     * @param obj JSONObject containing the state to load into this object
     */
    void loadJSON(JSONObject obj);

    /**
     * Generates a stub version of this game object.
     *
     * @return A new instance of the game object with default/stub values
     */
    GameObject generateStub();
}
