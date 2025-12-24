package edu.hitsz.application;

import edu.hitsz.aircraft.*;
import edu.hitsz.aircraft.enemy_creator.BossEnemy;
import edu.hitsz.aircraft.enemy_creator.EliteEnemy;
import edu.hitsz.aircraft.enemy_creator.MobEnemy;
import edu.hitsz.aircraft.enemy_creator.SuperEliteEnemy;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.flyingprops.*;
import edu.hitsz.ranking.ScoreService;
import edu.hitsz.strategy.*;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.basic.AbstractFlyingObject;
import org.apache.commons.lang3.concurrent.BasicThreadFactory;
import edu.hitsz.observer.Observer;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;
import java.util.concurrent.*;

/**
 * 游戏抽象基类，使用模板方法模式定义游戏框架
 * 具体的难度由子类实现
 */
public abstract class AbstractGame extends JPanel {

    protected int backGroundTop = 0;

    /**
     * Scheduled 线程池，用于任务调度
     */
    protected final ScheduledExecutorService executorService;
    protected final ExecutorService soundEffectExecutor;
    protected final Map<String, MusicThread> soundCache;

    // record the score
    protected ScoreService scoreService;

    /**
     * 时间间隔(ms)，控制刷新频率
     */
    protected final int timeInterval = 40;

    protected final HeroSingleton heroAircraft;
    protected final List<AbstractAircraft> enemyAircrafts;
    protected final List<AbstractAircraft> eliteEnemyAircrafts;
    protected final List<AbstractAircraft> superEliteEnemyAircrafts;
    protected final List<AbstractAircraft> bossEnemyAircrafts;
    protected final List<BaseBullet> heroBullets;
    protected final List<BaseBullet> enemyBullets;
    protected final List<FlyingProps> flyingProps;

    protected BufferedImage BACKGROUND_IMAGE;

    // 敌机数量配置 - 由子类具体设置
    protected int enemyMaxNumber;
    protected int eliteMaxNumber;
    protected int superEliteMaxNumber;
    protected int bossMaxNumber;

    protected int[] bossBornScore;
    protected int bossBornScoreStep;
    protected int bossBornScoreMaxStage;
    protected int bossBornScoreStage;
    protected int bossBornSplit;

    protected int enemyTimeInterval;

    protected double mobEnemyProbability;
    protected double eliteEnemyProbability;
    protected double superEliteEnemyProbability;

    protected int bossHp;
    protected int normalEnemyHp;
    protected int eliteEnemyHp;
    protected int superEliteEnemyHp;

    protected int bossSpeed;
    protected int normalEnemySpeed;
    protected int eliteEnemySpeed;
    protected int superEliteEnemySpeed;

    // 敌机属性增长机制
    protected long enemyAttributeIncreaseInterval; // 属性增长间隔(ms)
    protected double enemyHpIncreaseRate;          // 血量增长率(百分比)
    protected double enemySpeedIncreaseRate;       // 速度增长率(百分比)

    protected long lastAttributeIncreaseTime = 0;  // 上次属性增长时间
    protected int attributeIncreaseCount = 0;      // 属性增长次数

    // 当前敌机属性倍数
    protected double currentHpMultiplier = 1.0;
    protected double currentSpeedMultiplier = 1.0;


    /**
     * 当前得分
     */
    protected int score = 0;
    /**
     * 当前时刻
     */
    protected int time = 0;

    /**
     * 周期（ms)
     */
    protected int cycleDuration = 600;
    protected int cycleTime = 0;
    protected int cycleTimeBoss = 0;

    /**
     * 游戏结束标志
     */
    protected boolean gameOverFlag = false;

    protected MusicThread backgroundMusic;
    protected MusicThread bossMusic;
    protected boolean isBossMusicPlaying;
    protected boolean soundEnable;

    protected static final String BACKGROUNDBGM = "src/videos/bgm.wav";
    protected static final String BOSSBGM = "src/videos/bgm_boss.wav";
    protected static final String EXPLOSION = "src/videos/bomb_explosion.wav";
    protected static final String BULLET = "src/videos/bullet.wav";
    protected static final String BULLETHIT = "src/videos/bullet_hit.wav";
    protected static final String GAMEOVER = "src/videos/game_over.wav";
    protected static final String GETSUPPLY = "src/videos/get_supply.wav";

    protected ScheduledExecutorService powerUpExecutor;
    protected ScheduledFuture<?> firePowerTask;
    protected ScheduledFuture<?> superFirePowerTask;
    protected volatile boolean isFirePowerActive = false;
    protected volatile boolean isSuperFirePowerActive = false;
    protected long firePowerDuration = 5000;
    protected long superFirePowerDuration = 4000;

    protected AircraftShoot originalShootStrategy;
    protected AircraftShoot fireShootStrategy;
    protected AircraftShoot superFireShootStrategy;

    protected final Map<PropType, Double> propTypeProbabilities = new EnumMap<>(PropType.class);
    protected final Random rand = new Random();
    protected final Map<PropType, PropCreator> propCreators = new EnumMap<>(PropType.class);

    @FunctionalInterface
    public interface PropFactory {
        FlyingProps create(int locationX, int locationY, int speedY, int speedX);
    }

    public AbstractGame(boolean soundEnable) {
        this.soundEnable = soundEnable;
        isBossMusicPlaying = false;

        // 模板方法：初始化游戏配置
        initializeDifficultySettings();
        initializePropProbabilities();
        initializePropCreators();

        initBackgroundMusic(BACKGROUNDBGM);
        initBossMusic(BOSSBGM);

        this.soundEffectExecutor = Executors.newFixedThreadPool(3,
                new BasicThreadFactory.Builder().namingPattern("sound-effect-%d").daemon(true).build());
        this.soundCache = new ConcurrentHashMap<>();
        preloadSoundEffects();

        this.powerUpExecutor = Executors.newScheduledThreadPool(2,
                new BasicThreadFactory.Builder().namingPattern("powerup-%d").daemon(true).build());

        // 初始化游戏对象
        heroAircraft = HeroSingleton.getInstance(Main.WINDOW_WIDTH / 2,
                Main.WINDOW_HEIGHT - ImageManager.HERO_IMAGE.getHeight(),
                0, 0, 200);

        initializeShootStrategies();

        enemyAircrafts = new LinkedList<>();
        eliteEnemyAircrafts = new LinkedList<>();
        superEliteEnemyAircrafts = new LinkedList<>();
        bossEnemyAircrafts = new LinkedList<>();
        heroBullets = new LinkedList<>();
        enemyBullets = new LinkedList<>();
        flyingProps = new LinkedList<>();

        this.executorService = new ScheduledThreadPoolExecutor(1,
                new BasicThreadFactory.Builder().namingPattern("game-action-%d").daemon(true).build());


        //启动英雄机鼠标监听
        new HeroController(this, heroAircraft);
    }

    /**
     * 模板方法：初始化难度特定设置
     * 由子类实现具体的难度配置
     */
    protected abstract void initializeDifficultySettings();


    /**
     * 初始化道具概率配置 - 可由子类重写
     */
    protected void initializePropProbabilities() {
        propTypeProbabilities.put(PropType.HEAL, 0.25);
        propTypeProbabilities.put(PropType.BOMB, 0.25);
        propTypeProbabilities.put(PropType.FIRE, 0.25);
        propTypeProbabilities.put(PropType.SUPERFIRE, 0.25);
    }

    /**
     * 初始化道具工厂
     */
    protected void initializePropCreators() {
        propCreators.put(PropType.HEAL,  new HpPack());
        propCreators.put(PropType.BOMB, new BombSupply());
        propCreators.put(PropType.FIRE, new FireSupply());
        propCreators.put(PropType.SUPERFIRE, new SuperFireSupply());
    }

    protected FlyingProps createProp(PropType propType, int locationX, int locationY) {
        PropCreator creator = propCreators.get(propType);
        if (creator != null) {
            return creator.createNewProp(locationX, locationY, 5, 3);
        }
        return new HpPack().createNewProp(locationX, locationY, 5, 3);
    }
    /**
     * 根据概率随机选择道具类型
     */
    protected PropType selectPropTypeByProbability() {
        double randValue = rand.nextDouble();
        double cumulativeProb = 0.0;

        for (Map.Entry<PropType, Double> entry : propTypeProbabilities.entrySet()) {
            cumulativeProb += entry.getValue();
            if (randValue <= cumulativeProb) {
                return entry.getKey();
            }
        }

        return PropType.HEAL;
    }

    /**
     * 创建指定类型的道具
     */


    /**
     * 为精英敌机生成道具
     */
    protected List<FlyingProps> createPropsForEliteEnemy(int locationX, int locationY) {
        List<FlyingProps> props = new ArrayList<>();
        if (rand.nextDouble() < 0.6) {
            PropType selectedType = selectPropTypeByProbability();
            props.add(createProp(selectedType, locationX, locationY));
        }
        return props;
    }

    /**
     * 为超级精英敌机生成道具
     */
    protected List<FlyingProps> createPropsForSuperEliteEnemy(int locationX, int locationY) {
        List<FlyingProps> props = new ArrayList<>();
        PropType selectedType = selectPropTypeByProbability();
        props.add(createProp(selectedType, locationX, locationY));
        return props;
    }

    /**
     * 为Boss敌机生成道具
     */
    protected List<FlyingProps> createPropsForBossEnemy(int locationX, int locationY) {
        List<FlyingProps> props = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            PropType selectedType = selectPropTypeByProbability();
            int offsetX = rand.nextInt(20) - 10;
            int offsetY = rand.nextInt(20) - 10;
            props.add(createProp(selectedType, locationX + offsetX, locationY + offsetY));
        }
        return props;
    }

    protected void initializeShootStrategies() {
        originalShootStrategy = heroAircraft.getShootStrategy();
        fireShootStrategy = new HeroFireShoot();
        superFireShootStrategy = new HeroSuperFireShoot();
    }

    // 以下为游戏核心逻辑方法，这些是模板方法中的具体步骤
    // 由于篇幅限制，这里只列出方法签名，具体实现与你的Game类相同

    protected void initBackgroundMusic(String musicFile) {
        try {
            backgroundMusic = new MusicThread(musicFile);
            backgroundMusic.setLoop(true); // 设置为循环播放
            backgroundMusic.setDaemon(true); // 设置为守护线程
        } catch (Exception e) {
            System.err.println("背景音乐初始化失败: " + musicFile);
            e.printStackTrace();
        }
    }


    protected void initBossMusic(String musicFile) {
        try{
            bossMusic = new MusicThread(musicFile);
            backgroundMusic.setLoop(true); // 设置为循环播放
            backgroundMusic.setDaemon(true);
        } catch (Exception e) {
            System.err.println("BOSS音乐初始化失败: " + musicFile);
            e.printStackTrace();
        }
    }


    protected void preloadSoundEffects() {
        String [] soundFiles = {BULLET, BULLETHIT, EXPLOSION, GETSUPPLY, GAMEOVER};
        for (String soundFile : soundFiles) {
            try {
                MusicThread soundThread = new MusicThread(soundFile);
                soundCache.put(soundFile, soundThread);
            } catch (Exception e) {
                System.err.println("预加载音效失败: " + soundFile);
            }
        }
    }

    protected void activateFirePower() {
        // 如果已经有FIRE效果，先取消之前的
        if (isFirePowerActive && firePowerTask != null) {
            firePowerTask.cancel(true);
        }

        // 如果SUPERFIRE效果正在运行，先停止它（根据游戏设计决定是否互斥）
        if (isSuperFirePowerActive) {
            deactivateSuperFirePower();
        }

        // 应用FIRE射击策略
        heroAircraft.setShootStrategy(fireShootStrategy);
        isFirePowerActive = true;

        System.out.println("FIRE道具激活！持续时间: " + firePowerDuration + "ms");

        // 安排定时任务，在指定时间后恢复原始射击策略
        firePowerTask = powerUpExecutor.schedule(() -> {
            deactivateFirePower();
        }, firePowerDuration, TimeUnit.MILLISECONDS);
    }

    /**
     * 取消FIRE道具效果
     */
    protected void deactivateFirePower() {
        if (isFirePowerActive) {
            heroAircraft.setShootStrategy(originalShootStrategy);
            isFirePowerActive = false;
            System.out.println("FIRE道具效果结束，恢复原始射击模式");
        }
    }

    /**
     * 激活SUPERFIRE道具效果
     */
    protected void activateSuperFirePower() {
        // 如果已经有SUPERFIRE效果，先取消之前的
        if (isSuperFirePowerActive && superFirePowerTask != null) {
            superFirePowerTask.cancel(true);
        }

        // 如果FIRE效果正在运行，先停止它
        if (isFirePowerActive) {
            deactivateFirePower();
        }

        // 应用SUPERFIRE射击策略
        heroAircraft.setShootStrategy(superFireShootStrategy);
        isSuperFirePowerActive = true;

        System.out.println("SUPERFIRE道具激活！持续时间: " + superFirePowerDuration + "ms");

        // 安排定时任务
        superFirePowerTask = powerUpExecutor.schedule(() -> {
            deactivateSuperFirePower();
        }, superFirePowerDuration, TimeUnit.MILLISECONDS);
    }

    /**
     * 取消SUPERFIRE道具效果
     */
    protected void deactivateSuperFirePower() {
        if (isSuperFirePowerActive) {
            heroAircraft.setShootStrategy(originalShootStrategy);
            isSuperFirePowerActive = false;
            System.out.println("SUPERFIRE道具效果结束，恢复原始射击模式");
        }
    }


    /**
     * 游戏启动入口 - 模板方法
     */
    public void action() {
        startBackgroundMusic();

        Runnable task = () -> {
            time += timeInterval;

            checkAndIncreaseEnemyAttributes();

            // 敌机产生逻辑
//            if (timeCountAndNewCycleJudge()) {
//                if (enemyAircrafts.size() < enemyMaxNumber) {
//                    MobEnemy creator = new MobEnemy();
//                    enemyAircrafts.add(creator.createNewEnemy());
//                }
//                shootAction();
//            }
//
//            if (timeCountAndNewCycleJudgeForEliteEnemy()) {
//                if (eliteEnemyAircrafts.size() < eliteMaxNumber) {
//                    EliteEnemy eliteCreator = new EliteEnemy();
//                    eliteEnemyAircrafts.add(eliteCreator.createNewEnemy());
//                }
//                shootActionEnemy();
//            }
//
//            if (timeCountAndNewCycleJudgeForSuperEliteEnemy()) {
//                if (superEliteEnemyAircrafts.size() < superEliteMaxNumber) {
//                    SuperEliteEnemy superEliteCreator = new SuperEliteEnemy();
//                    superEliteEnemyAircrafts.add(superEliteCreator.createNewEnemy());
//                }
//                shootActionSuperEliteEnemy();
//            }

            // 敌机产生逻辑 - 按概率随机生成普通敌机、精英敌机和超级精英敌机
            if (timeCountAndNewCycleJudge()) {
                generateRandomEnemy();
                shootAction();
                shootActionEnemy();
                shootActionSuperEliteEnemy();
            }

            if (timeCountAndNewCycleJudgeForBossEnemy()) {
                handleBossEnemyGeneration();
                shootActionBossEnemy();
            }

            checkBossMusic();
            bulletsMoveAction();
            aircraftsMoveAction();
            propsMoveAction();
            crashCheckAction();
            postProcessAction();
            repaint();

            // 游戏结束检查
            if (heroAircraft.getHp() <= 0) {
                handleGameOver();
            }
        };

        executorService.scheduleWithFixedDelay(task, timeInterval, timeInterval, TimeUnit.MILLISECONDS);
    }

    /**
     * 处理Boss敌机生成逻辑
     */

    protected abstract void handleBossEnemyGeneration();
    protected abstract void shootActionBossEnemy();
    protected abstract int getDifficultyLevel();

    /**
     * 检查并增加敌机属性
     */
    protected void checkAndIncreaseEnemyAttributes() {
        if (enemyAttributeIncreaseInterval > 0 &&
                time - lastAttributeIncreaseTime >= enemyAttributeIncreaseInterval) {

            increaseEnemyAttributes();
            lastAttributeIncreaseTime = time;
            attributeIncreaseCount++;

            System.out.println("敌机属性已增强! 第" + attributeIncreaseCount + "次增强");
            System.out.println("当前属性倍数 - HP: " + currentHpMultiplier +
                    ", 速度: " + currentSpeedMultiplier);
        }
    }

    /**
     * 增加敌机属性
     */
    protected void increaseEnemyAttributes() {
        if (enemyHpIncreaseRate > 0) {
            currentHpMultiplier *= (1 + enemyHpIncreaseRate);
        }

        if (enemySpeedIncreaseRate > 0) {
            currentSpeedMultiplier *= (1 + enemySpeedIncreaseRate);
        }
    }

    /**
     * 创建具有当前属性倍数的普通敌机
     */
    protected AbstractAircraft createMobEnemyWithCurrentAttributes() {
        int enhancedHp = (int)(normalEnemyHp * currentHpMultiplier);
        int enhancedSpeed = (int)(normalEnemySpeed * currentSpeedMultiplier);
        MobEnemy creator = new MobEnemy();
        AbstractAircraft enemy = creator.createNewEnemy(enhancedHp, enhancedSpeed);


        return enemy;
    }

    /**
     * 创建具有当前属性倍数的精英敌机
     */
    protected AbstractAircraft createEliteEnemyWithCurrentAttributes() {
        int enhancedHp = (int)(eliteEnemyHp * currentHpMultiplier);
        int enhancedSpeed = (int)(eliteEnemySpeed * currentSpeedMultiplier);
        EliteEnemy creator = new EliteEnemy();
        AbstractAircraft enemy = creator.createNewEnemy(enhancedHp, enhancedSpeed);

        return enemy;
    }

    /**
     * 创建具有当前属性倍数的超级精英敌机
     */
    protected AbstractAircraft createSuperEliteEnemyWithCurrentAttributes() {
        int enhancedHp = (int)(superEliteEnemyHp * currentHpMultiplier);
        int enhancedSpeed = (int)(superEliteEnemySpeed * currentSpeedMultiplier);
        SuperEliteEnemy creator = new SuperEliteEnemy();
        AbstractAircraft enemy = creator.createNewEnemy(enhancedHp, enhancedSpeed);

        return enemy;
    }

    /**
     * 创建具有当前属性倍数的Boss敌机
     */
    protected AbstractAircraft createBossEnemyWithCurrentAttributes() {
        int enhancedHp = (int)(bossHp * currentHpMultiplier);
        int enhancedSpeed = (int)(bossSpeed * currentSpeedMultiplier);
        BossEnemy creator = new BossEnemy();
        AbstractAircraft enemy = creator.createNewEnemy(enhancedHp, enhancedSpeed);

        return enemy;
    }

    /**
     * 按概率随机生成敌机
     */
    protected void generateRandomEnemy() {
        double randomValue = rand.nextDouble();
        double cumulativeProbability = 0.0;

        // 普通敌机
        cumulativeProbability += mobEnemyProbability;
        if (randomValue <= cumulativeProbability) {
            if (enemyAircrafts.size() < enemyMaxNumber) {
                AbstractAircraft enemy = createMobEnemyWithCurrentAttributes();
                enemyAircrafts.add(enemy);
            }
            return;
        }

        // 精英敌机
        cumulativeProbability += eliteEnemyProbability;
        if (randomValue <= cumulativeProbability) {
            if (eliteEnemyAircrafts.size() < eliteMaxNumber) {
                AbstractAircraft eliteEnemy = createEliteEnemyWithCurrentAttributes();
                eliteEnemyAircrafts.add(eliteEnemy);
            }
            return;
        }

        // 超级精英敌机
        cumulativeProbability += superEliteEnemyProbability;
        if (randomValue <= cumulativeProbability) {
            if (superEliteEnemyAircrafts.size() < superEliteMaxNumber) {
                AbstractAircraft superEliteEnemy = createSuperEliteEnemyWithCurrentAttributes();
                superEliteEnemyAircrafts.add(superEliteEnemy);
            }
            return;
        }

        // 如果随机值超过所有概率之和，则不生成敌机
    }


    /**
     * 停止所有游戏相关线程和任务
     */
    protected void stopAllGameThreads() {
        // 设置游戏结束标志
        gameOverFlag = true;

        // 1. 停止火力道具相关任务
        if (firePowerTask != null && !firePowerTask.isDone()) {
            firePowerTask.cancel(true);
            System.out.println("FIRE道具任务已停止");
        }

        if (superFirePowerTask != null && !superFirePowerTask.isDone()) {
            superFirePowerTask.cancel(true);
            System.out.println("SUPERFIRE道具任务已停止");
        }

        // 重置火力道具状态
        isFirePowerActive = false;
        isSuperFirePowerActive = false;

        // 恢复原始射击策略
        if (heroAircraft != null) {
            heroAircraft.setShootStrategy(originalShootStrategy);
        }

        // 2. 停止火力道具执行器
        if (powerUpExecutor != null && !powerUpExecutor.isShutdown()) {
            powerUpExecutor.shutdownNow();
            try {
                if (!powerUpExecutor.awaitTermination(1, TimeUnit.SECONDS)) {
                    System.out.println("火力道具执行器强制关闭");
                }
            } catch (InterruptedException e) {
                powerUpExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        // 3. 停止游戏主执行器
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdownNow();
            try {
                if (!executorService.awaitTermination(1, TimeUnit.SECONDS)) {
                    System.out.println("游戏主执行器强制关闭");
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        // 4. 停止音效执行器
        if (soundEffectExecutor != null && !soundEffectExecutor.isShutdown()) {
            soundEffectExecutor.shutdownNow();
            try {
                if (!soundEffectExecutor.awaitTermination(1, TimeUnit.SECONDS)) {
                    System.out.println("音效执行器强制关闭");
                }
            } catch (InterruptedException e) {
                soundEffectExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        // 5. 停止所有缓存的音效线程
        if (soundCache != null) {
            for (MusicThread soundThread : soundCache.values()) {
                if (soundThread != null && soundThread.isAlive()) {
                    soundThread.stopMusic();
                    try {
                        soundThread.join(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
            soundCache.clear();
        }

        System.out.println("所有游戏线程和任务已停止");
    }

    /**
     * 处理游戏结束逻辑
     */
    protected void handleGameOver() {
        try {
            // 播放游戏结束音效
            playSoundEffect(GAMEOVER);

            // 停止背景音乐
            stopBackgroundMusic();
            stopBossMusic();

            // 停止所有游戏线程和任务
            stopAllGameThreads();

            // 创建结束菜单
            EndMenu endMenu = new EndMenu(scoreService, score, getDifficultyLevel());
            Main.cardPanel.add(endMenu.getMainPanel());
            Main.cardLayout.last(Main.cardPanel);

            System.out.println("Game Over! 所有进程和火力道具线程已关闭");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // 以下方法实现与你的Game类相同，只是改为protected
    protected void startBackgroundMusic() {
        if(soundEnable && backgroundMusic != null) {
            backgroundMusic.start();
            System.out.println("background music start");
        }
    }

    protected void stopBackgroundMusic() {
        if (backgroundMusic != null) {
            backgroundMusic.stopMusic();
            System.out.println("停止背景音乐");
        }
    }

    protected void startBossMusic() {
        if (soundEnable && !isBossMusicPlaying) {

            // 如果bossMusic已经存在且正在运行，先停止它
            if (bossMusic != null && bossMusic.isAlive()) {
                bossMusic.stopMusic();
                try {
                    bossMusic.join(100); // 等待线程结束
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }

            // 创建新的 MusicThread 实例
            bossMusic = new MusicThread(BOSSBGM);
            bossMusic.setLoop(true);
            bossMusic.setDaemon(true);
            bossMusic.start();

            isBossMusicPlaying = true;
            System.out.println("开始播放Boss音乐");
        }
    }

    protected void stopBossMusic() {
        if (bossMusic != null) {
            bossMusic.stopMusic();
            // 注意：这里不要将 bossMusic 设为 null，因为可能还需要知道它的状态
        }
        isBossMusicPlaying = false;
        System.out.println("停止Boss音乐");
    }

    protected void checkBossMusic() {
        // 如果有Boss敌机且Boss音乐没有播放，开始播放Boss音乐
        if (!bossEnemyAircrafts.isEmpty() && !isBossMusicPlaying) {
            startBossMusic();
        }
        // 如果没有Boss敌机但Boss音乐在播放，停止Boss音乐
        else if (bossEnemyAircrafts.isEmpty() && isBossMusicPlaying) {
            stopBossMusic();
        }
    }


    protected void playSoundEffect(String soundFile) {
        if (!soundEnable) return;

        soundEffectExecutor.execute(() -> {
            try {
                MusicThread soundThread = soundCache.get(soundFile);
                if (soundThread == null) {
                    // 懒加载未缓存的音效
                    soundThread = new MusicThread(soundFile);
                    soundCache.put(soundFile, soundThread);
                }

                // 如果音效正在播放，先停止再重新开始
                if (soundThread.isAlive()) {
                    soundThread.interrupt();
                    // 等待线程结束
                    try {
                        soundThread.join(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }

                // 重新开始播放
                soundThread = new MusicThread(soundFile); // 创建新的实例
                soundCache.put(soundFile, soundThread);   // 更新缓存
                soundThread.setDaemon(true);
                soundThread.start();

            } catch (Exception e) {
                System.err.println("播放音效失败: " + soundFile);
                // 从缓存中移除有问题的音效
                soundCache.remove(soundFile);
            }
        });
    }

    //***********************
    //      Action 各部分
    //***********************

    protected boolean timeCountAndNewCycleJudge() {
        cycleTime += enemyTimeInterval;
        if (cycleTime >= cycleDuration) {
            // 跨越到新的周期
            cycleTime %= cycleDuration;
            return true;
        } else {
            return false;
        }
    }

    protected boolean timeCountAndNewCycleJudgeForBossEnemy() {
        cycleTimeBoss += enemyTimeInterval;
        if (cycleTimeBoss >= cycleDuration) {
            // 跨越到新的周期
            cycleTimeBoss %= cycleDuration;
            return true;
        } else {
            return false;
        }
    }

    protected void shootAction() {
        // 英雄射击
        heroBullets.addAll(heroAircraft.shoot());
        playSoundEffect(BULLET);
    }

    protected void shootActionEnemy() {
        // enemy shoots
        for(int i = 0; i<eliteEnemyAircrafts.size(); i++)
        {
            enemyBullets.addAll(eliteEnemyAircrafts.get(i).shoot());
        }

    }

    protected void shootActionSuperEliteEnemy() {
        // enemy shoots
        for(int i = 0; i<superEliteEnemyAircrafts.size(); i++)
        {
            enemyBullets.addAll(superEliteEnemyAircrafts.get(i).shoot());
        }

    }


    protected void bulletsMoveAction() {
        for (BaseBullet bullet : heroBullets) {
            bullet.forward();
        }
        for (BaseBullet bullet : enemyBullets) {
            bullet.forward();
        }
    }

    protected void aircraftsMoveAction() {
        for (AbstractAircraft enemyAircraft : enemyAircrafts) {
            enemyAircraft.forward();
        }

        for (AbstractAircraft enemyEliteAircraft : eliteEnemyAircrafts) {
            enemyEliteAircraft.forward();
        }

        for (AbstractAircraft superEnemyEliteAircraft : superEliteEnemyAircrafts) {
            superEnemyEliteAircraft.forward();
        }

        for (AbstractAircraft bossEnemyAircraft : bossEnemyAircrafts) {
            bossEnemyAircraft.forward();
        }
    }

    protected void propsMoveAction() {
        for (AbstractFlyingObject prop : flyingProps) {
            prop.forward();
        }
    }

    /**
     * 碰撞检测：
     * 1. 敌机攻击英雄
     * 2. 英雄攻击/撞击敌机
     * 3. 英雄获得补给
     */
    protected void crashCheckAction() {
        try {
            // TODO 敌机子弹攻击英雄
            for (BaseBullet bullet : enemyBullets) {
                if (bullet.notValid()) {
                    continue;
                }
                if(heroAircraft.crash(bullet)) {
                    heroAircraft.decreaseHp(bullet.getPower());
                    bullet.vanish();
                }
            }

            // 英雄子弹攻击敌机
            for (BaseBullet bullet : heroBullets) {
                if (bullet.notValid()) {
                    continue;
                }
                for (AbstractAircraft enemyAircraft : enemyAircrafts) {
                    if (enemyAircraft.notValid()) {
                        // 已被其他子弹击毁的敌机，不再检测
                        // 避免多个子弹重复击毁同一敌机的判定
                        continue;
                    }
                    if (enemyAircraft.crash(bullet)) {
                        // 敌机撞击到英雄机子弹
                        // 敌机损失一定生命值
                        playSoundEffect(BULLETHIT);
                        enemyAircraft.decreaseHp(bullet.getPower());
                        bullet.vanish();
//                        if (enemyAircraft.notValid()) {
////                            score += 10;
//                        }
                    }
                    // 英雄机 与 敌机 相撞，均损毁
                    if (enemyAircraft.crash(heroAircraft) || heroAircraft.crash(enemyAircraft)) {
                        enemyAircraft.vanish();
                        heroAircraft.decreaseHp(Integer.MAX_VALUE);
                    }
                }

                for (AbstractAircraft eliteAircraft : eliteEnemyAircrafts) {
                    if (eliteAircraft.notValid()) {
                        // 已被其他子弹击毁的敌机，不再检测
                        // 避免多个子弹重复击毁同一敌机的判定
                        continue;
                    }
                    if (eliteAircraft.crash(bullet)) {
                        playSoundEffect(BULLETHIT);
                        eliteAircraft.decreaseHp(bullet.getPower());
                        bullet.vanish();
                    }
                    // 英雄机 与 精英敌机 相撞，均损毁
                    if (eliteAircraft.crash(heroAircraft) || heroAircraft.crash(eliteAircraft)) {
                        eliteAircraft.vanish();
                        heroAircraft.decreaseHp(Integer.MAX_VALUE);
                    }
                }

                // super elite enemy
                for (AbstractAircraft superEliteAircraft : superEliteEnemyAircrafts) {
                    if (superEliteAircraft.notValid()) {
                        // 已被其他子弹击毁的敌机，不再检测
                        // 避免多个子弹重复击毁同一敌机的判定
                        continue;
                    }
                    if (superEliteAircraft.crash(bullet)) {
                        playSoundEffect(BULLETHIT);
                        superEliteAircraft.decreaseHp(bullet.getPower());
                        bullet.vanish();
                    }

                    if (superEliteAircraft.crash(heroAircraft) || heroAircraft.crash(superEliteAircraft)) {
                        superEliteAircraft.vanish();
                        heroAircraft.decreaseHp(Integer.MAX_VALUE);
                    }
                }

                for (AbstractAircraft bossEnemyAircraft : bossEnemyAircrafts) {
                    if (bossEnemyAircraft.notValid()) {
                        // 已被其他子弹击毁的敌机，不再检测
                        // 避免多个子弹重复击毁同一敌机的判定
                        continue;
                    }
                    if (bossEnemyAircraft.crash(bullet)) {
                        playSoundEffect(BULLETHIT);
                        bossEnemyAircraft.decreaseHp(bullet.getPower());
                        bullet.vanish();
                        if(bossEnemyAircraft.notValid()) {
                            // Boss敌机：100%概率生成三个道具
                            List<FlyingProps> newProps = createPropsForBossEnemy(
                                    bossEnemyAircraft.getLocationX(),
                                    bossEnemyAircraft.getLocationY()
                            );
                            flyingProps.addAll(newProps);
                        }
                    }

                    if (bossEnemyAircraft.crash(heroAircraft) || heroAircraft.crash(bossEnemyAircraft)) {
                        bossEnemyAircraft.vanish();
                        heroAircraft.decreaseHp(Integer.MAX_VALUE);
                    }
                }
            }

            // Todo: 我方获得道具，道具生效
            for(FlyingProps prop : flyingProps) {
                if(prop.notValid()) {
                    continue;
                }

                if(heroAircraft.crash(prop)) {
                    playSoundEffect(GETSUPPLY);
                    switch (prop.getType()) {
                        case HEAL:
                            prop.getActivated(heroAircraft);
                            System.out.println("You have recovered 30 hp!");
                            break;
                        case FIRE:
                            activateFirePower();
                            System.out.println("FireSupply active");
                            break;
                        case BOMB:
                            for(Observer o : enemyBullets) {
                                ((BombSupplyProduct) prop).registerObserver(o);
                            }

                            for(Observer o : enemyAircrafts) {
                                ((BombSupplyProduct) prop).registerObserver(o);
                            }

                            for(Observer o : eliteEnemyAircrafts) {
                                ((BombSupplyProduct) prop).registerObserver(o);
                            }

                            for(Observer o : superEliteEnemyAircrafts) {
                                ((BombSupplyProduct) prop).registerObserver(o);
                            }

                            playSoundEffect(EXPLOSION);
                            prop.getActivated(heroAircraft);
                            System.out.println("BombSupply active");
                            break;
                        case SUPERFIRE:
                            activateSuperFirePower();
//                            prop.getActivated(heroAircraft);
                    }
                    prop.vanish();
                }
            }

            for (AbstractAircraft enemyAircraft : enemyAircrafts) {
                if (enemyAircraft.notValid()) {
                    score+=10;
                }
            }

            for (AbstractAircraft enemyAircraft : eliteEnemyAircrafts) {
                if (enemyAircraft.notValid()) {
                    score+=20;
                    List<FlyingProps> newProps = createPropsForEliteEnemy(
                            enemyAircraft.getLocationX(),
                            enemyAircraft.getLocationY()
                    );
                    flyingProps.addAll(newProps);
                }
            }

            for (AbstractAircraft enemyAircraft : superEliteEnemyAircrafts) {
                if (enemyAircraft.notValid()) {
                    score+=40;
                    List<FlyingProps> newProps = createPropsForSuperEliteEnemy(
                            enemyAircraft.getLocationX(),
                            enemyAircraft.getLocationY()
                    );
                    flyingProps.addAll(newProps);
                }
            }

            for (AbstractAircraft enemyAircraft : bossEnemyAircrafts) {
                if (enemyAircraft.notValid()) {
                    score+=200;
                }
            }


        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 后处理：
     * 1. 删除无效的子弹
     * 2. 删除无效的敌机
     * <p>
     * 无效的原因可能是撞击或者飞出边界
     */
    protected void postProcessAction() {
        enemyBullets.removeIf(AbstractFlyingObject::notValid);
        heroBullets.removeIf(AbstractFlyingObject::notValid);
        enemyAircrafts.removeIf(AbstractFlyingObject::notValid);
        eliteEnemyAircrafts.removeIf(AbstractFlyingObject::notValid);
        superEliteEnemyAircrafts.removeIf(AbstractFlyingObject::notValid);
        bossEnemyAircrafts.removeIf(AbstractFlyingObject::notValid);
        flyingProps.removeIf(AbstractFlyingObject::notValid);
    }

    /**
     * 重写paint方法
     */
    @Override
    public void paint(Graphics g) {
        super.paint(g);

        // 绘制背景,图片滚动
        g.drawImage(BACKGROUND_IMAGE, 0, this.backGroundTop - Main.WINDOW_HEIGHT, null);
        g.drawImage(BACKGROUND_IMAGE, 0, this.backGroundTop, null);
        this.backGroundTop += 1;
        if (this.backGroundTop == Main.WINDOW_HEIGHT) {
            this.backGroundTop = 0;
        }

        paintImageWithPositionRevised(g, enemyBullets);
        paintImageWithPositionRevised(g, heroBullets);
        paintImageWithPositionRevised(g, enemyAircrafts);
        paintImageWithPositionRevised(g, eliteEnemyAircrafts);
        paintImageWithPositionRevised(g, superEliteEnemyAircrafts);
        paintImageWithPositionRevised(g, bossEnemyAircrafts);
        paintImageWithPositionRevised(g, flyingProps);

        g.drawImage(ImageManager.HERO_IMAGE, heroAircraft.getLocationX() - ImageManager.HERO_IMAGE.getWidth() / 2,
                heroAircraft.getLocationY() - ImageManager.HERO_IMAGE.getHeight() / 2, null);

        paintScoreAndLife(g);
    }

    protected void paintImageWithPositionRevised(Graphics g, List<? extends AbstractFlyingObject> objects) {
        if (objects.size() == 0) {
            return;
        }

        for (AbstractFlyingObject object : objects) {
            BufferedImage image = object.getImage();
            assert image != null : objects.getClass().getName() + " has no image! ";
            g.drawImage(image, object.getLocationX() - image.getWidth() / 2,
                    object.getLocationY() - image.getHeight() / 2, null);
        }
    }

    protected void paintScoreAndLife(Graphics g) {
        int x = 10;
        int y = 25;
        g.setColor(new Color(16711680));
        g.setFont(new Font("SansSerif", Font.BOLD, 22));
        g.drawString("SCORE:" + this.score, x, y);
        y = y + 20;
        g.drawString("LIFE:" + this.heroAircraft.getHp(), x, y);
    }
}
