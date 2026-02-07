public class Wolf extends Animal {

    protected Animal huntTarget;
    protected SelectionStrategy huntingStrategy;

    public Wolf(SelectionStrategy mateStrategy, SelectionStrategy huntingStrategy,Vector2 pos) {
        Animal("Wolf",CARNIVORE,50.0,60.0,mateStrategy,pos);
        this.huntingStrategy = huntingStrategy;
        huntTarget = null;
    }

    public Wolf(Wolf p1, Wolf p2){
        Animal(p1,p2);
        huntingStrategy = p1.huntingStrategy;
        huntTarget = null;
    }
