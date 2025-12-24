package edu.hitsz.strategy;
import java.util.LinkedList;
import java.util.List;
import edu.hitsz.bullet.*;
import edu.hitsz.aircraft.AbstractAircraft;

public class BossShoot implements AircraftShoot{
    private int direction = 1;
    private int shootNum = 20;
    private int power = 20;

    public List<BaseBullet> shoot(AbstractAircraft craft){
        List<BaseBullet> res = new LinkedList<>();
        int x = craft.getLocationX();
        int y = craft.getLocationY() + direction * 2;

        final int radius   = 10;                       // 圆半径（像素）
        final int speedModule = Math.abs(craft.getSpeedY()) + 5; // 子弹速率大小
        final double radStep = 2 * Math.PI / shootNum; // 均分 360°

        for (int i = 0; i < shootNum; i++) {
            double angle = i * radStep;                // 0 ~ 2π
            // 圆边缘的坐标偏移
            int dx = (int) (radius * Math.cos(angle));
            int dy = (int) (radius * Math.sin(angle));

            /* 把“位置偏移”转成“速度方向”即可得到空心圆扩散 */
            int speedX = (int) Math.round(speedModule * Math.cos(angle));
            int speedY = (int) Math.round(speedModule * Math.sin(angle));

            /* 从圆心发出，但方向指向圆边缘 → 空心圆弹幕 */
            res.add(new EnemyBullet(x + dx, y + dy, speedX, speedY, power));
        }
        return res;
    }
}
