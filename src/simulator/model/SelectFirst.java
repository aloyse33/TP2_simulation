package simulator.model;

public class SelectFirst implements SelectionStrategy {

    @Override
    Animal select(Animal a, List<Animal> as) {
        if (as.isEmpty()) {
            return null;
        }
        return as.get(0);
    }
}
