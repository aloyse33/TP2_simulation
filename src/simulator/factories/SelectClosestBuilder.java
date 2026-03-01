package simulator.factories;

import org.json.JSONObject;
import simulator.model.SelectClosest;
import simulator.model.SelectionStrategy;

public class SelectClosestBuilder extends Builder<SelectionStrategy> {

    //Constructor
    public SelectClosestBuilder() {
        super("closest", "Take the closest animal in the list");
    }

    @Override
    public SelectionStrategy createInstance(JSONObject data) {
        return new SelectClosest();
    }
}
