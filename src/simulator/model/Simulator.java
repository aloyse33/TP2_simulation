package simulator.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import org.json.JSONObject;
import simulator.factories.Factory;

public class Simulator implements JSONable {

    private Factory<Animal> animalsFactory;
    private Factory<Region> regionsFactory;
    private RegionManager regionManager;
    private List<Animal> animalsList;
    private double time;

    //Constructor
    public Simulator(
        int cols,
        int rows,
        int width,
        int height,
        Factory<Animal> animalsFactory,
        Factory<Region> regionsFactory
    ) {
        this.animalsFactory = animalsFactory;
        this.regionsFactory = regionsFactory;
        this.regionManager = new RegionManager(cols, rows, width, height);
        this.animalsList = new ArrayList();
        time = 0.0;
    }

    //region setter without json
    private void setRegion(int row, int col, Region r) {
        regionManager.setRegion(row, col, r);
    }

    //region setter with json
    public void setRegion(int row, int col, JSONObject rJson) {
        if (rJson == null) {
            throw new IllegalArgumentException("rJson cannot be null");
        }
        Region R = regionsFactory.createInstance(rJson);
        setRegion(row, col, R);
    }

    //add a animal to thr simulation without json
    private void addAnimal(Animal a) {
        if (a == null) {
            throw new IllegalArgumentException("animal not define");
        }
        animalsList.add(a);
        regionManager.registerAnimal(a);
    }

    //add a animal to thr simulation with json
    public void addAnimal(JSONObject aJson) {
        if (aJson == null) {
            throw new IllegalArgumentException("aJson cannot be null");
        }
        Animal a = animalsFactory.createInstance(aJson);
        addAnimal(a);
    }

    public MapInfo getMapInfo() {
        return regionManager;
    }

    public List<? extends AnimalInfo> getAnimals() {
        return Collections.unmodifiableList(this.animalsList);
    }

    public double getTime() {
        return this.time;
    }

    public void advance(double dt) {
        this.time += dt;
        Iterator<Animal> itAnimals = animalsList.iterator();

        while (itAnimals.hasNext()) {
            Animal a = itAnimals.next();
            if (a.getState() == State.DEAD) {
                itAnimals.remove();
                regionManager.unregisterAnimal(a);
            }
        }

        for (Animal a : animalsList) {
            a.update(dt);
            regionManager.updateAnimalRegion(a);
        }

        regionManager.updateAllRegions(dt);

        // Can't modifiy an array during iteration in java
        List<Animal> baby = new ArrayList<>();
        for (Animal a : animalsList) {
            if (a.isPregnant()) {
                Animal b = a.deliverBaby();
                baby.add(b);
            }
        }
        for (Animal b : baby) {
            addAnimal(b);
        }
    }

    public JSONObject asJSON() {
        JSONObject js = new JSONObject();
        js.put("time", this.time);
        js.put("state", regionManager.asJSON());
        return js;
    }
}
