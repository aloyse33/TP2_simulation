package simulator.factories;

import org.json.JSONObject;
import simulator.model.SelectFirst;
import simulator.model.SelectionStrategy;

public class SelectFirstBuilder extends Builder<SelectionStrategy> {

    //Constructor
    public SelectFirstBuilder() {
        super("first", "Take the first animal in the list");
    }

    @Override
    public SelectionStrategy createInstance(JSONObject data) {
        return new SelectFirst();
    }
}
