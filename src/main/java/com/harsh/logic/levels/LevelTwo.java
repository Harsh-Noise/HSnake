package com.harsh.logic.levels;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


/**
 *
 * @author Harsh Noise
 */
public class LevelTwo extends Level {
    public LevelTwo(){
        super();
        title = "Freeday";
        musicData = pathToByteArray("audio/music/level2.ogg");
        length = 119257.455;
        isDefault = 3;
        bpm = 163;
        upb = 2;
        size = 16;
        bombRate = 3;
        carRate = 16;
        burgerRate = 0.05;
        cherryRate = 0.1;
        liz = false;
        tad = false;
    }
}
