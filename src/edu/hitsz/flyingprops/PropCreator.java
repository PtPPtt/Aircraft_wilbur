package edu.hitsz.flyingprops;


public abstract class PropCreator {
    protected FlyingProps p;
    
    public abstract FlyingProps createNewProp(int locationX, int locationY, int speedY, int speedX);

    public PropCreator() {}
}
