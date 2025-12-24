package edu.hitsz.strategy;

import java.util.List;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;

public interface AircraftShoot {
    public abstract List<BaseBullet> shoot(AbstractAircraft craft);
}
