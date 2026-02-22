package simulator.model;

import java.util.List;

public class SelectYoungest implements SelectStrategy {

    @Override
    public Animal select(List<Animal> as, Animal a) {
        if (as.isEmpty()) {
            return null;
        }
        Animal youngest = as.get(0);
        for (Animal animal : as) {
            if (animal.getAge() < youngest.getAge()) {
                youngest = animal;
            }
        }
        return youngest;
    }
}
