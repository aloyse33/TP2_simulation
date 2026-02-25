package simulator.factories;

import org.json.JSONObject;

public class SelectYoungestBuilder extends Builder<SelectionStrategy> {

    public SelectYoungestBuilder() {
        super("youngest","Take the youngest animal in the list")
    }

    @Override
    public SelectionStrategy createInstance(JSONObject data) {
        return new SelectYoungest();
    }
}
