package simulator.factories;

import org.json.JSONObject;
import simulator.model.SelectYoungest;
import simulator.model.SelectionStrategy;

public class SelectYoungestBuilder extends Builder<SelectionStrategy> {

    //Constructor
    public SelectYoungestBuilder() {
        super("youngest", "Take the youngest animal in the list");
    }

    @Override
    public SelectionStrategy createInstance(JSONObject data) {
        return new SelectYoungest();
    }
}
