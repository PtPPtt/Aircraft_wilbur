package edu.hitsz.aircraft.enemy_creator;

import edu.hitsz.aircraft.enemy_product.BossEnemyProduct;
import edu.hitsz.application.ImageManager;
import edu.hitsz.application.Main;
import edu.hitsz.strategy.AircraftShoot;

public class BossEnemy extends EnemyCreator {

    public BossEnemyProduct createNewEnemy(int bossHp, int speed) {
        return new BossEnemyProduct( (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.MOB_ENEMY_IMAGE.getWidth())),
                            (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                speed,
                            0,
                bossHp);
    }

}