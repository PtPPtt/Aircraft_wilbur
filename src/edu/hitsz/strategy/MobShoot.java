package edu.hitsz.strategy;

import java.util.LinkedList;
import java.util.List;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;

public class MobShoot implements AircraftShoot{
    public List<BaseBullet> shoot(AbstractAircraft craft){
        return new LinkedList<>();
    }
}
