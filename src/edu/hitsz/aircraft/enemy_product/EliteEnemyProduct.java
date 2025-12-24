package edu.hitsz.aircraft.enemy_product;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.application.Main;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.observer.Observer;
import edu.hitsz.strategy.AircraftShoot;
import edu.hitsz.strategy.EliteShoot;

import java.util.List;


public class EliteEnemyProduct extends AbstractAircraft implements Observer {
    private AircraftShoot shootStrategy;
    
    public EliteEnemyProduct(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
        this.shootStrategy = new EliteShoot();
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
