package simulator.model;

public class DefaultRegion extends Region {

    static final double FOOD_EAT_RATE_HERBS = 60.0;
    static final double FOOD_SHORTAGE_TH_HERBS = 5.0;
    static final double FOOD_SHORTAGE_EXP_HERBS = 2.0;

    @Override
    public double getFood(AnimalInfo a, double dt) {
        if (a.getDiet().equals(Diet.CARNIVORE)) {
            return 0.0;
        } else {
            double n = this.nb_herbivores();
            return (
                FOOD_EAT_RATE_HERBS *
                Math.exp(
                    -Math.max(0, n - FOOD_SHORTAGE_TH_HERBS) *
                        FOOD_SHORTAGE_EXP_HERBS
                ) *
                dt
            );
        }
    }

    @Override
    public void update(double dt) {}

    @Override
    public String toString() {
        return "DefaultRegion";
    }
}
