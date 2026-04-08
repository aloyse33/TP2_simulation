package simulator.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

public abstract class Region implements Entity, FoodSupplier, RegionInfo {

    protected List<Animal> animalslist;

    //Constructor
    public Region() {
        this.animalslist = new ArrayList<Animal>();
    }

    final void addAnimal(Animal a) {
        animalslist.add(a);
    }

    final void removeAnimal(Animal a) {
        animalslist.remove(a);
    }

    final List<Animal> getAnimals() {
        return Collections.unmodifiableList(animalslist);
    }

    public List<AnimalInfo> getAnimalsInfo() {
        return new ArrayList<>(animalslist); // You can use Collections.unmodifiableList(animals);
    } //because List<Animal> != List<AnimalInfo> even if Animal implement AnimalInfo

    protected double nb_herbivores() {
        double count = 0;
        for (Animal animal : animalslist) {
            if (animal.getDiet().equals(Diet.HERBIVORE)) {
                count += 1;
            }
        }
        return count;
    }

    @Override
    public JSONObject asJSON() {
        JSONObject js = new JSONObject();

        //we put the animals list into the json file
        JSONArray a_arry = new JSONArray();
        for (Animal animal : animalslist) {
            a_arry.put(animal.asJSON());
        }
        js.put("animals", a_arry);

        return js;
    }
}
