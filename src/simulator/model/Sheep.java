package simulator.model;

import simulator.misc.Vector2D;

public class Sheep extends Animal {
    // Constants
    final static String SHEEP_GENETIC_CODE = "Sheep";
    final static double INIT_SIGHT_SHEEP = 40;
    final static double INIT_SPEED_SHEEP = 35;
    final static double BOOST_FACTOR_SHEEP = 2.0;
    final static double MAX_AGE_SHEEP = 8;
    final static double FOOD_DROP_BOOST_FACTOR_SHEEP = 1.2;
    final static double FOOD_DROP_RATE_SHEEP = 20.0;
    final static double DESIRE_THRESHOLD_SHEEP = 65.0;
    final static double DESIRE_INCREASE_RATE_SHEEP = 40.0;
    final static double PREGNANT_PROBABILITY_SHEEP = 0.9;

    private Animal dangerSource;
    private SelectionStrategy dangerStrategy;

    public Sheep(SelectionStrategy mateStrategy, SelectionStrategy dangerStrategy,  Vector2D pos){
        super(SHEEP_GENETIC_CODE, Diet.HERBIVORE, INIT_SIGHT_SHEEP, INIT_SPEED_SHEEP, mateStrategy, pos);
        this.dangerStrategy = dangerStrategy;
        this.dangerSource = null;
    }

    protected Sheep(Sheep p1, Animal p2){
        super(p1, p2);
        this.dangerStrategy = p1.dangerStrategy;
        this.dangerSource = null;
    }

    @Override
    public void update(double dt) {
        if (state == State.DEAD) {
            return;
        }

        switch (state) {
            case NORMAL:
                doNormalAction(dt, 20, 40);
                break;
            case DANGER:
                break;
            case MATE:
                break;
            case HUNGER:
                break;
            case DEAD:
                break;
        }

        adjustPosition();



        if(energy <= 0.0 || age > MAX_AGE_SHEEP) {
            setState(State.DEAD);
        }

        if(state != State.DEAD){
            energy += regionMngr.getFood(this, dt);
            if(energy > MAX_ENERGY){
                energy = MAX_ENERGY;
            }
            else if(energy < 0.0) {
                energy = 0.0;
            }
        }
    }

    private void adjustPosition() {
        double x = pos.getX();
        double y = pos.getY();

        while (x >= width) x = (x - width);
        while (x < 0) x = (x + width);
        while (y >= height) y = (y - height);
        while (y < 0) y = (y + height);


        pos = new Vector2D(x,y);
    }


}
