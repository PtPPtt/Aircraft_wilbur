package edu.hitsz.flyingprops;

public class BombSupply extends PropCreator{

    public BombSupply () {}

    public BombSupplyProduct createNewProp(int locationX, int locationY, int speedY, int speedX) {
    return new BombSupplyProduct(locationX, locationY, speedY, speedX);
    }

}
