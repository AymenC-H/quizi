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
 * Adapter for displaying a list of questions in a RecyclerView.
 */
public class QuestionAdapter extends RecyclerView.Adapter<QuestionAdapter.QuestionViewHolder> {

    /**
     * Helper class to store the association between a question ID and its checkbox.
     */
    public static class CheckBoxItem {
        public Integer questionId;
        public CheckBox checkBox;

        public CheckBoxItem(Integer questionId, CheckBox checkBox) {
            this.questionId = questionId;
            this.checkBox = checkBox;
        }
    }

    private List<Question> questionList;
    private List<CheckBoxItem> checkBoxItems;
    private static final String TAG = "QuestionAdapter";

    public QuestionAdapter(List<Question> questionList) {
        this.questionList = questionList;
        this.checkBoxItems = new ArrayList<>();
    }

    @Override
    public QuestionViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.question_line, parent, false);
        return new QuestionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(QuestionViewHolder holder, int position) {
        Question question = questionList.get(position);

        // Track the checkbox for this question
        checkBoxItems.add(new CheckBoxItem(question.getId(), holder.checkBox));
        Log.d(TAG, "Added checkbox for question ID: " + question.getId());

        holder.questionTextView.setText(question.getQuestionText());

        // Count correct (1) and incorrect (0) answers
        int correctCount = 0;
        int incorrectCount = 0;

        if (question.getAnswer1().charAt(0) == '0') incorrectCount++; else correctCount++;
        if (question.getAnswer2().charAt(0) == '0') incorrectCount++; else correctCount++;
        if (question.getAnswer3().charAt(0) == '0') incorrectCount++; else correctCount++;

        holder.answersTextView.setText(correctCount + "|" + incorrectCount);
    }

    public List<CheckBoxItem> getCheckBoxItems() {
        Log.d(TAG, "getCheckBoxItems: " + checkBoxItems.size());
        return checkBoxItems;
    }

    @Override
    public int getItemCount() {
        return questionList.size();
    }

    static class QuestionViewHolder extends RecyclerView.ViewHolder {
        TextView questionTextView;
        TextView answersTextView;
        CheckBox checkBox;

        public QuestionViewHolder(View itemView) {
            super(itemView);
            this.questionTextView = itemView.findViewById(R.id.question);
            this.questionTextView.setSelected(true);
            this.answersTextView = itemView.findViewById(R.id.r_or_f);
            this.checkBox = itemView.findViewById(R.id.cbox);
        }
    }
}
