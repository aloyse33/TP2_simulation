package simulator.model;

import org.json.JSONArray;
import org.json.JSONObject;

public class Animal implements Entity,AnimalInfo{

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

        if(pos == null){
            this.pos = init();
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
        this.regionMngr = null;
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
        this.pos = p1.getPosition().plus(Vector2D.get_ramdom_vector(-1,1).scale(60.0*(Utils.RAND.nextGaussian()+1)));
        this.sightRange = Utils.getRandomizedParameter((p1.getSightRange() + p2.getSightRange())/2,0.2);
        this.speed = Utils.getRandomizedParameter((p1.getSpeed() + p2.getSpeed())/2,0.2);

    }

    @Override
    public void update(double dt);

    @Override
    public State getState(Animal p){
        return p.State;
    }

    @Override
    public Vector2D getPosition(Animal p){
        return p.pos;
    }

    @Override
    public String getGeneticCode(Animal p){
        return p.geneticCode;
    }

    @Override
    public Diet getDiet(Animal p){
        return p.diet;
    }

    @Override
    public double getSpeed(Animal p){
        return p.speed;
    }

    @Override
    public double getSightRange(Animal p){
        return p.sightRange;
    }

    @Override
    public double getEnergy(Animal p){
        return p.energy;
    }

    @Override
    public double getAge(Animal p){
        return p.age;
    }

    @Override
    public Vector2D getDestination(Animal p){
        return p.dest;
    }

    @Override
    public boolean isPregnant(Animal p){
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
                setNormalStateAction());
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
