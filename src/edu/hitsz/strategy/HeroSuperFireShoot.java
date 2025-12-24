package edu.hitsz.strategy;

import java.util.LinkedList;
import java.util.List;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.HeroBullet;

public class HeroSuperFireShoot implements AircraftShoot{
    private int shootNum = 20;
    private int power = 30;
    private int direction = -1;

    @Override
public List<BaseBullet> shoot(AbstractAircraft craft) {
    List<BaseBullet> res = new LinkedList<>();
    int cx = craft.getLocationX();
    int cy = craft.getLocationY() + direction * 2;   // 圆心

    final int radius      = 12;                      // 出生圆半径
    final int speedModule = Math.abs(craft.getSpeedY()) + 15; // 速率大小
    final double radStep  = 2 * Math.PI / shootNum;  // 均分 360°

    for (int i = 0; i < shootNum; i++) {
        double angle = i * radStep;
        double ux = Math.cos(angle);
        double uy = Math.sin(angle);

        /* 1. 出生点：圆边缘 */
        int bx = (int) (cx + radius * ux);
        int by = (int) (cy + radius * uy);

        /* 2. 速度方向：沿半径向外 → 空心圆扩散 */
        int vx = (int) Math.round(speedModule * ux);
        int vy = (int) Math.round(speedModule * uy) * direction; // 垂直方向修正

        res.add(new HeroBullet(bx, by, vx, vy, power));
    }
    return res;
}
}
