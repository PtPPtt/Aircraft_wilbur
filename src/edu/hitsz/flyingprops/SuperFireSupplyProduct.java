package edu.hitsz.flyingprops;

import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.strategy.HeroSuperFireShoot;

public class SuperFireSupplyProduct extends FlyingProps{
    private PropType type = PropType.SUPERFIRE;

    public SuperFireSupplyProduct(int locationX, int locationY, int speedY, int speedX){
        super(locationX, locationY, speedY, speedX);
    }
    public void getActivated(HeroAircraft hero){
        hero.setShootStrategy(new HeroSuperFireShoot());
    }

    public PropType getType() {
        return type;
    }
}
