/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change super license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit super template
 */
package com.harsh.logic.levels;

/**
 *
 * @author Harsh Noise
 */
public class LevelOne extends Level {
    public LevelOne(){
        super();
        title = "Monday Morning";
        musicData = pathToByteArray("audio/music/level1.ogg");
        length = 121833.875;
        isDefault = 2;
        bpm = 129;
        upb = 2;
        size = 16;
        bombRate = 2;
        carRate = 10000;
        burgerRate = 0.05;
        cherryRate = 0.1;
        liz = false;
        tad = false;
    }
}
