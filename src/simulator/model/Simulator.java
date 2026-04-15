package simulator.model;

import java.sql.RowId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import org.json.JSONObject;
import simulator.factories.Factory;
import simulator.model.Animal;
import simulator.model.AnimalInfo;
import simulator.model.EcoSysObserver;
import simulator.model.RegionInfo;

public class Simulator implements JSONable, Observable<EcoSysObserver> {

    private Factory<Animal> animalsFactory;
    private Factory<Region> regionsFactory;
    private RegionManager regionManager;
    private List<Animal> animalsList;
    private double time;

    private List<EcoSysObserver> observers;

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
        this.observers = new ArrayList<>();
        notifyRegister();
    }

    public void reset(int cols, int rows, int width, int height) {
        this.animalsList = new ArrayList<>();
        this.regionManager = new RegionManager(cols, rows, width, height);
        time = 0.0;
        notifyReset();
    }

    //region setter without json
    private void setRegion(int row, int col, Region r) {
        regionManager.setRegion(row, col, r);
        notifyRegionSet(col, row, r);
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
        notifyAnimalAdded(a);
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
            if (a.getState() == Animal.State.DEAD) {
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
        notifyAdvance(dt);
    }

    public JSONObject asJSON() {
        JSONObject js = new JSONObject();
        js.put("time", this.time);
        js.put("state", regionManager.asJSON());
        return js;
    }

    @Override
    public void addObserver(EcoSysObserver obs) {
        if (obs != null && !observers.contains(obs)) {
            observers.add(obs);
            obs.onRegister(time, regionManager, getAnimalsInfo());
        }
    }

    @Override
    public void removeObserver(EcoSysObserver obs) {
        observers.remove(obs);
    }

    private List<AnimalInfo> getAnimalsInfo() {
        return new ArrayList<>(animalsList);
    }

    private void notifyRegister() {
        for (EcoSysObserver obs : observers) {
            obs.onRegister(time, regionManager, getAnimalsInfo());
        }
    }

    private void notifyReset() {
        for (EcoSysObserver obs : observers) {
            obs.onReset(time, regionManager, getAnimalsInfo());
        }
    }

    private void notifyAnimalAdded(Animal a) {
        for (EcoSysObserver obs : observers) {
            obs.onAnimalAdded(time, regionManager, getAnimalsInfo(), a);
        }
    }

    private void notifyRegionSet(int col, int row, Region r) {
        RegionInfo ri = r;
        for (EcoSysObserver obs : observers) {
            obs.onRegionSet(row, col, regionManager, ri);
        }
    }

    private void notifyAdvance(double dt) {
        for (EcoSysObserver obs : observers) {
            obs.onAdvance(time, regionManager, getAnimalsInfo(), dt);
        }
    }
}
