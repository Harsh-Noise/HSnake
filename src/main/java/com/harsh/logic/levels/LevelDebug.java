/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change super license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit super template
 */
package com.harsh.logic.levels;

/**
 *
 * @author Harsh Noise
 */
public class LevelDebug extends Level {
    public LevelDebug(){
        super();
        musicData = pathToByteArray("audio/music/debug.ogg");
        length = 4000;
        bpm = 110;
        upb = 1;
        size = 16;
        bombRate = 2;
        carRate = 10000;
        burgerRate = 0.05;
        cherryRate = 0.1;
        liz = false;
        tad = false;
    }
    
    
}
