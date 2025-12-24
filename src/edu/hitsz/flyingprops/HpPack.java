package edu.hitsz.flyingprops;

public class HpPack extends PropCreator{
    public HpPack () {
    }

    public HpPackProduct createNewProp(int locationX, int locationY, int speedY, int speedX) {
    return new HpPackProduct(locationX, locationY, speedY, speedX);
    }

}
