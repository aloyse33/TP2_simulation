package simulator.model;

public class DefaultRegion extends Region {

    @Override
    double getFood(AnimalInfo a, double dt) {
        if (a.getDiet().equals(Diet.CARNIVORE)) {
            return 0.0;
        } else {
            double n = this.nb_herbivores();
            return 60.0 * Math.exp(-Math.max(0, n - 5.0) * 2.0) * dt;
        }
    }
}
