/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.harsh.logic.levels;

/**
 *
 * @author christopher
 */
public class LevelPackage {
    String title;
    String nameOne;
    int scoreOne;
    String nameTwo;
    int scoreTwo;
    String nameThree;
    int scoreThree;
    double length;
    int position;

    public LevelPackage(String title, String nameOne, int scoreOne, String nameTwo, int scoreTwo, String nameThree, int scoreThree, double length, int position) {
        this.title = title;
        this.nameOne = nameOne;
        this.scoreOne = scoreOne;
        this.nameTwo = nameTwo;
        this.scoreTwo = scoreTwo;
        this.nameThree = nameThree;
        this.scoreThree = scoreThree;
        this.length = length;
        this.position = position;

    }
    
    public LevelPackage(LevelPackage levelPackage) {
        this.title = levelPackage.getTitle();
        this.nameOne = levelPackage.getNameOne();
        this.scoreOne = levelPackage.getScoreOne();
        this.nameTwo = levelPackage.getNameTwo();
        this.scoreTwo = levelPackage.getScoreTwo();
        this.nameThree = levelPackage.getNameThree();
        this.scoreThree = levelPackage.getScoreThree();
        this.length = levelPackage.getLength();
        this.position = levelPackage.getPosition();

    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getNameOne() {
        return nameOne;
    }

    public void setNameOne(String nameOne) {
        this.nameOne = nameOne;
    }

    public int getScoreOne() {
        return scoreOne;
    }

    public void setScoreOne(int scoreOne) {
        this.scoreOne = scoreOne;
    }

    public String getNameTwo() {
        return nameTwo;
    }

    public void setNameTwo(String nameTwo) {
        this.nameTwo = nameTwo;
    }

    public int getScoreTwo() {
        return scoreTwo;
    }

    public void setScoreTwo(int scoreTwo) {
        this.scoreTwo = scoreTwo;
    }

    public String getNameThree() {
        return nameThree;
    }

    public void setNameThree(String nameThree) {
        this.nameThree = nameThree;
    }

    public int getScoreThree() {
        return scoreThree;
    }

    public void setScoreThree(int scoreThree) {
        this.scoreThree = scoreThree;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public double getLength() {
        return length;
    }

    public void setLength(double length) {
        this.length = length;
    }
    
    
}
