package edu.hitsz.flyingprops;

public class SuperFireSupply extends PropCreator{

    public SuperFireSupplyProduct createNewProp(int locationX, int locationY, int speedY, int speedX) {
    return new SuperFireSupplyProduct(locationX, locationY, speedY, speedX);
    }
}
