package simulator.model;

import org.json.JSONArray;
import org.json.JSONObject;
import simulator.misc.Vector2D;
import simulator.misc.Utils;

import java.util.List;

public abstract class Animal implements Entity,AnimalInfo{

    // Constants
    final static double INIT_ENERGY = 100.0;
    final static double MUTATION_TOLERANCE = 0.2;
    final static double NEARBY_FACTOR = 60.0;
    final static double COLLISION_RANGE = 8;
    final static double HUNGER_DECAY_EXP_FACTOR = 0.007;
    final static double MAX_ENERGY = 100.0;
    final static double MAX_DESIRE = 100.0;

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

    protected Animal(String geneticCode, Diet diet, double sightRange, double intspeed, SelectionStrategy mateStrategy, Vector2D pos) {
        if (geneticCode.isEmpty()){
            throw new IllegalArgumentException("Genetic code cannot be empty");
        }
        this.geneticCode = geneticCode;

        this.diet = diet;
        this.regionMngr = null;


        if(pos == null){
            this.pos = init(regionMngr);
        }else{
            this.pos = pos;
        }

        if (intspeed < 0 || sightRange < 0){
            throw new IllegalArgumentException("Speed or sightRange cannot be negative");
        }
        this.speed = Utils.getRandomizedParameter(intspeed,0.1);
        this.sightRange = sightRange;

        if (mateStrategy == null){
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
        this.pos = p1.getPosition().plus(Vector2D.get_random_vector(-1,1).scale(60.0*(Utils.RAND.nextGaussian()+1)));
        this.sightRange = Utils.getRandomizedParameter((p1.getSightRange() + p2.getSightRange())/2,0.2);
        this.speed = Utils.getRandomizedParameter((p1.getSpeed() + p2.getSpeed())/2,0.2);

    }

    @Override
    public State getState(){
        return this.state;
    }

    @Override
    public Vector2D getPosition(){
        return this.pos;
    }

    @Override
    public String getGeneticCode(){
        return this.geneticCode;
    }

    @Override
    public Diet getDiet(){
        return this.diet;
    }

    @Override
    public double getSpeed(){
        return this.speed;
    }

    @Override
    public double getSightRange(){
        return this.sightRange;
    }

    @Override
    public double getEnergy(){
        return this.energy;
    }

    @Override
    public double getAge(){
        return this.age;
    }

    @Override
    public Vector2D getDestination(){
        return this.dest;
    }

    @Override
    public boolean isPregnant(){
        return (baby != null);
    }

    public void init(AnimalMapView regMngr){
        regionMngr = regMngr;

        if (pos == null){
            pos = new Vector2D(Utils.RAND.nextDouble() * (regionMngr.getWidth() - 1), Utils.RAND.nextDouble() * (regionMngr.getHeight() - 1));
        }else{
            while(pos.getX() >= regionMngr.getWidth()) pos = pos.minus(Vector2D(regionMngr.getWidth(),0));
            while(pos.getX() < 0) pos = pos.plus(Vector2D(regionMngr.getWidth(),0));
            while(pos.getY() >=regionMngr.getHeight()) pos = pos.minus(Vector2D(0,regionMngr.getHeight()));
            while(pos.getY() < 0) pos = pos.plus(Vector2D(0,regionMngr.getHeight()));
        }

        dest =  new Vector2D(Utils.RAND.nextDouble() * (regionMngr.getWidth() - 1), Utils.RAND.nextDouble() * (regionMngr.getHeight() - 1));
    }

    public Animal deliverBaby(){
        Animal newborn = baby;
        baby = null;
        return newborn;
    }

    protected void move (double speed){
        pos = pos.plus(dest.minus(pos).direction().scale(speed));
    }

    abstract protected void setNormalStateAction();
    abstract protected void setMateStateAction();
    abstract protected void setHungerStateAction();
    abstract protected void setDangerStateAction();
    abstract protected void setDeadStateAction();

    protected void setState(State state){
        this.state = state;
        switch(state){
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
                setDeadStateAction();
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

    private void doMateAction(double dt, double energy, double desire, double subSpeed) {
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

    @Override
    public JSONObject asJSON(){
        JSONObject js = new JSONObject();

        //we put the position into the json file
        JSONArray pos_arry = new JSONArray();
        pos_arry.put(pos.getX());
        pos_arry.put(pos.getY());
        js.put("pos",pos_arry);

        // we put the geneticCode into the json file
        js.put("gcode",geneticCode);

        //we put the diet into the json file
        js.put("diet",diet);

        //we put the state of the animal intoo the json file
        js.put("state",state);

        return js;
    }
}
