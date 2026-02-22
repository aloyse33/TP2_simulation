package simulator.model;

public class SelectClosest implements SelectionStrategy {

    @Override
    Animal select(Animal a, List<Animal> as) {
        if (as.isEmpty()) {
            return null;
        }
        Animal closest = as.get(0);
        for (Animal animal : as) {
            if (
                a.getPosition().distanceTo(closest.getPosition()) >
                a.getPosition().distanceTo(animal.getPosition())
            ) {
                closest = animal;
            }
        }
        return closest;
    }
}
