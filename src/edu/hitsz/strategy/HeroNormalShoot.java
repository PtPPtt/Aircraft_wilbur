package edu.hitsz.strategy;

import java.util.LinkedList;
import java.util.List;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.HeroBullet;

public class HeroNormalShoot implements AircraftShoot{
    private int shootNum = 2;
    private int power = 30;
    private int direction = -1;

    public List<BaseBullet> shoot(AbstractAircraft craft) {
        List<BaseBullet> res = new LinkedList<>();
        int x = craft.getLocationX();
        int y = craft.getLocationY() + direction*2;
        int speedX = 0;
        int speedY = craft.getSpeedY() + direction*5;
        BaseBullet bullet;
        for(int i=0; i<shootNum; i++) {
            bullet = new HeroBullet(x + (i*2 - shootNum + 1)*10, y, speedX, speedY, power);
            res.add(bullet);
        }
        return res;
        
    }
}
