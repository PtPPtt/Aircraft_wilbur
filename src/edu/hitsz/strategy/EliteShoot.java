package edu.hitsz.strategy;

import java.util.LinkedList;
import java.util.List;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;

public class EliteShoot implements AircraftShoot{
     private int shootNum = 3;

    // power of each bullet
    private int power = 20;

    // forward direction (1 represents down)
    private int direction = 1;

    public List<BaseBullet> shoot(AbstractAircraft craft) {
        List<BaseBullet> res = new LinkedList<>();
        int x = craft.getLocationX();
        int y = craft.getLocationY() + direction*2;
        int speedX = 0;
        int speedY = craft.getSpeedY() + direction*5;
        BaseBullet bullet;
        for(int i=0; i<shootNum; i++){
            // 子弹发射位置相对飞机位置向前偏移
            // 多个子弹横向分散
            bullet = new EnemyBullet(x + (i*2 - shootNum + 1)*10, y, speedX, speedY, power);
            res.add(bullet);
        }
        return res;
    }
}
