package edu.hitsz.aircraft.enemy_creator;

import edu.hitsz.aircraft.enemy_product.SuperEliteEnemyProduct;
import edu.hitsz.application.ImageManager;
import edu.hitsz.application.Main;
import edu.hitsz.strategy.AircraftShoot;

public class SuperEliteEnemy extends EnemyCreator{

    public SuperEliteEnemyProduct createNewEnemy(int hp, int speed) {
        return new SuperEliteEnemyProduct( (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.MOB_ENEMY_IMAGE.getWidth())),
                            (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                            3,
                speed,
                hp);
    }
}
