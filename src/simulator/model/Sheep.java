package simulator.model;

import java.util.List;
import simulator.misc.Utils;
import simulator.misc.Vector2D;

public class Sheep extends Animal {

    // Constants
    static final String SHEEP_GENETIC_CODE = "Sheep";
    static final double INIT_SIGHT_SHEEP = 40;
    static final double INIT_SPEED_SHEEP = 35;
    static final double BOOST_FACTOR_SHEEP = 2.0;
    static final double MAX_AGE_SHEEP = 8;
    static final double FOOD_DROP_BOOST_FACTOR_SHEEP = 1.2;
    static final double FOOD_DROP_RATE_SHEEP = 20.0;
    static final double DESIRE_THRESHOLD_SHEEP = 65.0;
    static final double DESIRE_INCREASE_RATE_SHEEP = 40.0;
    static final double PREGNANT_PROBABILITY_SHEEP = 0.9;

    private Animal dangerSource;
    private SelectionStrategy dangerStrategy;

    //Consturctor
    public Sheep(
        SelectionStrategy mateStrategy,
        SelectionStrategy dangerStrategy,
        Vector2D pos
    ) {
        super(
            SHEEP_GENETIC_CODE,
            Diet.HERBIVORE,
            INIT_SIGHT_SHEEP,
            INIT_SPEED_SHEEP,
            mateStrategy,
            pos
        );
        this.dangerStrategy = dangerStrategy;
        this.dangerSource = null;
    }

    //Consturctor for baby
    protected Sheep(Sheep p1, Animal p2) {
        super(p1, p2);
        this.dangerStrategy = p1.dangerStrategy;
        this.dangerSource = null;
    }

    @Override
    public void update(double dt) {
        switch (state) {
            case DEAD:
                return;
            case NORMAL:
                doNormalAction(
                    dt,
                    -FOOD_DROP_RATE_SHEEP,
                    DESIRE_INCREASE_RATE_SHEEP
                );
                normalStateChange();
                break;
            case MATE:
                doMateAction(dt);
                break;
            case DANGER:
                doDangerAction(dt);
                break;
            case HUNGER:
                throw new IllegalArgumentException(
                    " A Sheep cannot be in hungry"
                );
        }

        doDeathAction(dt);

        askForFood(dt);
    }

    private void doDeathAction(double dt) {
        if (age > MAX_AGE_SHEEP) {
            setState(State.DEAD);
        }
    }

    private void doDangerAction(double dt) {
        if (dangerSource != null && dangerSource.getState() == State.DEAD) {
            dangerSource = null;
        }
        if (dangerSource == null) {
            doNormalAction(
                dt,
                -FOOD_DROP_RATE_SHEEP,
                DESIRE_INCREASE_RATE_SHEEP
            );
        } else {
            dest = pos.plus(pos.minus(dangerSource.getPosition()).direction());
            move(
                BOOST_FACTOR_SHEEP *
                    speed *
                    dt *
                    Math.exp((energy - MAX_ENERGY) * HUNGER_DECAY_EXP_FACTOR)
            );

            Addage(dt);
            Addenergy(-FOOD_DROP_RATE_SHEEP * FOOD_DROP_BOOST_FACTOR_SHEEP, dt);
            Adddesire(DESIRE_INCREASE_RATE_SHEEP, dt);
        }

        if (
            dangerSource == null ||
            pos.distanceTo(dangerSource.getPosition()) > sightRange
        ) {
            List<Animal> candidate = regionMngr.getAnimalsInRange(
                this,
                animal ->
                    animal.getDiet() == Diet.CARNIVORE &&
                    animal.getState() != State.DEAD
            );

            dangerSource = dangerStrategy.select(this, candidate);

            if (dangerSource == null) {
                if (desire < DESIRE_THRESHOLD_SHEEP) {
                    setState(State.NORMAL);
                } else {
                    setState(State.MATE);
                }
            }
        }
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
                    animal.getGeneticCode().equals(SHEEP_GENETIC_CODE) &&
                    animal.getState() != State.DEAD
            );
            mateTarget = mateStrategy.select(this, candidate);
        }
        if (mateTarget == null) {
            if (pos.distanceTo(dest) < COLLISION_RANGE) {
                dest = new Vector2D(
                    Utils.RAND.nextDouble() * (regionMngr.getWidth() - 1),
                    Utils.RAND.nextDouble() * (regionMngr.getHeight() - 1)
                );
            }

            //Set the position
            move(
                speed *
                    dt *
                    Math.exp((energy - MAX_ENERGY) * HUNGER_DECAY_EXP_FACTOR)
            );
            //Set the age
            Addage(dt);

            //Set the energy
            Addenergy(-FOOD_DROP_RATE_SHEEP, dt);

            //Set the desire
            Adddesire(DESIRE_INCREASE_RATE_SHEEP, dt);
        } else {
            dest = mateTarget.getPosition();
            //Set the position
            move(
                BOOST_FACTOR_SHEEP *
                    speed *
                    dt *
                    Math.exp((energy - MAX_ENERGY) * HUNGER_DECAY_EXP_FACTOR)
            );

            //Set the age
            Addage(dt);

            //Set the energy
            Addenergy(-FOOD_DROP_RATE_SHEEP * FOOD_DROP_BOOST_FACTOR_SHEEP, dt);

            //Set the desire
            Adddesire(DESIRE_INCREASE_RATE_SHEEP, dt);

            if (pos.distanceTo(mateTarget.getPosition()) < 8.0) {
                desire = 0.0;
                mateTarget.Setdesire(0.0);
                if (!mateTarget.isPregnant()) {
                    if (Utils.RAND.nextDouble() < PREGNANT_PROBABILITY_SHEEP) {
                        baby = new Sheep(this, mateTarget);
                        mateTarget = null;
                    }
                }
            }
        }
        if (dangerSource != null) {
            setState(State.DANGER);
        } else if (desire < 65.0) {
            setState(State.NORMAL);
        }
    }

    private void normalStateChange() {
        List<Animal> candidate = regionMngr.getAnimalsInRange(
            this,
            animal ->
                animal.getDiet() == Diet.CARNIVORE &&
                animal.getState() != State.DEAD
        );

        dangerSource = dangerStrategy.select(this, candidate);

        if (dangerSource != null) {
            setState(State.DANGER);
        } else if (desire > DESIRE_THRESHOLD_SHEEP) {
            setState(State.MATE);
        }
    }

    @Override
    protected void setNormalStateAction() {
        mateTarget = null;
        dangerSource = null;
    }

    @Override
    protected void setMateStateAction() {
        dangerSource = null;
    }

    @Override
    protected void setHungerStateAction() {}

    @Override
    protected void setDangerStateAction() {
        mateTarget = null;
    }

    @Override
    protected void setDeathStateAction() {
        mateTarget = null;
        dangerSource = null;
    }
}
