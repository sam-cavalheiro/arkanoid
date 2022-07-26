package com.samcosta.arkanoid;


//import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public class GameActivity extends AppCompatActivity {

    private Game game;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(displayMetrics);

        GameInfo.screenWidth = displayMetrics.widthPixels;
        GameInfo.screenHeight = displayMetrics.heightPixels;

        getSupportActionBar().hide();

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE |
                        View.SYSTEM_UI_FLAG_FULLSCREEN |
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);

        game = new Game(this);

        setContentView(game);
    }

    @Override
    protected void onResume(){
        super.onResume();

        game.resume();
    }

    @Override
    protected void onStop(){
        super.onStop();

        game.stop();
    }

    @Override
    public void onBackPressed(){
        super.onBackPressed();
        game.quit();
    }
}