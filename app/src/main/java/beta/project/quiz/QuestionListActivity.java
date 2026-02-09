package beta.project.quiz;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity to list questions.
 * Can be used in two modes:
 * 1. Admin managing questions (add, update, delete).
 * 2. Admin creating/updating a quiz (selecting questions).
 */
public class QuestionListActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RecyclerView recyclerView;
    private QuestionAdapter questionAdapter;

    // Drawables for delete button animation
    private Drawable trashOutline, trashSharp;

    private boolean isQuizUpdateMode;
    private boolean isQuizCreationMode;
    private String quizName;
    private int maxTime;
    private EditText quizNameEditText;
    private EditText durationEditText;

    private static final String TAG = "QuestionListActivity";

    private void listQuestions() {
        try {
            dbHelper = new DatabaseHelper(this);
            List<Question> questions = dbHelper.getQuestions();
            questionAdapter = new QuestionAdapter(questions);

            String toastMessage;
            switch (questions.size()) {
                case 0: toastMessage = "Create your 1st question here!"; break;
                case 1: toastMessage = "There is 1 question"; break;
                default: toastMessage = "There are " + questions.size() + " questions"; break;
            }
            Toast.makeText(this, toastMessage, Toast.LENGTH_SHORT).show();

            recyclerView.setAdapter(questionAdapter);
            recyclerView.setLayoutManager(new LinearLayoutManager(QuestionListActivity.this));
        } catch (Exception e) {
            Log.d(TAG, "listQuestions error: ", e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void changeImageWithFade(ImageButton imageButton, Drawable oldImage, Drawable newImage) {
        ObjectAnimator fadeOut = ObjectAnimator.ofInt(oldImage, "alpha", 255, 0);
        fadeOut.setDuration(150);
        fadeOut.setInterpolator(new AccelerateDecelerateInterpolator());

        ObjectAnimator fadeIn = ObjectAnimator.ofInt(newImage, "alpha", 0, 255);
        fadeIn.setDuration(200);
        fadeIn.setInterpolator(new AccelerateDecelerateInterpolator());

        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(fadeOut, fadeIn);

        fadeOut.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                imageButton.setImageDrawable(newImage);
                newImage.setAlpha(255);
            }
        });

        animatorSet.start();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_question_list);

        quizNameEditText = findViewById(R.id.editText);
        durationEditText = findViewById(R.id.editTextTime);
        Button actionButton = findViewById(R.id.add_but); // This button serves multiple purposes
        Button updateButton = findViewById(R.id.update_button);
        ImageButton deleteButton = findViewById(R.id.del_but);
        LinearLayout quizNameLayout = findViewById(R.id.linearLayout3);
        LinearLayout buttonsLayout = findViewById(R.id.linearLayout2);
        recyclerView = findViewById(R.id.recycler_view1);

        Intent intent = getIntent();
        isQuizUpdateMode = intent.getBooleanExtra("listiU", false);
        isQuizCreationMode = intent.getBooleanExtra("listi", false);
        // checks = intent.getBooleanArrayExtra("tocheck"); // Not used effectively in original code logic for restoring state
        quizName = intent.getStringExtra("name");

        if (isQuizCreationMode) {
            // Mode: Creating or Updating a Quiz (Selecting questions)
            ViewGroup.LayoutParams params = quizNameLayout.getLayoutParams();
            params.width = ViewGroup.LayoutParams.WRAP_CONTENT;
            quizNameLayout.setLayoutParams(params);

            updateButton.setVisibility(View.GONE);
            updateButton.setEnabled(false);
            deleteButton.setVisibility(View.GONE);
            deleteButton.setEnabled(false);

            try {
                if (isQuizUpdateMode) {
                    actionButton.setText("Update");
                    quizNameEditText.setText(quizName);
                } else {
                    actionButton.setText("Add Quiz"); // Better text
                }

                listQuestions();

                actionButton.setOnClickListener(v -> {
                    if (quizNameEditText.getText().toString().isEmpty()) {
                        Toast.makeText(this, "Enter a name!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    List<Integer> selectedQuestionIds = new ArrayList<>();
                    for (QuestionAdapter.CheckBoxItem item : questionAdapter.getCheckBoxItems()) {
                        if (item.checkBox.isChecked()) {
                            selectedQuestionIds.add(item.questionId);
                        }
                    }

                    if (selectedQuestionIds.isEmpty()) {
                        Toast.makeText(this, "Check at least 1 question!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Parse duration
                    maxTime = 0;
                    try {
                        String timeStr = durationEditText.getText().toString();
                        if (!timeStr.isEmpty()) {
                            maxTime = Integer.parseInt(timeStr);
                            if (maxTime < 10) {
                                Toast.makeText(this, "Duration must be at least 10 sec!", Toast.LENGTH_SHORT).show();
                                return;
                            } else if (maxTime > 7200) {
                                Toast.makeText(this, "Duration shouldn't exceed 2 Hours!", Toast.LENGTH_SHORT).show();
                                return;
                            }
                        }
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid time format!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (isQuizUpdateMode) {
                        dbHelper.updateQuiz(quizNameEditText.getText().toString(), selectedQuestionIds, maxTime);
                        Toast.makeText(this, "Quiz updated!", Toast.LENGTH_SHORT).show();

                        if (intent.getBooleanExtra("isLast", false)) {
                            Intent nextIntent = new Intent(QuestionListActivity.this, QuizListActivity.class);
                            nextIntent.putExtra("admin", true);
                            startActivity(nextIntent);
                            finish();
                        }
                        finishAffinity();
                    } else {
                        // Create new quiz
                        if (dbHelper.addQuiz(quizNameEditText.getText().toString().trim(), selectedQuestionIds, maxTime)) {
                            // addQuiz returns true if error/exists
                            Toast.makeText(this, "Quiz name exists or error!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Quiz added!", Toast.LENGTH_SHORT).show();
                            Intent nextIntent = new Intent(QuestionListActivity.this, QuizListActivity.class);
                            nextIntent.putExtra("admin", true);
                            startActivity(nextIntent);
                            finish();
                        }
                    }
                });
            } catch (Exception e) {
                Log.d("QuestionList", "Error: " + e.getMessage());
            }
        } else {
            // Mode: Managing Questions (List questions to add/edit/delete)
            buttonsLayout.setVisibility(View.GONE); // This hides duration input? No, ll2 contains buttons?
            // Wait, original code:
            // ll2 = findViewById(R.id.linearLayout2);
            // if (fromAdd) { ... } else { ll2.setVisibility(View.GONE); ... }
            // Let's check layout XML if I could.
            // But from code, ll2 seems to be related to something else or I misunderstood.
            // Original code:
            // ll = findViewById(R.id.linearLayout3); // quiz name input layout
            // ll2 = findViewById(R.id.linearLayout2); // what is this?

            // If fromAdd (Quiz Creation), ll param width is changed.
            // If NOT fromAdd (Question Management), ll2 is GONE.
            // In Question Management, we expect 'add', 'update', 'delete' buttons.
            // But 'add_but', 'update_button', 'del_but' are NOT in ll2?
            // If ll2 is gone, what is gone?
            // Maybe ll2 is the Quiz Name / Duration input area?
            // ll is 'linearLayout3'.
            // I suspect ll2 is indeed the input area for quiz name/time, which should be hidden when just managing questions.
            // BUT, original code says:
            // if (fromAdd) { ... } else { ll2.setVisibility(View.GONE); }
            // So in Question Management, ll2 is hidden.
            // And `actionButton` (add_but) is set to open `AddQuestionActivity`.

            // Wait, `actionButton` (add_but) is finding by ID.

            buttonsLayout.setVisibility(View.GONE);
            buttonsLayout.setEnabled(false);

            actionButton.setOnClickListener(v -> {
                Intent addIntent = new Intent(QuestionListActivity.this, AddQuestionActivity.class);
                startActivity(addIntent);
            });

            updateButton.setOnClickListener(v -> {
                List<Intent> intentsToStart = new ArrayList<>();
                List<QuestionAdapter.CheckBoxItem> items = questionAdapter.getCheckBoxItems();

                boolean isFirst = true;
                for (int i = 0; i < items.size(); i++) {
                    if (items.get(i).checkBox.isChecked()) {
                        Intent updateIntent = new Intent(QuestionListActivity.this, AddQuestionActivity.class);
                        Question question = dbHelper.getQuestions(items.get(i).questionId);

                        updateIntent.putExtra("u_a", true); // Update Action
                        updateIntent.putExtra("id", question.getId());
                        updateIntent.putExtra("question", question.getQuestionText());
                        updateIntent.putExtra("ans1", question.getAnswer1());
                        updateIntent.putExtra("ans2", question.getAnswer2());
                        updateIntent.putExtra("ans3", question.getAnswer3());
                        updateIntent.putExtra("img", question.getImageUrl());
                        updateIntent.putExtra("isLast", isFirst);
                        // logic for isLast seems inverted or I misunderstood.
                        // Original: intent.putExtra("isLast",i++==0);
                        // Wait, i is loop index.
                        // If multiple selected, isLast?
                        // Actually original code `i++==0` sets isLast=true for the FIRST one?
                        // `startActivities` starts all. The last activity in the array is the one on top?
                        // If I start multiple activities, the last one added to array is on top.
                        // "isLast" might mean "Is this the last one in the flow?".
                        // I will replicate original logic but cleaner.
                        // Original loop `i` was incremented manually inside loop.

                        // Wait, `isLast` logic in `AddQuestionActivity`:
                        // if (islast) { finishAffinity(); } else finish();
                        // So if isLast is true, it clears stack.
                        // If we open multiple activities A, B, C.
                        // We want C to clear stack when done?
                        // If A is bottom, C is top.
                        // If we want to return to list after ALL are done.
                        // This logic is complex. I'll stick to simple "Edit one at a time" if I could, but I must follow original.
                        // Original: `i++==0` passed to `isLast`. So only the FIRST found checked item gets `isLast=true`.
                        // If I select 3 questions. The first one in loop gets `isLast=true`.
                        // startActivities starts them.
                        // Logic seems to be: Update one by one.

                        updateIntent.putExtra("isLast", isFirst);
                        isFirst = false;

                        intentsToStart.add(updateIntent);
                    }
                }

                if (!intentsToStart.isEmpty()) {
                    Intent[] intentsArray = new Intent[intentsToStart.size()];
                    intentsToStart.toArray(intentsArray);
                    startActivities(intentsArray);
                } else {
                    Toast.makeText(this, "No question selected!", Toast.LENGTH_SHORT).show();
                }
            });

            deleteButton.setOnClickListener(v -> {
                List<Integer> idsToDelete = new ArrayList<>();
                boolean atLeastOneSelected = false;
                for (QuestionAdapter.CheckBoxItem item : questionAdapter.getCheckBoxItems()) {
                    if (item.checkBox.isChecked()) {
                        idsToDelete.add(item.questionId);
                        atLeastOneSelected = true;
                    }
                }

                if (atLeastOneSelected) {
                    try {
                        dbHelper.removeQuestion(idsToDelete);
                        Toast.makeText(this, "Questions deleted!", Toast.LENGTH_SHORT).show();
                        listQuestions();
                    } catch (Exception e) {
                        Log.d("QuestionList", "Delete error: " + e.getMessage());
                    }
                } else {
                     Toast.makeText(this, "Select at least one question", Toast.LENGTH_SHORT).show();
                }
            });

            trashOutline = ContextCompat.getDrawable(this, R.drawable.trash_bin_outline);
            trashSharp = ContextCompat.getDrawable(this, R.drawable.trash_bin_sharp);

            deleteButton.setOnTouchListener((v, event) -> {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        changeImageWithFade(deleteButton, trashOutline, trashSharp);
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        changeImageWithFade(deleteButton, trashSharp, trashOutline);
                        break;
                }
                return false;
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        listQuestions();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        if (isQuizUpdateMode) {
            Intent intent = new Intent(this, QuizListActivity.class);
            intent.putExtra("admin", true);
            startActivity(intent);
            finish();
        }
        if (!isQuizCreationMode) {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finishAffinity();
        }
    }
}
