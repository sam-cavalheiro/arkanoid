package com.samcosta.arkanoid;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    public void command_StartGame(View v){
        Intent intent = new Intent(this, GameActivity.class);
        startActivity(intent);
    }

    public void command_Ranking(View v){
        GameInfo.playerScore.score = -1;

        Intent intent = new Intent(this, RankingActivity.class);
        startActivity(intent);
    }
}