package simulator.control;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import simulator.model.Region;

public class Controller {

    private Simulator sim;

    public Controller(Simulator sim) {
        this.sim = sim;
    }

    public void loadData(JSONObject data) {
        if (data.has("regions")) {
            // initialize the region factory
            List<Builder<Region>> regionBuilders = new ArrayList<>();
            regionBuilders.add(new DefaultRegionBuilder());
            regionBuilders.add(new DynamicSupplyRegionBuilder());
            Factory<Region> regionFactory = new BuilderBasedFactory<Region>(
                regionBuilders
            );
            JSONArray regions = data.getJSONArray("regions");
            for (JSONObject region : regions) {
                int rf = region.getJSONArray("rf").getInt(0);
                int rt = region.getJSONArray("rt").getInt(1);
                int cf = region.getJSONArray("cf").getInt(0);
                int ct = region.getJSONArray("ct").getInt(1);
                Region o = regionFactory.createInstance(
                    region.getJSONObject("spec")
                );
                for (int i = rf; i <= rt; i++) {
                    for (int j = cf; j <= ct; j++) {
                        sim.setRegion(i, j, o);
                    }
                }
            }
        }
        // initialize the strategies factory
        List<Builder<SelectionStrategy>> selectionStrategyBuilders =
            new ArrayList<>();
        selectionStrategyBuilders.add(new SelectFirstBuilder());
        selectionStrategyBuilders.add(new SelectClosestBuilder());
        selectionStrategyBuilders.add(new SelectYoungestBuilder());
        Factory<SelectionStrategy> selectionStrategyFactory =
            new BuilderBasedFactory<SelectionStrategy>(
                selectionStrategyBuilders
            );

        // initialize the animals factory
        List<Builder<Animal>> animalBuilders = new ArrayList<>();
        animalBuilders.add(new WolfBuilder(selectionStrategyFactory));
        animalBuilders.add(new SheepBuilder(selectionStrategyFactory));
        Factory<Animal> animalFactory = new BuilderBasedFactory<Animal>(
            animalBuilders
        );

        JSONArray animals = data.getJSONArray("animals");
        for (JSONObject a : animals) {
            int n = a.getInt("amount");
            Animal o = animalFactory.createInstance(a.getJSONObject("spec"));
            for (int i = 0; i < n; i++) {
                sim.addAnimal(o);
            }
        }
    }

    public void run(double t, double dt, boolean sv, OutputStream out) {
        JSONObject js = new JSONObject();
        js.put("in", sim.asJSON());
        SimpleObjectViewer view = null;
        if (sv) {
            MapInfo m = sim.getMapInfo();
            view = new SimpleObjectViewer(
                "[ECOSYSTEM]",
                m.getWidth(),
                m.getHeight(),
                m.getCols(),
                m.getRows()
            );
            view.update(toAnimalsInfo(sim.getAnimals()), sim.getTime(), dt);
        }

        while (sim.getTime() <= t) {
            sim.advance(dt);
            if (sv) view.update(
                toAnimalsInfo(sim.getAnimals()),
                sim.getTime(),
                dt
            );
        }
        js.put("out", sim.asJSON());
        if (sv) view.close();
    }
    PrintStream p = new PrintStream(out);
    p.println(js.toString());
}
