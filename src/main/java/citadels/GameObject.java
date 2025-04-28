package citadels;

import processing.data.JSONObject;

public interface GameObject {
    void loadJSON(JSONObject obj);

    JSONObject exportJSON();

    GameObject generateStub();
}
