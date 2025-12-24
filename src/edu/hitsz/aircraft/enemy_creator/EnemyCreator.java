package edu.hitsz.aircraft.enemy_creator;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.strategy.AircraftShoot;

public abstract class EnemyCreator {

    protected abstract AbstractAircraft createNewEnemy(int hp, int speed);

    public EnemyCreator() {}
}
