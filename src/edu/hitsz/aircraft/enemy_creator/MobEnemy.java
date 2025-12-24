package edu.hitsz.aircraft.enemy_creator;

import edu.hitsz.aircraft.enemy_product.MobEnemyProduct;
import edu.hitsz.application.ImageManager;
import edu.hitsz.application.Main;
import edu.hitsz.strategy.AircraftShoot;

public class MobEnemy extends EnemyCreator {

    public MobEnemyProduct createNewEnemy(int hp, int speed) {
        return new MobEnemyProduct( (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.MOB_ENEMY_IMAGE.getWidth())),
                            (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                            0,
                speed,
                hp);
    }

}