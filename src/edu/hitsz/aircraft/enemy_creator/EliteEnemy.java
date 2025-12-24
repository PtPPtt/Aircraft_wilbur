package edu.hitsz.aircraft.enemy_creator;

import edu.hitsz.aircraft.enemy_product.EliteEnemyProduct;
import edu.hitsz.application.ImageManager;
import edu.hitsz.application.Main;
import edu.hitsz.strategy.AircraftShoot;

public class EliteEnemy extends EnemyCreator {

    public EliteEnemyProduct createNewEnemy(int hp, int speed) {
        return new EliteEnemyProduct((int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.ELITE_ENEMY_IMAGE.getWidth())),
                            (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                            0,
                speed,
                hp);
    }

}
