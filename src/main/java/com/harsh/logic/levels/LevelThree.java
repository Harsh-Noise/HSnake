package com.harsh.logic.levels;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


/**
 *
 * @author Harsh Noise
 */
public class LevelThree extends Level {
    public LevelThree(){
        super();
        title = "Midweek Monster";
        musicData = pathToByteArray("audio/music/level3.ogg");
        length = 113151.675;
        isDefault = 4;
        bpm = 195;
        upb = 1;
        size = 16;
        bombRate = 3;
        carRate = 10000;
        burgerRate = 0.025;
        cherryRate = 0.1;
        liz = true;
        tad = false;
    }
}
