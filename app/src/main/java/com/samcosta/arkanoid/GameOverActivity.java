package com.samcosta.arkanoid;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class GameOverActivity extends AppCompatActivity {
    private static final String FILE_NAME = "player_name_cache";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_over);

        TextView scoreTextView = findViewById(R.id.gameOverScoreTextView);
        /*scoreTextView.setText(scoreTextView.getText() + String.valueOf(GameInfo.playerScore.score));

        if (GameInfo.playerScore.name == null) {
            if (!tryLoadPlayerNameCacheFile())
                GameInfo.playerScore.name = "Nome";
        }*/

        refreshTextView();
    }

    private void refreshTextView(){
        //((EditText)findViewById(R.id.playerNamePlainText)).setText(GameInfo.playerScore.name);
    }

    // Retorna TRUE se conseguiu carregar o arquivo
    private boolean tryLoadPlayerNameCacheFile(){
        FileInputStream fis = null;
        try {
            fis = openFileInput(FILE_NAME);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }

        if (fis == null)
            return false;

        InputStreamReader inputStreamReader = new InputStreamReader(fis, StandardCharsets.UTF_8);
        try (BufferedReader reader = new BufferedReader(inputStreamReader)) {
            String line = reader.readLine();
            /*if (line != null)
                GameInfo.playerScore.name = line;*/
        } catch (IOException e) {
            e.printStackTrace();
        }

        return true;
    }

    private void savePlayerNameCacheFile(String playerName){
        try (FileOutputStream fos = openFileOutput(FILE_NAME, Context.MODE_PRIVATE)) {
            fos.write(playerName.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void command_Okay(View v){
        String fieldPlayerName = ((EditText)findViewById(R.id.playerNamePlainText)).getText().toString();

        if (fieldPlayerName.isEmpty()) {
            Toast.makeText(this, "Por favor, preencha seu nome!", Toast.LENGTH_SHORT).show();
            return;
        }

        /*if (fieldPlayerName != GameInfo.playerScore.name)
            savePlayerNameCacheFile(fieldPlayerName);*/

        //GameInfo.playerScore.name = fieldPlayerName.replace(RankingActivity.FILE_VAR_KEY_VALUE_SEPARATOR, "?");

        Intent intent = new Intent(this, RankingActivity.class);
        startActivity(intent);
        finish();
    }
}