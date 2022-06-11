package com.example.arkanoid;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class RankingActivity extends AppCompatActivity {
    private static final String FILE_NAME = "save_game";
    public static final String FILE_VAR_KEY_VALUE_SEPARATOR = ":";
    private static final int RANKING_MAX_SIZE = 5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ranking);

        ArrayList<PlayerScore> scores = new ArrayList<>(RANKING_MAX_SIZE);

        // Tentando carregar arquivo
        loadRankingFile(scores);

        // Tentando salvar arquivo
        int cachedScore = GameInfo.playerScore.score;
        int _scoresSize = scores.size();

        // Se houve uma nova pontuação e esta pontuação é maior que qualquer uma já armazenada
        // ou não há alguma pontuação armazenada
        if (cachedScore >= 0 && (_scoresSize < RANKING_MAX_SIZE || cachedScore > scores.get(_scoresSize - 1).score)){
            // Adicionando nova pontuação
            scores.add(GameInfo.playerScore);

            // Organizando pontuações em ordem decrescente
            bubbleSortPlayerScores(scores, _scoresSize + 1);

            saveRankingFile(scores);
        }

        // Atualizar texto com as informações
        refreshText(scores);
    }

    public void command_Okay(View v){
        finish();
    }

    private void refreshText(ArrayList<PlayerScore> playerScores){
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < Math.min(playerScores.size(), RANKING_MAX_SIZE); i++){
            PlayerScore ps = playerScores.get(i);
            stringBuilder.append(i + 1).append("º: ").append(ps.name).append(" - ").append(ps.score).append(" pontos\n");
        }

        ((TextView)findViewById(R.id.rankingTextView)).setText(stringBuilder.toString());
    }

    private void loadRankingFile(ArrayList<PlayerScore> playerScores){
        FileInputStream fis = null;
        try {
            fis = openFileInput(FILE_NAME);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }

        if (fis == null)
            return;

        InputStreamReader inputStreamReader = new InputStreamReader(fis, StandardCharsets.UTF_8);
        //StringBuilder stringBuilder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(inputStreamReader)) {
            String line = reader.readLine();
            while (line != null) {
                String[] lineAtts = line.split(FILE_VAR_KEY_VALUE_SEPARATOR, 2);
                playerScores.add(new PlayerScore(Integer.parseInt(lineAtts[0]), lineAtts[1]));
                //stringBuilder.append(line).append('\n');
                line = reader.readLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveRankingFile(ArrayList<PlayerScore> playerScores){
        StringBuilder stringBuilder = new StringBuilder();
        String _separator = FILE_VAR_KEY_VALUE_SEPARATOR;

        for (int i = 0; i < Math.min(playerScores.size(), RANKING_MAX_SIZE); i++) {
            PlayerScore ps = playerScores.get(i);
            stringBuilder.append(ps.score).append(_separator).append(ps.name).append('\n');
        }

        try (FileOutputStream fos = openFileOutput(FILE_NAME, Context.MODE_PRIVATE)) {
            fos.write(stringBuilder.toString().getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void bubbleSortPlayerScores(ArrayList<PlayerScore> playerScores, int iterationLength){
        if (iterationLength < 1)
            return;

        for (int i = iterationLength - 1; i > 0; i--){
            PlayerScore current = playerScores.get(i);
            PlayerScore previous = playerScores.get(i - 1);

            if (current.score > previous.score){
                playerScores.set(i, previous);
                playerScores.set(i - 1, current);
            }
        }

        bubbleSortPlayerScores(playerScores, iterationLength - 1);
    }
}