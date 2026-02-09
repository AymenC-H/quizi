package beta.project.quiz;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

/**
 * Activity where the user plays the quiz.
 * Displays questions, handles user answers, and manages the timer.
 */
public class PlayQuizActivity extends AppCompatActivity {

    private TextView questionTextView;
    private TextView pageIndicator;
    private TextView answer1TextView, answer2TextView, answer3TextView;
    private CheckBox checkBox1, checkBox2, checkBox3;
    private ImageView questionImageView;
    private LinearLayout timerLayout;
    private TextView timerTextView, maxTimerTextView;
    private Button rightButton, leftButton;

    private Intent intentData;
    private String[] questions;
    private String[] answers1, answers2, answers3;
    private String[] images;

    private int currentIndex;
    private int endTime;
    private long currentTime;
    private double[] questionScores;

    // userAnswers[questionIndex][answerIndex] -> true if checked
    private boolean[][] userAnswers;
    // correctAnswers[questionIndex][answerIndex] -> true if this option is a correct answer
    private boolean[][] correctAnswers;
    // totalCorrectOptions[questionIndex] -> number of correct options for that question
    private int[] totalCorrectOptions;

    private boolean isTimerRunning;
    private CountDownTimer countdownTimer;

    private void navigateToScore() {
        Intent intent = new Intent(PlayQuizActivity.this, ResultActivity.class);
        intent.putExtra("scores", questionScores);
        intent.putExtra("idqu", intentData.getIntExtra("idqu", 0));
        intent.putExtra("quiz_name", intentData.getStringExtra("quiz_name"));
        intent.putExtra("idc", intentData.getStringExtra("name"));
        intent.putExtra("time", (int) currentTime);
        startActivity(intent);
        finish();
    }

    private void displayQuestion(String[] data, boolean[] checks) {
        questionTextView.setText(data[0]);
        questionTextView.setSelected(true);

        answer1TextView.setText(data[1]);
        answer1TextView.setSelected(true);

        answer2TextView.setText(data[2]);
        answer2TextView.setSelected(true);

        answer3TextView.setText(data[3]);
        answer3TextView.setSelected(true);

        checkBox1.setChecked(checks[0]);
        checkBox2.setChecked(checks[1]);
        checkBox3.setChecked(checks[2]);

        if (data[4] != null && !data[4].isEmpty()) {
            Glide.with(this).load(data[4]).into(questionImageView);
        } else {
            Glide.with(this).load(R.drawable.no_image).into(questionImageView);
        }
    }

    boolean calculateScore(int index) {
        userAnswers[index][0] = checkBox1.isChecked();
        userAnswers[index][1] = checkBox2.isChecked();
        userAnswers[index][2] = checkBox3.isChecked();

        if (!userAnswers[index][0] && !userAnswers[index][1] && !userAnswers[index][2]) {
            Toast.makeText(PlayQuizActivity.this, "Please choose an answer", Toast.LENGTH_SHORT).show();
            return false;
        } else {
            boolean isIncorrectSelection = false;
            for (int j = 0; j < 3; j++) {
                // If user selected an option that is NOT a correct answer, then it's wrong.
                // Logic: if selected AND NOT correct -> wrong.
                if (userAnswers[index][j] && !correctAnswers[index][j]) {
                    isIncorrectSelection = true;
                    Log.d("PlayQuiz", "Incorrect selection at index: " + j);
                    break;
                }
            }

            if (!isIncorrectSelection) {
                questionScores[index] = 0;
                for (int j = 0; j < 3; j++) {
                    // Add partial score for each correct option selected.
                    // If user selected it AND it is correct -> add (1.0 / totalCorrectOptions).
                    // This way if there are 2 correct options, selecting both gives 1.0.
                    questionScores[index] += (userAnswers[index][j] == correctAnswers[index][j] && correctAnswers[index][j])
                            ? (1.0 / totalCorrectOptions[index]) : 0;
                    Log.d("PlayQuiz", "Score calc: " + questionScores[index] + ", inc: " + (1.0 / totalCorrectOptions[index]));
                }
            } else {
                questionScores[index] = 0; // Wrong answer selected means 0 score.
            }
            Log.d("PlayQuiz", "Total Correct Options: " + totalCorrectOptions[index] + ", Question Score: " + questionScores[index]);
        }
        return true;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_play_quiz);

        questionTextView = findViewById(R.id.question);
        pageIndicator = findViewById(R.id.pages);
        checkBox1 = findViewById(R.id.ans1);
        checkBox2 = findViewById(R.id.ans2);
        checkBox3 = findViewById(R.id.ans3);
        answer1TextView = findViewById(R.id.textView1);
        answer2TextView = findViewById(R.id.textView2);
        answer3TextView = findViewById(R.id.textView3);
        questionImageView = findViewById(R.id.imageView);
        timerLayout = findViewById(R.id.timeLL);
        timerTextView = findViewById(R.id.timer);
        maxTimerTextView = findViewById(R.id.maxtimer);
        rightButton = findViewById(R.id.right);
        leftButton = findViewById(R.id.left);

        intentData = getIntent();
        questions = intentData.getStringArrayExtra("questions");
        answers1 = intentData.getStringArrayExtra("answers1");
        answers2 = intentData.getStringArrayExtra("answers2");
        answers3 = intentData.getStringArrayExtra("answers3");
        images = intentData.getStringArrayExtra("images");

        pageIndicator.setText((currentIndex + 1) + "/" + questions.length);

        correctAnswers = new boolean[questions.length][3];
        for (int i = 0; i < questions.length; i++) {
            correctAnswers[i] = new boolean[3];
            // Answers are encoded as "1Text" or "0Text" where 1 is correct.
            correctAnswers[i][0] = answers1[i].charAt(0) == '1';
            correctAnswers[i][1] = answers2[i].charAt(0) == '1';
            correctAnswers[i][2] = answers3[i].charAt(0) == '1';
        }

        userAnswers = new boolean[questions.length][3];
        totalCorrectOptions = new int[questions.length];
        for (int i = 0; i < questions.length; i++) {
            userAnswers[i] = new boolean[3];
            totalCorrectOptions[i] = 0;
            for (int j = 0; j < 3; j++) {
                userAnswers[i][j] = false;
                totalCorrectOptions[i] += correctAnswers[i][j] ? 1 : 0;
            }
        }

        displayQuestion(new String[]{
                questions[currentIndex],
                answers1[currentIndex].substring(1),
                answers2[currentIndex].substring(1),
                answers3[currentIndex].substring(1),
                images[currentIndex]
        }, userAnswers[currentIndex]);

        if (questions.length == 1) {
            rightButton.setText("Finish");
        }
        leftButton.setText("Finish"); // Actually this means "Quit" or "Exit" for the first button, logic seems to be "Previous" if index > 0.
        // Wait, original logic:
        // lbtn.setText("Finish");
        // lbtn click -> if index == 0 toScore();
        // So left button at index 0 finishes the quiz (aborts?).

        questionScores = new double[questions.length];
        currentIndex = 0;

        rightButton.setOnClickListener(v -> {
            if (calculateScore(currentIndex)) {
                if (currentIndex == questions.length - 1) {
                    navigateToScore();
                } else {
                    currentIndex++;
                    displayQuestion(new String[]{
                            questions[currentIndex],
                            answers1[currentIndex].substring(1),
                            answers2[currentIndex].substring(1),
                            answers3[currentIndex].substring(1),
                            images[currentIndex]
                    }, userAnswers[currentIndex]);

                    checkBox1.setChecked(userAnswers[currentIndex][0]);
                    checkBox2.setChecked(userAnswers[currentIndex][1]);
                    checkBox3.setChecked(userAnswers[currentIndex][2]);

                    pageIndicator.setText((currentIndex + 1) + "/" + questions.length);

                    if (currentIndex == questions.length - 1) {
                        rightButton.setText("Finish");
                    }
                    leftButton.setText("Previous");
                }
            }
        });

        leftButton.setOnClickListener(v -> {
            if (calculateScore(currentIndex)) {
                if (currentIndex == 0) {
                    navigateToScore();
                } else {
                    // Save current state before going back?
                    // Original logic:
                    userAnswers[currentIndex][0] = checkBox1.isChecked();
                    userAnswers[currentIndex][1] = checkBox2.isChecked();
                    userAnswers[currentIndex][2] = checkBox3.isChecked();

                    currentIndex--;

                    checkBox1.setChecked(userAnswers[currentIndex][0]);
                    checkBox2.setChecked(userAnswers[currentIndex][1]);
                    checkBox3.setChecked(userAnswers[currentIndex][2]);

                    rightButton.setText("Next");
                    displayQuestion(new String[]{
                            questions[currentIndex],
                            answers1[currentIndex].substring(1),
                            answers2[currentIndex].substring(1),
                            answers3[currentIndex].substring(1),
                            images[currentIndex]
                    }, userAnswers[currentIndex]);

                    pageIndicator.setText((currentIndex + 1) + "/" + questions.length);

                    if (currentIndex == 0) {
                        leftButton.setText("Finish");
                    }
                }
            }
        });

        isTimerRunning = true;
    }

    @Override
    protected void onStart() {
        super.onStart();
        endTime = intentData.getIntExtra("time", 0);
        if (endTime == 0) {
            timerLayout.setVisibility(LinearLayout.GONE);
        } else {
            maxTimerTextView.setText(Integer.toString(endTime));
        }

        if (isTimerRunning) {
            startCountdown(endTime * 1000, 1000);
        }
    }

    private void startCountdown(int totalTimeInMillis, int countDownInterval) {
        isTimerRunning = false;
        countdownTimer = new CountDownTimer(totalTimeInMillis, countDownInterval) {
            @Override
            public void onTick(long millisUntilFinished) {
                currentTime = Math.abs(millisUntilFinished / 1000 - endTime);
                if (endTime != 0) {
                    timerTextView.setText(Integer.toString((int) currentTime));
                }
            }

            @Override
            public void onFinish() {
                navigateToScore();
            }
        };
        countdownTimer.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countdownTimer != null) {
            countdownTimer.cancel();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        navigateToScore();
    }
}
