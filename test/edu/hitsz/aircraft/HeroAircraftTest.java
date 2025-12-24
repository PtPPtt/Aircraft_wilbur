package edu.hitsz.aircraft;


import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeroAircraftTest{
    private HeroAircraft heroTest = new HeroAircraft(10,0,0,0,90);

    @Test
    @DisplayName("test for increaseHp")
    void increaseHp() {
        int hpFinal = 100;
        heroTest.increaseHp(20);
        int hpTest = heroTest.getHp();

        assertEquals(hpFinal, hpTest);
    }

    @Test
    @DisplayName("test for decreaseHp")
    void decreaseHp() {
        int hpOrigin = heroTest.getHp();
        int hpFinal = hpOrigin-20;
        heroTest.decreaseHp(20);
        int hpTest = heroTest.getHp();

        assertEquals(hpFinal, hpTest);
    }

    @Test
    @DisplayName("test for getLocationX and getLocationY")
    void getLocationXY() {
        int answerLocationX = 10;
        int answerLocationY = 20;
        heroTest.setLocation(answerLocationX, answerLocationY);
        int testLocationX = heroTest.getLocationX();
        int testLocationY = heroTest.getLocationY();

        assertEquals(answerLocationX, testLocationX);
        assertEquals(answerLocationY, testLocationY);
    }

}