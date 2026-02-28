package simulator.factories;

import org.json.JSONObject;
import simulator.model.DefaultRegion;
import simulator.model.Region;

public class DefaultRegionBuilder extends Builder<Region> {

    public DefaultRegionBuilder() {
        super("default","create a Default region");
    }

    @Override
    public Region createInstance(JSONObject data) {
        return new DefaultRegion();
    }
}
