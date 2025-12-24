package edu.hitsz.strategy;

import java.util.LinkedList;
import java.util.List;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;

public class SuperEliteShoot implements AircraftShoot{
     private int shootNum = 3;

    // power of each bullet
    private int power = 20;

    // forward direction (1 represents down)
    private int direction = 1;

    public List<BaseBullet> shoot(AbstractAircraft craft) {
        List<BaseBullet> res = new LinkedList<>();
        int x = craft.getLocationX();
        int y = craft.getLocationY() + direction*2;
        // get the speed of centric bullets
        final int speedCenter = craft.getSpeedY() + direction*5;
        final int Angle = 100;
        final double radStep = Math.toRadians(Angle / shootNum);
        double baseRad = Math.toRadians(90 * direction); 

        BaseBullet bullet;
        for(int i=0; i<shootNum; i++){
            // calculate the angle of each bullet
            double delta = (i - (shootNum - 1) / 2.0) * radStep; // 对称分布
            double bulletRad = baseRad + delta;
            
            // split the speed 
            int speedX = (int) Math.round(speedCenter * Math.cos(bulletRad));
            int speedY = (int) Math.round(speedCenter * Math.sin(bulletRad));

            bullet = new EnemyBullet(x, y, speedX, speedY, power);
            res.add(bullet);
        }
        return res;
    }
}
