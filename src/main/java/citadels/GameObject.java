package citadels;

import processing.data.JSONObject;

public interface GameObject {
    JSONObject exportJSON();

    void loadJSON(JSONObject obj);

    GameObject generateStub();
}
