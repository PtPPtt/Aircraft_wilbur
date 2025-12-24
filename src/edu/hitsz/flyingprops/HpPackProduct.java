package edu.hitsz.flyingprops;

import edu.hitsz.aircraft.HeroAircraft;

public class HpPackProduct extends FlyingProps{
    private int hpRecover;
    private PropType type = PropType.HEAL;

    public HpPackProduct(int locationX, int locationY, int speedY, int speedX){
        super(locationX, locationY, speedY, speedX);
        hpRecover = 30;
    }
    // return the value of the Hp props
    public void getActivated(HeroAircraft hero){
        hero.increaseHp(hpRecover);
    }

    public PropType getType() {
        return type;
    }
    
}
