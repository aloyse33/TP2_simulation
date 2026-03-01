package simulator.model;

import java.util.List;
import simulator.misc.Utils;
import simulator.misc.Vector2D;

public class Wolf extends Animal {

    //constant
    static final String WOLF_GENETIC_CODE = "Wolf";
    static final double INIT_SIGHT_WOLF = 50;
    static final double INIT_SPEED_WOLF = 60;
    static final double BOOST_FACTOR_WOLF = 3.0;
    static final double MAX_AGE_WOLF = 14.0;
    static final double FOOD_THRSHOLD_WOLF = 50.0;
    static final double FOOD_DROP_BOOST_FACTOR_WOLF = 1.2;
    static final double FOOD_DROP_RATE_WOLF = 18.0;
    static final double FOOD_DROP_DESIRE_WOLF = 10.0;
    static final double FOOD_EAT_VALUE_WOLF = 50.0;
    static final double DESIRE_THRESHOLD_WOLF = 65.0;
    static final double DESIRE_INCREASE_RATE_WOLF = 30.0;
    static final double PREGNANT_PROBABILITY_WOLF = 0.75;

    protected Animal huntTarget;
    protected SelectionStrategy huntingStrategy;

    //Constructor
    public Wolf(
        SelectionStrategy mateStrategy,
        SelectionStrategy huntingStrategy,
        Vector2D pos
    ) {
        super(
            WOLF_GENETIC_CODE,
            Diet.CARNIVORE,
            INIT_SIGHT_WOLF,
            INIT_SPEED_WOLF,
            mateStrategy,
            pos
        );
        this.huntingStrategy = huntingStrategy;
        huntTarget = null;
    }

    //Constructor for baby
    protected Wolf(Wolf p1, Animal p2) {
        super(p1, p2);
        huntingStrategy = p1.huntingStrategy;
        huntTarget = null;
    }

    private void doMateAction(double dt) {
        if (
            mateTarget != null &&
            (mateTarget.getState() == State.DEAD ||
                pos.distanceTo(mateTarget.getPosition()) > sightRange)
        ) {
            mateTarget = null;
        }
        if (mateTarget == null) {
            List<Animal> candidate = regionMngr.getAnimalsInRange(
                this,
                animal ->
                    animal.getGeneticCode().equals(WOLF_GENETIC_CODE) &&
                    animal.getState() != State.DEAD
            );
            mateTarget = mateStrategy.select(this, candidate);
        }
        if (mateTarget == null) {
            if (pos.distanceTo(dest) < 8.0) {
                dest = new Vector2D(
                    Utils.RAND.nextDouble() * (regionMngr.getWidth() - 1),
                    Utils.RAND.nextDouble() * (regionMngr.getHeight() - 1)
                );
            }

            //Set the position
            move(speed * dt * Math.exp((energy - 100.0) * 0.007));
            //Set the age
            Addage(dt);

            //Set the energy
            Addenergy(-18.0, dt);

            //Set the desire
            Adddesire(30.0, dt);
        } else {
            dest = mateTarget.getPosition();
            //Set the position
            move(3.0 * speed * dt * Math.exp((energy - 100.0) * 0.007));

            //Set the age
            Addage(dt);

            //Set the energy
            Addenergy(-18.0 * 1.2, dt);

            //Set the desire
            Adddesire(30.0, dt);

            if (pos.distanceTo(mateTarget.getPosition()) < 8.0) {
                desire = 0.0;
                mateTarget.Setdesire(0.0);
                if (!mateTarget.isPregnant()) {
                    if (Utils.RAND.nextDouble() < 0.75) {
                        baby = new Wolf(this, mateTarget);
                        Addenergy(-10.0, dt);
                        mateTarget = null;
                    }
                }
            }
        }
        if (energy < 50.0) {
            setState(State.HUNGER);
        } else if (desire < 65.0) {
            setState(State.NORMAL);
        }
    }

    private void doHungerAction(double dt) {
        //Set the huntTarget
        if (
            huntTarget == null ||
            huntTarget.getState() == State.DEAD ||
            pos.distanceTo(huntTarget.getPosition()) > sightRange
        ) {
            List<Animal> candidate = regionMngr.getAnimalsInRange(
                this,
                animal ->
                    animal.getGeneticCode().equals("Sheep") &&
                    animal.getState() != State.DEAD
            );
            huntTarget = huntingStrategy.select(this, candidate);
        }

        //Set the position
        if (huntTarget == null) {
            move(speed * dt * Math.exp((energy - 100.0) * 0.007));
        } else {
            //Set the new destination as the huntTarget's position
            dest = huntTarget.getPosition();
            //Set the position
            move(
                BOOST_FACTOR_WOLF *
                    speed *
                    dt *
                    Math.exp((energy - 100.0) * 0.007)
            );
            //Set the age
            Addage(dt);

            //Set the energy
            Addenergy(-FOOD_DROP_RATE_WOLF * FOOD_DROP_BOOST_FACTOR_WOLF, dt);

            //Set the desire
            Adddesire(DESIRE_INCREASE_RATE_WOLF, dt);

            if (pos.distanceTo(huntTarget.getPosition()) < 8.0) {
                huntTarget.setState(State.DEAD);
                huntTarget = null;
                Addenergy(FOOD_EAT_VALUE_WOLF, dt);
            }
        }

        if (energy < 50.0) {
            setState(State.HUNGER);
        } else if (desire < DESIRE_THRESHOLD_WOLF) {
            setState(State.NORMAL);
        } else {
            setState(State.MATE);
        }
    }

    //only the age kill the animal
    private void doDeathAction(double dt) {
        if (age > MAX_AGE_WOLF) {
            setState(State.DEAD);
        }
    }

    private void normalStateChange() {
        if (energy < 50.0) {
            setState(State.HUNGER);
        } else if (desire > 65.0) {
            setState(State.MATE);
        } else {
            setState(State.NORMAL);
        }
    }

    @Override
    public void update(double dt) {
        switch (state) {
            case DEAD:
                return;
            case NORMAL:
                doNormalAction(dt, -18, 30);
                normalStateChange();
                break;
            case MATE:
                doMateAction(dt);
                break;
            case HUNGER:
                doHungerAction(dt);
                break;
            case DANGER:
                throw new IllegalArgumentException(
                    " A Wolf cannot be in danger"
                );
        }

        doDeathAction(dt);

        askForFood(dt);
    }

    @Override
    public void setNormalStateAction() {
        huntTarget = null;
        mateTarget = null;
    }

    @Override
    public void setMateStateAction() {
        huntTarget = null;
    }

    @Override
    public void setHungerStateAction() {
        mateTarget = null;
    }

    @Override
    public void setDeathStateAction() {
        huntTarget = null;
        mateTarget = null;
    }

    @Override
    protected void setDangerStateAction() {}
}
