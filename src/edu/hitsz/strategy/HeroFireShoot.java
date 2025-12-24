package edu.hitsz.strategy;

import java.util.LinkedList;
import java.util.List;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.HeroBullet;

public class HeroFireShoot implements AircraftShoot {

    private int shootNum = 3;          // 散射数量，可外部 set
    private int power   = 30;
    private int direction = -1;        // -1 向上，1 向下

    /* 可调用此接口动态改散射密度 */
    public void setShootNum(int shootNum) {
        this.shootNum = shootNum;
    }

    @Override
    public List<BaseBullet> shoot(AbstractAircraft craft) {
        List<BaseBullet> res = new LinkedList<>();

        int x = craft.getLocationX();
        int y = craft.getLocationY() + direction * 2;

        /* 垂直速度：大小固定，方向由 direction 决定 */
        int speedY = (Math.abs(craft.getSpeedY()) + 15) * direction;

        /* 扇形总角度（可调） */
        int totalAngle = 30;
        double radStep = Math.toRadians(totalAngle) / (shootNum - 1);

        for (int i = 0; i < shootNum; i++) {
            double deltaRad = (i - (shootNum - 1) / 2.0) * radStep;
            int speedX = (int) Math.round(Math.tan(deltaRad) * Math.abs(speedY));
            /* 水平位置微偏移，让子弹不重叠 */
            int offsetX = (i - (shootNum - 1) / 2) * 12;
            res.add(new HeroBullet(x + offsetX, y, speedX, speedY, power));
        }
        return res;
    }
}