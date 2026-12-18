package com.harsh.logic.levels;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


/**
 *
 * @author Harsh Noise
 */
public class LevelFour extends Level {
    public LevelFour(){
        super();
        title = "Spaghetti Bowl";
        musicData = pathToByteArray("audio/music/level4.ogg");
        length = 119743.685;
        isDefault = 5;
        bpm = 160;
        upb = 2;
        size = 16;
        bombRate = 6;
        carRate = 4;
        burgerRate = 0.025;
        cherryRate = 0.1;
        liz = false;
        tad = false;
    }
}
