package edu.hitsz.aircraft;

import edu.hitsz.strategy.AircraftShoot;

/* 采用双重线程检查锁的方式构建一个线程安全的可传递参数的类 */
/* 采用单例设计模式 */

public class HeroSingleton extends HeroAircraft {
    private static volatile HeroSingleton instance;
    
    private HeroSingleton(int locationX, int locationY, int speedX, int speedY, int hp)
    {
        super(locationX, locationY, speedX, speedY, hp);
    }

    public static HeroSingleton getInstance(int locationX, int locationY, int speedX, int speedY, int hp)
    {
         if (instance == null) {               // 第一次检查，避免每次都同步
            synchronized (HeroSingleton.class) {
                if (instance == null) {       // 第二次检查，真正创建
                    instance = new HeroSingleton(locationX, locationY, speedX, speedY, hp);
                }
            }
        }
        return instance;
    }
}
