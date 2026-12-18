package com.harsh.logic.levels;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


/**
 *
 * @author Harsh Noise
 */
public class LevelFive extends Level {
    public LevelFive(){
        super();
        title = "Bumble";
        musicData = pathToByteArray("audio/music/level5.ogg");
        length = 128703.714;
        isDefault = 6;
        bpm = 179;
        upb = 1;
        size = 16;
        bombRate = 3;
        carRate = 16;
        burgerRate = 0.025;
        cherryRate = 0.1;
        liz = false;
        tad = true;
    }
}
