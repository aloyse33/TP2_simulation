package simulator.model;

import org.json.JSONArray;
import org.json.JSONObject;
import simulator.misc.Utils;
import simulator.misc.Vector2D;

public abstract class Animal implements Entity, AnimalInfo {

    public enum State {
        NORMAL, MATE, HUNGER, DANGER, DEAD
    }

    // Constants
    static final double INIT_ENERGY = 100.0;
    static final double MUTATION_TOLERANCE = 0.2;
    static final double NEARBY_FACTOR = 60.0;
    static final double COLLISION_RANGE = 8;
    static final double HUNGER_DECAY_EXP_FACTOR = 0.007;
    static final double MAX_ENERGY = 100.0;
    static final double MAX_DESIRE = 100.0;

    protected String geneticCode;
    protected Diet diet;
    protected State state;
    protected Vector2D pos;
    protected Vector2D dest;
    protected double energy;
    protected double speed;
    protected double age;
    protected double desire;
    protected double sightRange;
    protected Animal mateTarget;
    protected Animal baby;
    protected AnimalMapView regionMngr;
    protected SelectionStrategy mateStrategy;

    //Constructor
    protected Animal(
        String geneticCode,
        Diet diet,
        double sightRange,
        double intspeed,
        SelectionStrategy mateStrategy,
        Vector2D pos
    ) {
        if (geneticCode.isEmpty()) {
            throw new IllegalArgumentException("Genetic code cannot be empty");
        }
        this.geneticCode = geneticCode;

        this.diet = diet;
        this.regionMngr = null;

        this.pos = pos;

        if (intspeed < 0 || sightRange < 0) {
            throw new IllegalArgumentException(
                "Speed or sightRange cannot be negative"
            );
        }
        this.speed = Utils.getRandomizedParameter(intspeed, 0.1);
        this.sightRange = sightRange;

        if (mateStrategy == null) {
            throw new IllegalArgumentException("Mate strategy cannot be null");
        }
        this.mateStrategy = mateStrategy;

        this.state = State.NORMAL;
        this.energy = 100.0;
        this.desire = 0.0;
        this.dest = null;
        this.mateTarget = null;
        this.baby = null;
    }

    //Constructor for baby
    protected Animal(Animal p1, Animal p2) {
        this.dest = null;
        this.mateTarget = null;
        this.baby = null;
        this.regionMngr = null;
        this.state = State.NORMAL;
        this.desire = 0.0;
        this.geneticCode = p1.geneticCode;
        this.diet = p1.diet;
        this.mateStrategy = p2.mateStrategy;
        this.energy = (p1.energy + p2.energy) / 2;
        this.pos = p1
            .getPosition()
            .plus(
                Vector2D.get_random_vector(-1, 1).scale(
                    60.0 * (Utils.RAND.nextGaussian() + 1)
                )
            );
        this.sightRange = Utils.getRandomizedParameter(
            (p1.getSightRange() + p2.getSightRange()) / 2,
            0.2
        );
        this.speed = Utils.getRandomizedParameter(
            (p1.getSpeed() + p2.getSpeed()) / 2,
            0.2
        );
    }

    @Override
    public State getState() {
        return this.state;
    }

    @Override
    public Vector2D getPosition() {
        return this.pos;
    }

    @Override
    public String getGeneticCode() {
        return this.geneticCode;
    }

    @Override
    public Diet getDiet() {
        return this.diet;
    }

    @Override
    public double getSpeed() {
        return this.speed;
    }

    @Override
    public double getSightRange() {
        return this.sightRange;
    }

    @Override
    public double getEnergy() {
        return this.energy;
    }

    @Override
    public double getAge() {
        return this.age;
    }

    @Override
    public Vector2D getDestination() {
        return this.dest;
    }

    @Override
    public boolean isPregnant() {
        return (baby != null);
    }

    public void init(AnimalMapView regMngr) {
        regionMngr = regMngr;

        if (pos == null) {
            pos = new Vector2D(
                Utils.RAND.nextDouble() * (regionMngr.getWidth() - 1),
                Utils.RAND.nextDouble() * (regionMngr.getHeight() - 1)
            );
        } else {
            while (pos.getX() >= regionMngr.getWidth()) pos = pos.minus(
                new Vector2D(regionMngr.getWidth(), 0)
            );
            while (pos.getX() < 0) pos = pos.plus(
                new Vector2D(regionMngr.getWidth(), 0)
            );
            while (pos.getY() >= regionMngr.getHeight()) pos = pos.minus(
                new Vector2D(0, regionMngr.getHeight())
            );
            while (pos.getY() < 0) pos = pos.plus(
                new Vector2D(0, regionMngr.getHeight())
            );
        }

        dest = new Vector2D(
            Utils.RAND.nextDouble() * (regionMngr.getWidth() - 1),
            Utils.RAND.nextDouble() * (regionMngr.getHeight() - 1)
        );
    }

    public Animal deliverBaby() {
        Animal newborn = baby;
        baby = null;
        return newborn;
    }

    protected void move(double speed) {
        pos = pos.plus(dest.minus(pos).direction().scale(speed));
    }

    protected abstract void setNormalStateAction();

    protected abstract void setMateStateAction();

    protected abstract void setHungerStateAction();

    protected abstract void setDangerStateAction();

    protected abstract void setDeathStateAction();

    protected void setState(State state) {
        this.state = state;
        switch (state) {
            case NORMAL:
                setNormalStateAction();
                break;
            case MATE:
                setMateStateAction();
                break;
            case HUNGER:
                setHungerStateAction();
                break;
            case DANGER:
                setDangerStateAction();
                break;
            case DEAD:
                setDeathStateAction();
                break;
        }
    }

    protected void doNormalAction(double dt, double energy, double desire) {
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
        Addenergy(energy, dt);

        //Set the desire
        Adddesire(desire, dt);
    }

    protected void Setdesire(double n) {
        desire = n;
    }

    protected void Addage(double age) {
        this.age += age;
    }

    protected void Addenergy(double n, double dt) {
        energy += n * dt;
        if (energy < 0) {
            energy = 0;
        }
        if (energy > 100) {
            energy = 100;
        }
    }

    protected void Adddesire(double n, double dt) {
        desire += n * dt;
        if (desire < 0) {
            desire = 0;
        }
        if (desire > 100) {
            desire = 100;
        }
    }

    protected void askForFood(double dt) {
        if (state != State.DEAD) {
            energy += regionMngr.getFood(this, dt);
            energy = Math.max(0.0, Math.min(MAX_ENERGY, energy));
        }
    }

    @Override
    public JSONObject asJSON() {
        JSONObject js = new JSONObject();

        //we put the position into the json file
        JSONArray pos_arry = new JSONArray();
        pos_arry.put(pos.getX());
        pos_arry.put(pos.getY());
        js.put("pos", pos_arry);

        // we put the geneticCode into the json file
        js.put("gcode", geneticCode);

        //we put the diet into the json file
        js.put("diet", diet);

        //we put the state of the animal intoo the json file
        js.put("state", state);

        return js;
    }


}
