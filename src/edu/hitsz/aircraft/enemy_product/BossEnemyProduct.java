package edu.hitsz.aircraft.enemy_product;

import java.util.List;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.strategy.AircraftShoot;
import edu.hitsz.strategy.BossShoot;

// remain to be implemented 

public class BossEnemyProduct extends AbstractAircraft {
    private AircraftShoot shootStrategy;

    public BossEnemyProduct(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
        this.shootStrategy = new BossShoot();
    }

    @Override
    public void forward() {
        super.forward();
    }

    // remain to be implemented 
    @Override
    public List<BaseBullet> shoot() {
        return shootStrategy.shoot(this); 
    }
    public void update(){}
}
