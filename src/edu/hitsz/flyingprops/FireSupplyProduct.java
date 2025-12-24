package edu.hitsz.flyingprops;

import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.strategy.HeroFireShoot;

public class FireSupplyProduct extends FlyingProps{
    private PropType type = PropType.FIRE;

    public FireSupplyProduct(int locationX, int locationY, int speedY, int speedX){
        super(locationX, locationY, speedY, speedX);
    }
    // return the value of the Hp props
    public void getActivated(HeroAircraft hero){
        hero.setShootStrategy(new HeroFireShoot());
    }

    public PropType getType() {
        return type;
    }
    
}
