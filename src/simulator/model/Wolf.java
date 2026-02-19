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

    private void Addenergy(double n, double dt) {
        energy += n * dt;
        if (energy < 0) {
            energy = 0;
        }
        if (energy > 100) {
            energy = 100;
        }
    }

    private void Adddesire(double n, double dt) {
        desire += n * dt;
        if (desire < 0) {
            desire = 0;
        }
        if (desire > 100) {
            desire = 100;
        }
    }

    private void Addage(double age) {
        this.age += age;
    }

    private void Setdesire(double n) {
        desire = n;
    }

    private void doNormalAction(double dt) {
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

        if (energy < 50.0) {
            setState(State.HUNGER);
        } else if (desire > 65.0) {
            setState(State.MATE);
        } else {
            setState(State.NORMAL);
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
                    animal.getGeneticCode().equals("Wolf") &&
                    animal.getState() != State.DEAD
            );
            mateTarget = mateStrategy.select(candidate);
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
            huntTarget = huntingStrategy.select(candidate);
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
                    doNormalAction(dt);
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
