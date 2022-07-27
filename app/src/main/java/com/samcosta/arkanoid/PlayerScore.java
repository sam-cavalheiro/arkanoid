package com.samcosta.arkanoid;

public class PlayerScore {
    public int score = -1;
    public String uid;
    //public String name;

    public PlayerScore(){}

    public PlayerScore(String uid, int score){
        this.uid = uid;
        this.score = score;
    }

    /*public PlayerScore(int score, String name){
        this.score = score;
        this.name = name;
    }*/
}
