package com.example.arkanoid;


//import android.support.v7.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public class GameActivity extends AppCompatActivity {

    Game1 game1;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE |
                        View.SYSTEM_UI_FLAG_FULLSCREEN |
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);

        game1 = new Game1(this);

        setContentView(game1);
    }

    /*public void gameOver(){
        game1.quit();

        Intent intent = new Intent(this, RankingActivity.class);
        startActivity(intent);
        finish();
    }*/

    @Override
    protected void onResume(){
        super.onResume();

        game1.resume();
    }

    @Override
    protected void onStop(){
        super.onStop();

        game1.stop();
    }

    @Override
    public void onBackPressed(){
        super.onBackPressed();
        game1.quit();
    }
}