package simulator.factories;

import org.json.JSONObject;

public class DefaultRegionBuilder extends Builder<Region> {

    public DefaultRegionBuilder() {
        super("default","create a Default region")
    }

    @Override
    public Region createInstance(JSONObject data) {
        return new DefaultRegion();
    }
}
