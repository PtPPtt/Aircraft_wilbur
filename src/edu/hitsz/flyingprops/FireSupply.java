package edu.hitsz.flyingprops;

public class FireSupply extends PropCreator{
    public FireSupply () {}

    public FireSupplyProduct createNewProp(int locationX, int locationY, int speedY, int speedX) {
    return new FireSupplyProduct(locationX, locationY, speedY, speedX);
    }

}