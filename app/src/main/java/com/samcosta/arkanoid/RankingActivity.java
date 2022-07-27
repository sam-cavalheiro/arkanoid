package com.samcosta.arkanoid;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.Timer;
import java.util.TimerTask;

public class RankingActivity extends AppCompatActivity {
    private static final int RANKING_MAX_SIZE = 10;
    private static final long SORT_SCORES_INTERVAL_MILLIS = 2000;

    private RecyclerView.Adapter adapter;

    private DatabaseReference globalRankingRef;
    private ArrayList<PlayerScore> scores = new ArrayList<>(RANKING_MAX_SIZE);
    private ArrayList<PlayerScore> toSortScores = new ArrayList<>();
    private ArrayList<PlayerScore> toReplaceScores = new ArrayList<>();

    private int score;
    private boolean offlineRankSortTimerFlag;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //ActivityRankingBinding binding = setContentView(R.layout.activity_ranking);

        score = getIntent().getIntExtra("score", -1);

        globalRankingRef = FirebaseDatabase.getInstance().getReference().child("globalRanking");

        saveScore();
        loadRanking();

        // Atualizar texto com as informações
        //refreshText(scores);
    }

    private void saveScore(){
        if (score < 0)
            return;

        DatabaseReference uidRef = globalRankingRef.child(FirebaseAuth.getInstance()
                .getCurrentUser().getUid());

        uidRef.get().addOnCompleteListener(task -> {
            if (!task.isSuccessful() || score > task.getResult().getValue(Integer.class))
                uidRef.setValue(score);
        });
    }

    private void loadRanking(){
        Log.d("Teste", "loadRanking chamado");
        /*Query myTopPostsQuery = globalRankingRef.orderByValue();
        myTopPostsQuery.addChildEventListener(new ChildEventListener() {*/

        globalRankingRef.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                toSortScores.add(new PlayerScore(snapshot.getKey(), snapshot.getValue(Integer.class)));
                tryTriggerSortScoresTimer();
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                String _uid = snapshot.getKey();
                int _score = snapshot.getValue(Integer.class);

                for (PlayerScore ps : toSortScores){
                    if (ps.uid.equals(_uid)) {
                        ps.score = _score;
                        return;
                    }
                }

                PlayerScore changedPs = new PlayerScore(_uid, _score);

                for (PlayerScore ps : scores){
                    if (ps.uid.equals(_uid)) {
                        toReplaceScores.add(changedPs);
                        tryTriggerSortScoresTimer();
                        return;
                    }
                }

                toSortScores.add(changedPs);
                tryTriggerSortScoresTimer();
            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot snapshot) {

            }

            @Override
            public void onChildMoved(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    private void tryTriggerSortScoresTimer(){
        if (!offlineRankSortTimerFlag){
            offlineRankSortTimerFlag = true;

            new Timer().schedule(new TimerTask() {
                @Override
                public void run() {
                    sortScores();
                    offlineRankSortTimerFlag = false;
                }
            }, SORT_SCORES_INTERVAL_MILLIS);
        }
    }

    private void sortScores(){
        if (toReplaceScores.size() > 0) {
            for (PlayerScore ps1 : toReplaceScores){
                for (PlayerScore ps2 : scores){
                    if (ps1.uid.equals(ps2.uid)){
                        ps2.score = ps1.score;
                        break;
                    }
                }
            }

            toReplaceScores.clear();
        }
        else if (scores.size() == RANKING_MAX_SIZE) {
            boolean canSort = false;

            for (PlayerScore ps : toSortScores) {
                if (ps.score > scores.get(RANKING_MAX_SIZE - 1).score) {
                    canSort = true;
                    break;
                }
            }

            if (!canSort) {
                toSortScores.clear();
                return;
            }
        }

        scores.addAll(toSortScores);
        toSortScores.clear();

        bubbleSortPlayerScores(scores, scores.size());

        while (scores.size() > RANKING_MAX_SIZE)
            scores.remove(scores.size() - 1);

        //TESTE
        for (int i = 0; i < scores.size(); i++){
            Log.d("Ranking",
                    (i + 1) + "º) " + scores.get(i).uid + " | " + scores.get(i).score + " pts");
        }
    }

    public void command_Okay(View v){
        finish();
    }

    /*private void refreshText(ArrayList<PlayerScore> playerScores){
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < Math.min(playerScores.size(), RANKING_MAX_SIZE); i++){
            PlayerScore ps = playerScores.get(i);
            stringBuilder.append(i + 1).append("º: ").append(ps.name).append(" - ").append(ps.score).append(" pontos\n");
        }

        ((TextView)findViewById(R.id.rankingTextView)).setText(stringBuilder.toString());
    }*/

    private void bubbleSortPlayerScores(ArrayList<PlayerScore> playerScores, int iterationLength){
        if (iterationLength < 1)
            return;

        /*for (int i = iterationLength - 1; i > 0; i--){
            PlayerScore current = playerScores.get(i);
            PlayerScore previous = playerScores.get(i - 1);

            if (current.score > previous.score){
                playerScores.set(i, previous);
                playerScores.set(i - 1, current);
            }
        }*/

        for (int i = 1; i < iterationLength; i++){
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