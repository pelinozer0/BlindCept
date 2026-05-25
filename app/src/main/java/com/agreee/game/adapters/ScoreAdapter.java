package com.agreee.game.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import com.agreee.game.R;
import com.agreee.game.models.Score;
import java.util.List;

public class ScoreAdapter extends BaseAdapter {
    private Context context;
    private List<Score> scores;

    public ScoreAdapter(Context context, List<Score> scores) {
        this.context = context;
        this.scores = scores;
    }

    public void updateScores(List<Score> newScores) {
        this.scores = newScores;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() { return scores.size(); }

    @Override
    public Score getItem(int position) { return scores.get(position); }

    @Override
    public long getItemId(int position) { return scores.get(position).getId(); }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_score, parent, false);
        }

        Score score = getItem(position);

        TextView tvRank = convertView.findViewById(R.id.tvRank);
        TextView tvUsername = convertView.findViewById(R.id.tvUsername);
        TextView tvTime = convertView.findViewById(R.id.tvTime);
        TextView tvLevel = convertView.findViewById(R.id.tvLevel);
        TextView tvDate = convertView.findViewById(R.id.tvDate);

        int rank = position + 1;
        tvRank.setText("#" + rank);

        // Color rank for top 3
        if (rank == 1) tvRank.setTextColor(context.getResources().getColor(R.color.gold));
        else if (rank == 2) tvRank.setTextColor(context.getResources().getColor(R.color.silver));
        else if (rank == 3) tvRank.setTextColor(context.getResources().getColor(R.color.bronze));
        else tvRank.setTextColor(context.getResources().getColor(R.color.text_dark));

        tvUsername.setText(score.getUsername());
        tvTime.setText(score.getTotalTime() + " sn");
        tvLevel.setText(score.isCompleted() ? "✅ 12/12" : "Madde " + score.getMaxLevel() + "/12");
        tvDate.setText(score.getPlayedAt() != null ? score.getPlayedAt().substring(0, 10) : "");

        return convertView;
    }
}
