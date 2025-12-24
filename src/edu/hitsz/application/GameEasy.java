package edu.hitsz.application;

import edu.hitsz.aircraft.enemy_creator.BossEnemy;
import edu.hitsz.ranking.ScoreDaoImplEasy;
import edu.hitsz.ranking.ScoreService;

public class GameEasy extends AbstractGame{
    public GameEasy(boolean soundEnable){
        super(soundEnable);
    }

    protected void initializeDifficultySettings(){
        enemyMaxNumber = 5;
        eliteMaxNumber = 1;
        superEliteMaxNumber = 1;
        enemyTimeInterval = 40;
        normalEnemyHp = 30;
        eliteEnemyHp = 60;
        superEliteEnemyHp = 90;

        bossSpeed = 3;
        normalEnemySpeed = 5;
        eliteEnemySpeed = 5;
        superEliteEnemySpeed = 5;

        enemyAttributeIncreaseInterval = 0; // 属性增长间隔(ms)
        enemyHpIncreaseRate = 0;          // 血量增长率(百分比)
        enemySpeedIncreaseRate = 0;

        mobEnemyProbability = 0.7;
        eliteEnemyProbability = 0.2;
        superEliteEnemyProbability = 0.1;

        // 简单模式没有boss生成，所以全设置为0
        bossMaxNumber = 0;
        bossBornScore = null;
        bossBornScoreStep = 0;
        bossBornScoreMaxStage = 0;
        bossBornSplit = 0;
        bossHp = 0;


        BACKGROUND_IMAGE = ImageManager.BACKGROUND_IMAGE_EASY;
        scoreService = new ScoreService(new ScoreDaoImplEasy());

    }

    protected void handleBossEnemyGeneration() {}
    protected void shootActionBossEnemy() {}

    protected int getDifficultyLevel(){
        return 0;
    }
}
