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
import android.widget.Toast;

import com.google.android.gms.tasks.OnCanceledListener;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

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
    //private ArrayList<PlayerScore> toSortScores = new ArrayList<>();
    //private ArrayList<PlayerScore> toReplaceScores = new ArrayList<>();
    private HashMap<String, String> uidNamesHashMap = new HashMap<>();
    //private ArrayList<String> waitingToBeNamedUids = new ArrayList<>();

    private int score;
    //private boolean refreshRankingFlag;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ranking);

        RecyclerView recyclerView = findViewById(R.id.rankingRecyclerView);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        //layoutManager.setReverseLayout(true);
        //layoutManager.setStackFromEnd(true);

        recyclerView.setLayoutManager(layoutManager);

        myAdapter = new MyAdapter(scores);
        recyclerView.setAdapter(myAdapter);

        //ActivityRankingBinding binding = setContentView(R.layout.activity_ranking);

        score = getIntent().getIntExtra("score", -1);

        DatabaseReference firebaseRef = FirebaseDatabase.getInstance().getReference();
        globalRankingRef = firebaseRef.child("globalRanking");
        usersRef = firebaseRef.child("users");

        globalRankingRef.keepSynced(false);

        saveScore();
        loadRanking();

        // Atualizar texto com as informações
        //refreshText(scores);
    }

    private void saveScore(){
        if (score < 0)
            return;

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        DatabaseReference uidRankRef = globalRankingRef.child(uid);

        /*DatabaseReference uidOnlineRef = FirebaseDatabase.getInstance().getReference().child("onlineUsers").child(uid);
        uidOnlineRef.get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DataSnapshot> task) {
                if (task.isSuccessful()){
                    if (task.getResult().getValue(String.class).equals("online")){
                        Log.d("Conexão", "Online");
                    }
                    else{
                        Log.d("Conexão", "Não autenticou");
                    }
                }
                else{
                    Log.d("Conexão", "Offline");
                }
            }
        });
        uidOnlineRef.onDisconnect().removeValue();*/

        // TODO: Tratar (depois) considerando top 3
        uidRankRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Object _value = task.getResult().getValue();
                if (_value == null || score > Integer.parseInt(_value.toString()))
                    uidRankRef.setValue(score);
            }
            else{
                Exception e = task.getException();
                if (e != null)
                    Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
        uidRankRef.get().addOnCanceledListener(new OnCanceledListener() {
            @Override
            public void onCanceled() {
                Log.d("Conexão", "Troca de ponto foi cancelada");
            }
        });
    }

    private void loadRanking(){
        /*Query myTopPostsQuery = globalRankingRef.orderByValue();
        myTopPostsQuery.addChildEventListener(new ChildEventListener() {*/

        globalRankingRef.orderByValue().limitToLast(RANKING_MAX_SIZE).addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                // Adicionar nova pontuação e ordenar se possível
                PlayerScore ps = new PlayerScore(snapshot.getKey(), snapshot.getValue(Integer.class));
                scores.add(0, ps);
                myAdapter.notifyDataSetChanged();
                tryRefreshPlayerScoreName(ps);
                //tryAddScoreAndRefresh(ps);
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                /*PlayerScore ps = new PlayerScore(snapshot.getKey(), snapshot.getValue(Integer.class));

                // Verificar se esta pontuação já existe no scores com base no uid
                for (PlayerScore ps1 : scores){
                    if (ps1.uid.equals(ps.uid)){
                        ps1.score = ps.score;
                        tryRefreshPlayerScoreName(ps1);
                        bubbleSortPlayerScores(scores, scores.size());
                        myAdapter.notifyDataSetChanged();
                        return;
                    }
                }

                // Se for uma pontuação que não esteja em scores
                tryAddScoreAndRefresh(ps);*/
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

    // Se for possível adicionar nova pontuação, fará uma atualização
    /*private void tryAddScoreAndRefresh(PlayerScore newPlayerScore){
        // Se houve ordenação e conseguiu adicionar pontuação
        if (tryAddScoreAndSortScores(newPlayerScore)) { // Tenta add nova pontuação e fazer ordenação
            tryRefreshPlayerScoreName(newPlayerScore); // Tenta atualizar o nome do jogador desta pontuação
            resizePlayerScoresToMax(); // Redimensiona scores para REFRESH_MAX_SIZE
            myAdapter.notifyDataSetChanged(); // Atualiza o RecyclerView
        }
    }*/

    // Retorna TRUE se houve adição e ordenação no scores
    /*private boolean tryAddScoreAndSortScores(PlayerScore newPlayerScore){
        if (scores.size() >= RANKING_MAX_SIZE){
            if (newPlayerScore.score <= scores.get(RANKING_MAX_SIZE - 1).score)
                return false;
        }

        scores.add(newPlayerScore);
        bubbleSortPlayerScores(scores, scores.size());
        return true;
    }*/

    private void tryRefreshPlayerScoreName(PlayerScore playerScore){
        if (playerScore.name != null)
            return;

        String _uid = playerScore.uid;

        if (uidNamesHashMap.containsKey(_uid)){
            String newName = uidNamesHashMap.get(_uid);
            if (newName != null)
                playerScore.name = newName;
        }
        else{
            uidNamesHashMap.put(_uid, null);

            usersRef.child(_uid).child("name").get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
                @RequiresApi(api = Build.VERSION_CODES.N)
                @Override
                public void onComplete(@NonNull Task<DataSnapshot> task) {
                    if (task.isSuccessful()){
                        String newName = task.getResult().getValue(String.class);
                        playerScore.name = newName;
                        uidNamesHashMap.replace(_uid, newName);

                        int psIndex = scores.indexOf(playerScore);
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

    public void command_Okay(View v){
        /*DatabaseReference connRef = FirebaseDatabase.getInstance().getReference(".info/connected");
        connRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.getValue(Boolean.class))
                    Log.d("Conexão", "Conectado");
                else
                    Log.d("Conexão", "Desconectado");
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d("Conexão", "Listener cancelado");
            }
        });*/
        finish();
    }

    /*private void resizePlayerScoresToMax(){
        while (scores.size() > RANKING_MAX_SIZE){
            scores.remove(scores.size() - 1);
        }
    }*/

    /*private void bubbleSortPlayerScores(ArrayList<PlayerScore> playerScores, int iterationLength){
        if (iterationLength < 1)
            return;

        for (int i = 1; i < iterationLength; i++){
            PlayerScore current = playerScores.get(i);
            PlayerScore previous = playerScores.get(i - 1);

            if (current.score > previous.score){
                playerScores.set(i, previous);
                playerScores.set(i - 1, current);
            }
        }

        bubbleSortPlayerScores(playerScores, iterationLength - 1);
    }*/
}