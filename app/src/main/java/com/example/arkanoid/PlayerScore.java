package com.samcosta.arkanoid;

public class PlayerScore {
    public int score = -1;
    public String name;

    public PlayerScore(){}

    public PlayerScore(int score, String name){
        this.score = score;
        this.name = name;
    }
}
