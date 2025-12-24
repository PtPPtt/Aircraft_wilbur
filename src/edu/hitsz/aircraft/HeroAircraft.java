package edu.hitsz.aircraft;

import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.HeroBullet;
import edu.hitsz.strategy.AircraftShoot;
import edu.hitsz.strategy.HeroNormalShoot;

import java.util.LinkedList;
import java.util.List;

/**
 * 英雄飞机，游戏玩家操控
 * @author hitsz
 */
public class HeroAircraft extends AbstractAircraft {

    private AircraftShoot shootStrategy;

    /**
     * @param locationX 英雄机位置x坐标
     * @param locationY 英雄机位置y坐标
     * @param speedX 英雄机射出的子弹的基准速度（英雄机无特定速度）
     * @param speedY 英雄机射出的子弹的基准速度（英雄机无特定速度）
     * @param hp    初始生命值
     */
    public HeroAircraft(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
        this.shootStrategy = new HeroNormalShoot();
    }

    @Override
    public void forward() {
        // 英雄机由鼠标控制，不通过forward函数移动
    }

    @Override
    /**
     * 通过射击产生子弹
     * @return 射击出的子弹List
     */
    public List<BaseBullet> shoot() {
        return shootStrategy.shoot(this); 
    }

    public void increaseHp(int num) {
        int hp_curr = this.hp + num;
        if(hp_curr > maxHp) {
            this.hp = maxHp;
        } else {
            this.hp = hp_curr;
        }
    }

    public void setShootStrategy(AircraftShoot shootStrategy) {
        this.shootStrategy = shootStrategy;
    }

    public AircraftShoot getShootStrategy() {return shootStrategy;}

    public void update(){}
}
