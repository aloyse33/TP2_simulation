package simulator.control;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import simulator.factories.*;
import simulator.model.*;
import simulator.view.SimpleObjectViewer;

public class Controller {

    private Simulator sim;

    //Constructor
    public Controller(Simulator sim) {
        this.sim = sim;
    }

    public void loadData(JSONObject data) {
        if (data.has("regions")) {
            JSONArray regions = data.getJSONArray("regions");
            loadRegion(regions);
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
        if (data.has("animals")) {
            JSONArray animals = data.getJSONArray("animals");
            for (int j = 0; j < animals.length(); j++) {
                JSONObject animal = animals.getJSONObject(j);
                int n = animal.getInt("amount");
                JSONObject o = animal.getJSONObject("spec");
                for (int i = 0; i < n; i++) {
                    sim.addAnimal(o);
                }
            }
        }
    }

    //From SimpleObjectViewer class
    private List<SimpleObjectViewer.ObjInfo> toAnimalsInfo(
        List<? extends AnimalInfo> animals
    ) {
        List<SimpleObjectViewer.ObjInfo> ol = new ArrayList<>(animals.size());
        for (AnimalInfo a : animals)
            ol.add(
                new SimpleObjectViewer.ObjInfo(
                    a.getGeneticCode(),
                    (int) a.getPosition().getX(),
                    (int) a.getPosition().getY(),
                    8
                )
            );
        return ol;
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
        PrintStream p = new PrintStream(out);
        p.println(js.toString());
    }

    public void reset(int cols, int rows, int width, int height) {
        sim.reset(cols, rows, width, height);
    }

    private void loadRegion(JSONArray regions) {
        for (int k = 0; k < regions.length(); k++) {
            JSONObject region = regions.getJSONObject(k);
            JSONArray row = region.getJSONArray("row");
            JSONArray col = region.getJSONArray("col");
            int rf = row.getInt(0);
            int rt = row.getInt(1);
            int cf = col.getInt(0);
            int ct = col.getInt(1);
            JSONObject o = region.getJSONObject("spec");
            for (int i = rf; i <= rt; i++) {
                for (int j = cf; j <= ct; j++) {
                    sim.setRegion(i, j, o);
                }
            }
        }
    }

    public void setRegions(JSONObject rs) {
        if (rs.has("regions")) {
            loadRegion(rs.getJSONArray("regions"));
        }
    }

    public void advance(double dt) {
        sim.advance(dt);
    }

    public void addObserver(EcoSysObserver o) {
        sim.addObserver(o);
    }

    public void removeObserver(EcoSysObserver o) {
        sim.removeObserver(o);
    }
}
