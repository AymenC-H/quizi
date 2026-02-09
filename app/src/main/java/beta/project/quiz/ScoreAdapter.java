package beta.project.quiz;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adapter for displaying a list of scores in a RecyclerView.
 */
public class ScoreAdapter extends RecyclerView.Adapter<ScoreAdapter.ScoreViewHolder> {

    private List<Score> scoreList;

    public ScoreAdapter(List<Score> scoreList) {
        this.scoreList = scoreList;
    }

    @Override
    public ScoreViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.score_line, parent, false);
        return new ScoreViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ScoreViewHolder holder, int position) {
        Score score = scoreList.get(position);
        holder.nameTextView.setText(score.getChildName());
        holder.passesTextView.setText(String.valueOf(score.getNumberOfPasses()));
        holder.averageTextView.setText(Math.round(score.getAverageValue() * 100) + "%");
    }

    @Override
    public int getItemCount() {
        return scoreList.size();
    }

    static class ScoreViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        TextView passesTextView;
        TextView averageTextView;

        public ScoreViewHolder(View itemView) {
            super(itemView);
            this.nameTextView = itemView.findViewById(R.id.name_field);
            this.passesTextView = itemView.findViewById(R.id.passes_field);
            this.averageTextView = itemView.findViewById(R.id.values_field);
        }
    }
}
