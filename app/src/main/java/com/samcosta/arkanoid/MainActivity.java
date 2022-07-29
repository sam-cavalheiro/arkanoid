package com.samcosta.arkanoid;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.google.firebase.database.FirebaseDatabase;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        FirebaseDatabase.getInstance().setPersistenceEnabled(false);
    }

    public void command_StartGame(View v){
        Intent intent = new Intent(this, GameActivity.class);
        startActivity(intent);
    }

    // TODO: Depois que o projeto estiver todo ok, releftir se faz sentido manter botão de ranking
    public void command_Ranking(View v){
        //GameInfo.playerScore.score = -1;

        Intent intent = new Intent(this, RankingActivity.class);
        startActivity(intent);
    }

    public void command_Account(View v){
        Intent intent = new Intent(this, AuthActivity.class);
        startActivity(intent);
    }
}