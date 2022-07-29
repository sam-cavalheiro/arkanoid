package com.samcosta.arkanoid;

import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class MyHolder extends RecyclerView.ViewHolder {

    private PlayerScore score;
    private Button button;
    private static final String NO_NAME = "(Sem Nome)";

    public MyHolder(RankingActivity rankingActivity, @NonNull View itemView) {
        super(itemView);
        button = itemView.findViewById(R.id.userListButton);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rankingActivity.command_ViewUserPersonalScores(score);
            }
        });
    }

    public void refresh(PlayerScore newScore, int position){
        String _name;
        score = newScore;

        if (newScore.name == null){
            _name = NO_NAME;
        }
        else{
            _name = newScore.name;
        }

        button.setText((position + 1) + ") " + _name + " | " + newScore.score + " pts");
    }
}
