package beta.project.quiz;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying a list of quizzes in a RecyclerView.
 */
public class QuizAdapter extends RecyclerView.Adapter<QuizAdapter.QuizViewHolder> {

    /**
     * Helper class to store the association between a quiz name and its checkbox.
     */
    public static class CheckBoxItem {
        public String quizName;
        public CheckBox checkBox;

        public CheckBoxItem(String quizName, CheckBox checkBox) {
            this.quizName = quizName;
            this.checkBox = checkBox;
        }
    }

    private final List<Quiz> quizList;

    // Tracks checkboxes for bound views.
    // Note: This list grows as views are bound/rebound. Ideally should be managed differently.
    public List<CheckBoxItem> checkBoxItems = new ArrayList<>();

    public QuizAdapter(List<Quiz> quizList) {
        this.quizList = quizList;
        this.checkBoxItems.clear();
    }

    @Override
    public QuizViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.quizz_line, parent, false);
        return new QuizViewHolder(view);
    }

    @Override
    public void onBindViewHolder(QuizViewHolder holder, int position) {
        Quiz quiz = quizList.get(position);

        checkBoxItems.add(new CheckBoxItem(quiz.getName(), holder.checkBox));
        Log.i("QuizAdapter", "onBindViewHolder: " + checkBoxItems.size());

        holder.quizNameTextView.setText(quiz.getName());
        holder.questionCountTextView.setText(String.valueOf(quiz.getQuestionIds().length));
        holder.passCountTextView.setText(String.valueOf(quiz.getNumberOfPasses()));
    }

    @Override
    public int getItemCount() {
        return quizList.size();
    }

    static class QuizViewHolder extends RecyclerView.ViewHolder {
        TextView quizNameTextView;
        TextView questionCountTextView;
        TextView passCountTextView;
        CheckBox checkBox;

        public QuizViewHolder(View itemView) {
            super(itemView);
            this.quizNameTextView = itemView.findViewById(R.id.question);
            this.questionCountTextView = itemView.findViewById(R.id.nbquests);
            this.passCountTextView = itemView.findViewById(R.id.nbpass);
            this.checkBox = itemView.findViewById(R.id.checkBox3);
        }
    }
}
