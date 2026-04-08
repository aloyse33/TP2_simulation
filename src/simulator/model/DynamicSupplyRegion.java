package simulator.model;

import simulator.misc.Utils;

public class DynamicSupplyRegion extends Region {

    static final double FOOD_EAT_RATE_HERBS = 60.0;
    static final double FOOD_SHORTAGE_TH_HERBS = 5.0;
    static final double FOOD_SHORTAGE_EXP_HERBS = 2.0;
    static final double INIT_FOOD = 100.0;
    static final double FACTOR = 2.0;

    private double food;
    private double growthFactor;

    //Constructor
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
    public double getFood(AnimalInfo a, double dt) {
        if (a.getDiet().equals(Diet.CARNIVORE)) {
            return 0.0;
        } else {
            double n = this.nb_herbivores();
            double herbivors_food = Math.min(
                food,
                FOOD_EAT_RATE_HERBS *
                    Math.exp(
                        -Math.max(0, n - FOOD_SHORTAGE_TH_HERBS) *
                            FOOD_SHORTAGE_EXP_HERBS
                    ) *
                    dt
            );
            food -= herbivors_food;
            return herbivors_food;
        }
    }

    @Override
    public void update(double dt) {
        if (Utils.RAND.nextDouble() < 0.5) {
            food += growthFactor * dt;
        }
    }

    @Override
    public String toString() {
        return "DynamicSupplyRegion (food = " + food + ")";
    }
}
