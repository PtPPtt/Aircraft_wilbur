package edu.hitsz.flyingprops;

import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.basic.AbstractFlyingObject;

public abstract class FlyingProps extends AbstractFlyingObject{

    public FlyingProps(int locationX, int locationY, int speedY, int speedX) {
        super(locationX, locationY, speedX, speedY);
    }
    public abstract void getActivated(HeroAircraft hero);
    public abstract PropType getType();
}
