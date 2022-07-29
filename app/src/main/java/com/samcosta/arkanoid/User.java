package com.samcosta.arkanoid;

public class User {
    public String name;
    public String email;
    public UserScores scores = new UserScores();

    private class UserScores{
        public int score1, score2, score3;
    }

    public User(){}

    public User(String name, String email){
        this.name = name;
        this.email = email;
    }
}
