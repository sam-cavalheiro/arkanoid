package com.samcosta.arkanoid;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Timer;
import java.util.TimerTask;

public class RankingActivity extends AppCompatActivity {
    private static final int RANKING_MAX_SIZE = 10;
    private static final long REFRESH_RANKING_INTERVAL_MILLIS = 2000;

    private MyAdapter myAdapter;

    private DatabaseReference usersRef;
    private DatabaseReference globalRankingRef;
    private ArrayList<PlayerScore> scores = new ArrayList<>(RANKING_MAX_SIZE);
    private ArrayList<PlayerScore> toSortScores = new ArrayList<>();
    private ArrayList<PlayerScore> toReplaceScores = new ArrayList<>();
    private HashMap<String, String> uidNamesHashMap = new HashMap<>();
    //private ArrayList<String> waitingToBeNamedUids = new ArrayList<>();

    private int score;
    private boolean refreshRankingFlag;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ranking);

        RecyclerView recyclerView = findViewById(R.id.rankingRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        myAdapter = new MyAdapter(scores);
        recyclerView.setAdapter(myAdapter);

        //ActivityRankingBinding binding = setContentView(R.layout.activity_ranking);

        score = getIntent().getIntExtra("score", -1);

        DatabaseReference firebaseRef = FirebaseDatabase.getInstance().getReference();
        globalRankingRef = firebaseRef.child("globalRanking");
        usersRef = firebaseRef.child("users");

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
                tryTriggerRefreshRankingTimer();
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
                        tryTriggerRefreshRankingTimer();
                        return;
                    }
                }

                toSortScores.add(changedPs);
                tryTriggerRefreshRankingTimer();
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

    private void tryTriggerRefreshRankingTimer(){
        if (!refreshRankingFlag){
            refreshRankingFlag = true;

            /*sortScores();

            while (scores.size() > RANKING_MAX_SIZE)
                scores.remove(scores.size() - 1);

            giveNameToMissingPlayerNames();

            //TESTE
            for (int i = 0; i < scores.size(); i++){
                Log.d("Ranking",
                        (i + 1) + "º) " + scores.get(i).uid + " | " + scores.get(i).score + " pts");
            }

            myAdapter.notifyDataSetChanged();

            refreshRankingFlag = false;*/

            new Timer().schedule(new TimerTask() {
                @Override
                public void run() {
                    trySortScores(tryReplaceExistingScores());

                    while (scores.size() > RANKING_MAX_SIZE)
                        scores.remove(scores.size() - 1);

                    giveNameToMissingPlayerNames();

                    //TESTE
                    for (int i = 0; i < scores.size(); i++){
                        Log.d("Ranking",
                                (i + 1) + "º) " + scores.get(i).uid + " | " + scores.get(i).score + " pts");
                    }

                    //myAdapter.notifyDataSetChanged();

                    refreshRankingFlag = false;
                }
            }, REFRESH_RANKING_INTERVAL_MILLIS);
        }
    }

    // Retorna TRUE se conseguiu substituir pontuações já existentes
    private boolean tryReplaceExistingScores(){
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
            return true;
        }

        return false;
    }

    // Retorna TRUE se houve reordenação das pontuações
    private boolean trySortScores(boolean ignoreSizeCheck){
        if (!ignoreSizeCheck && scores.size() == RANKING_MAX_SIZE) {
            boolean canSort = false;

            for (PlayerScore ps : toSortScores) {
                if (ps.score > scores.get(RANKING_MAX_SIZE - 1).score) {
                    canSort = true;
                    break;
                }
            }

            if (!canSort) {
                toSortScores.clear();
                return false;
            }
        }

        sortScores();
        return true;
    }

    private void sortScores(){
        scores.addAll(toSortScores);
        toSortScores.clear();

        bubbleSortPlayerScores(scores, scores.size());
    }

    private void giveNameToMissingPlayerNames(){
        for (PlayerScore ps : scores){
            if (ps.name != null)
                continue;

            String _uid = ps.uid;

            if (uidNamesHashMap.containsKey(_uid)){
                String _name = uidNamesHashMap.get(_uid);

                if (_name != null) {
                    ps.name = _name;

                    int psIndex = scores.indexOf(ps);
                    if (psIndex != -1)
                        myAdapter.notifyItemChanged(psIndex);
                }
            }
            else{
                uidNamesHashMap.put(_uid, null);
                usersRef.child(_uid).child("name").get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
                    @RequiresApi(api = Build.VERSION_CODES.N)
                    @Override
                    public void onComplete(@NonNull Task<DataSnapshot> task) {
                        if (task.isSuccessful()){
                            String newName = task.getResult().getValue(String.class);
                            ps.name = newName;
                            uidNamesHashMap.replace(_uid, newName);

                            int psIndex = scores.indexOf(ps);
                            if (psIndex != -1)
                                myAdapter.notifyItemChanged(psIndex);
                        }
                        else{
                            uidNamesHashMap.remove(_uid);
                        }
                    }
                });
            }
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