package simulator.model;

import simulator.misc.Utils;

public class DynamicSupplyRegion extends Region {

    private double food;
    private double growthFactor;

    public DynamicSupplyRegion(double food, double growthFactor) {
        if (food < 0) {
            throw new IllegalArgumentException("Food cannot be negative");
        }
        if (growthFactor < 0) {
            throw new IllegalArgumentException(
                "Growth factor cannot be negative"
            );
        }
        this.food = food;
        this.growthFactor = growthFactor;
    }

    @Override
    double getFood(AnimalInfo a, double dt) {
        if (a.getDiet().equals(Diet.CARNIVORE)) {
            return 0.0;
        } else {
            double n = this.nb_herbivores();
            double herbivors_food = Math.min(
                food,
                60.0 * Math.exp(-Math.max(0, n - 5.0) * 2.0) * dt
            );
            food -= herbivors_food;
            return herbivors_food;
        }
    }

    @Override
    void update(double dt) {
        if (Utils.RAND.nextDouble() < 0.5) {
            food += growthFactor * dt;
        }
    }
}
