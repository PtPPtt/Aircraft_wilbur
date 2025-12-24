package edu.hitsz.flyingprops;

import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.observer.Observer;

import java.util.ArrayList;
import java.util.List;

public class BombSupplyProduct extends FlyingProps{
    private PropType type = PropType.BOMB;
    private List<Observer> observers = new ArrayList<>();

    public BombSupplyProduct(int locationX, int locationY, int speedY, int speedX){
        super(locationX, locationY, speedY, speedX);
    }
    // return the value of the Hp props
    public void getActivated(HeroAircraft hero){
        notifyObservers();
    }

    public PropType getType() {
        return type;
    }

    public void registerObserver(Observer o) {
        observers.add(o);
    }

    public void removeObserver(Observer o) {
        observers.remove(o);
    }

    public void notifyObservers() {
        for(Observer o : observers) {
            o.update();
        }
    }
    
}
