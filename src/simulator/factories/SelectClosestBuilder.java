package simulator.factories;

import org.json.JSONObject;

public class SelectClosestBuilder extends Builder<SelectionStrategy> {

    public SelectClosestBuilder() {
        super("closest","Take the closest animal in the list")
    }

    @Override
    public SelectionStrategy createInstance(JSONObject data) {
        return new SelectClosest();
    }
}
