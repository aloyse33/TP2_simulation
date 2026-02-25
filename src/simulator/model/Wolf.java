package simulator.model;

import simulator.misc.Utils;
import simulator.misc.Vector2D;

import java.util.List;

public class Wolf extends Animal {

    protected Animal huntTarget;
    protected SelectionStrategy huntingStrategy;

    public Wolf(
        SelectionStrategy mateStrategy,
        SelectionStrategy huntingStrategy,
        Vector2D pos
    ) {
        super("Wolf", Diet.CARNIVORE, 50.0, 60.0, mateStrategy, pos);
        this.huntingStrategy = huntingStrategy;
        huntTarget = null;
    }

    protected Wolf(Wolf p1, Animal p2) {
        super(p1, p2);
        huntingStrategy = p1.huntingStrategy;
        huntTarget = null;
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
            move(3.0 * speed * dt * Math.exp((energy - 100.0) * 0.007));
            //Set the age
            Addage(dt);

            //Set the energy
            Addenergy(-18.0 * 1.2, dt);

            //Set the desire
            Adddesire(30.0, dt);

            if (pos.distanceTo(huntTarget.getPosition()) < 8.0) {
                huntTarget.setState(State.DEAD);
                huntTarget = null;
                Addenergy(50.0, dt);
            }
        }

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
        if (state != State.DEAD) {
            switch (state) {
                case NORMAL:
                    doNormalAction(dt, 18, 30);

                    if (energy < 50.0) {
                        setState(State.HUNGER);
                    } else if (desire > 65.0) {
                        setState(State.MATE);
                    } else {
                        setState(State.NORMAL);
                    }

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
        }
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
}
