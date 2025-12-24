package edu.hitsz.application;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.aircraft.enemy_creator.BossEnemy;
import edu.hitsz.ranking.ScoreDaoImplNormal;
import edu.hitsz.ranking.ScoreService;

public class GameNormal extends AbstractGame{
    public GameNormal(boolean soundEnable){
        super(soundEnable);
    }

    protected void initializeDifficultySettings(){
        enemyMaxNumber = 6;
        eliteMaxNumber = 2;
        superEliteMaxNumber = 1;
        enemyTimeInterval = 45;
        normalEnemyHp = 60;
        eliteEnemyHp = 90;
        superEliteEnemyHp = 120;

        bossSpeed = 3;
        normalEnemySpeed = 5;
        eliteEnemySpeed = 5;
        superEliteEnemySpeed = 5;

        enemyAttributeIncreaseInterval = 30000; // 属性增长间隔(ms)
        enemyHpIncreaseRate = 0.005;          // 血量增长率(百分比)
        enemySpeedIncreaseRate = 0.005;

        mobEnemyProbability = 0.66;
        eliteEnemyProbability = 0.22;
        superEliteEnemyProbability = 0.12;

        bossMaxNumber = 1;
        bossBornScore = new int[]{1000, 3000, 6000, 10000};
        bossBornScoreStep = 2000;
        bossBornScoreMaxStage = 4;
        bossBornSplit = 1;
        bossHp = 500;

        BACKGROUND_IMAGE = ImageManager.BACKGROUND_IMAGE_NORMAL;
        scoreService = new ScoreService(new ScoreDaoImplNormal());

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
        return 1;
    }
}
