package com.samcosta.arkanoid;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MyAdapter extends RecyclerView.Adapter<MyHolder> {
    private List<PlayerScore> scores;
    private RankingActivity rankingActivity;

    public MyAdapter(ArrayList<PlayerScore> scores, RankingActivity rankingActivity){
        this.scores = scores;
        this.rankingActivity = rankingActivity;
    }

    /*public void addUser(MyUser user){
        users.add(user);
        notifyItemInserted(getItemCount());
        //notifyDataSetChanged();
    }

    public void removeLastUser(){
        // Aqui funcionaria mesmo escolhendo um item específico, mas colocamos o último
        // para fins de testes rápidos
        int _index = getItemCount() - 1;
        users.remove(_index);
        notifyItemRemoved(_index);
        notifyItemRangeChanged(_index, getItemCount());
    }*/

    @NonNull
    @Override
    public MyHolder onCreateViewHolder(@NonNull ViewGroup parent, int i) {
        return new MyHolder(rankingActivity, LayoutInflater.from(parent.getContext())
                .inflate(R.layout.main_line_view, parent, false));
        /*return new LineHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.main_line_view, parent, false));*/
    }

    @Override
    public void onBindViewHolder(@NonNull MyHolder holder, int i) {
        holder.refresh(scores.get(i), i);
    }

    @Override
    public int getItemCount() {
        return scores != null ? scores.size() : 0;
    }
}
