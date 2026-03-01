package simulator.factories;

import org.json.JSONArray;
import org.json.JSONObject;
import simulator.model.DynamicSupplyRegion;
import simulator.model.Region;

public class DynamicSupplyRegionBuilder extends Builder<Region> {

    //Constructor
    public DynamicSupplyRegionBuilder() {
        super("dynamic", "Create a dynamic region");
    }

    @Override
    public void fillInData(JSONObject o) {
        o.put("factor", "double :(the factor of the increase)");
        o.put("food", "double :(food available in the region)");
    }

    @Override
    public Region createInstance(JSONObject data) {
        double factor = 2.0;
        if (data.has("factor")) {
            factor = data.getDouble("factor");
        }

        double food = 1000.0;
        if (data.has("food")) {
            food = data.getDouble("food");
        }

        return new DynamicSupplyRegion(food, factor);
    }
}
