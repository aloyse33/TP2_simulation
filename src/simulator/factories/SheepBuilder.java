package simulator.factories;

import org.json.JSONArray;
import org.json.JSONObject;
import simulator.misc.Utils;
import simulator.misc.Vector2D;
import simulator.model.Animal;
import simulator.model.SelectionStrategy;
import simulator.model.Sheep;

public class SheepBuilder extends Builder<Animal> {

    Factory<SelectionStrategy> strategyFactory;

    //Constructor
    public SheepBuilder(Factory<SelectionStrategy> strategyFactory) {
        super("sheep", "Create a sheep");
        this.strategyFactory = strategyFactory;
    }

    @Override
    public void fillInData(JSONObject o) {
        o.put(
            "mate_strategy",
            "SelectionStrategy:(SelectFirst, SelectClosest, SelectYoungest)"
        );
        o.put(
            "danger_strategy",
            "SelectionStrategy:(SelectFirst, SelectClosest, SelectYoungest)"
        );

        JSONObject pos = new JSONObject();
        pos.put("x_range", "double, double :(the x range of the sheep)");
        pos.put("y_range", "double, double :(the y range of the sheep)");
        o.put("pos", pos);
    }

    @Override
    public Animal createInstance(JSONObject data) {
        SelectionStrategy mate = new simulator.model.SelectFirst();
        if (data.has("mate_strategy")) {
            mate = strategyFactory.createInstance(
                data.getJSONObject("mate_strategy")
            );
        }

        SelectionStrategy danger = new simulator.model.SelectFirst();
        if (data.has("danger_strategy")) {
            danger = strategyFactory.createInstance(
                data.getJSONObject("danger_strategy")
            );
        }

        Vector2D pos = null;
        if (data.has("pos")) {
            JSONObject p = data.getJSONObject("pos");
            JSONArray x_range = p.getJSONArray("x_range");
            JSONArray y_range = p.getJSONArray("y_range");

            double x = Utils.RAND.nextDouble(
                x_range.getDouble(0),
                x_range.getDouble(1)
            );
            double y = Utils.RAND.nextDouble(
                y_range.getDouble(0),
                y_range.getDouble(1)
            );
            pos = new Vector2D(x, y);
        }
        return new Sheep(mate, danger, pos);
    }
}
