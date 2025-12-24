package edu.hitsz.application;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.aircraft.enemy_creator.BossEnemy;
import edu.hitsz.ranking.ScoreDaoImplHard;
import edu.hitsz.ranking.ScoreService;

public class GameHard extends AbstractGame{
    public GameHard(boolean soundEnable){
        super(soundEnable);
    }

    protected void initializeDifficultySettings(){
        enemyMaxNumber = 7;
        eliteMaxNumber = 2;
        superEliteMaxNumber = 2;
        enemyTimeInterval = 50;
        normalEnemyHp = 60;
        eliteEnemyHp = 90;
        superEliteEnemyHp = 120;

        bossSpeed = 3;
        normalEnemySpeed = 5;
        eliteEnemySpeed = 5;
        superEliteEnemySpeed = 5;

        enemyAttributeIncreaseInterval = 20000;
        enemyHpIncreaseRate = 0.01;
        enemySpeedIncreaseRate = 0.01;

        mobEnemyProbability = 0.62;
        eliteEnemyProbability = 0.24;
        superEliteEnemyProbability = 0.14;

        // 简单模式没有boss生成，所以全设置为0
        bossMaxNumber = 2;
        bossBornScore = new int[]{1000, 2000, 4000, 7000};
        bossBornScoreStep = 1200;
        bossBornScoreMaxStage = 4;
        bossBornSplit = 1;
        bossHp = 500;

        BACKGROUND_IMAGE = ImageManager.BACKGROUND_IMAGE_HARD;
        scoreService = new ScoreService(new ScoreDaoImplHard());

    }

    protected void handleBossEnemyGeneration() {
        if (bossBornScoreStage < bossBornScoreMaxStage && score > bossBornScore[bossBornScoreStage]) {
            if (bossEnemyAircrafts.size() < bossMaxNumber) {
                AbstractAircraft bossEnemy = createBossEnemyWithCurrentAttributes();
                bossEnemyAircrafts.add(bossEnemy);
                bossBornScoreStage++;
            }
        } else {
            int exceedScore = score - bossBornScore[bossBornScoreMaxStage - 1];
            if (bossEnemyAircrafts.size() < bossMaxNumber && (exceedScore / bossBornScoreStep) >= bossBornSplit) {
                bossBornSplit++;
                AbstractAircraft bossEnemy = createBossEnemyWithCurrentAttributes();
                bossEnemyAircrafts.add(bossEnemy);
            }
        }

    }

    protected void shootActionBossEnemy() {
        // enemy shoots
        if(bossEnemyAircrafts.size() == 0) return;
        for(int i = 0; i<bossEnemyAircrafts.size(); i++)
        {
            enemyBullets.addAll(bossEnemyAircrafts.get(i).shoot());
        }
    }

    protected int getDifficultyLevel(){
        return 2;
    }
}
