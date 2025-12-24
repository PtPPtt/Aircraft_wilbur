package edu.hitsz.aircraft.enemy_product;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.application.Main;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.observer.Observer;
import edu.hitsz.strategy.AircraftShoot;
import edu.hitsz.strategy.MobShoot;

import java.util.List;

/**
 * 普通敌机
 * 不可射击
 *
 * @author hitsz
 */
public class MobEnemyProduct extends AbstractAircraft implements Observer {

   private AircraftShoot shootStrategy;
    
    public MobEnemyProduct(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
        this.shootStrategy = new MobShoot();
    }

    @Override
    public void forward() {
        super.forward();
        // 判定 y 轴向下飞行出界
        if (locationY >= Main.WINDOW_HEIGHT ) {
            vanish();
        }
    }


    @Override
    public List<BaseBullet> shoot() {
        return shootStrategy.shoot(this); 
    }

    public void update() {
        this.vanish();
    }
}



