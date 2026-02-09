package beta.project.quiz;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import java.util.Random;

/**
 * Main Entry point of the application.
 * Handles user login, sign up, and navigation to different sections (Play, Manage Questions, Manage Quizzes, Manage Children, View Scores).
 */
public class MainActivity extends AppCompatActivity {

    public static final String CHANNEL_ID = "Evaluation channel";
    public static final int NOTIFICATION_ID = 1;

    private SharedPreferences sharedPreferences;

    private Button startButton;
    private Button playButton;
    private Button helpButton;
    private Button optionsButton;
    private EditText nameEditText;
    private EditText passwordEditText;
    private EditText passwordConfirmEditText;
    private RadioButton manageQuestionsRadio;
    private RadioButton manageQuizzesRadio;
    private RadioButton manageChildrenRadio;
    private RadioButton viewScoresRadio;
    private LinearLayout adminPanelLayout;

    private void animateButtonDown(Button button, Intent intentToStart) {
        ObjectAnimator elevationDown = ObjectAnimator.ofFloat(button, "elevation", 0f);
        elevationDown.setDuration(200);
        elevationDown.setInterpolator(new AccelerateDecelerateInterpolator());
        elevationDown.start();

        ObjectAnimator scaleDownX = ObjectAnimator.ofFloat(button, "scaleX", 1f);
        ObjectAnimator scaleDownY = ObjectAnimator.ofFloat(button, "scaleY", 1f);
        scaleDownX.setDuration(200);
        scaleDownY.setDuration(200);
        scaleDownX.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleDownY.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleDownX.start();
        scaleDownY.start();

        if (intentToStart != null) {
            scaleDownY.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    super.onAnimationEnd(animation);
                    startActivity(intentToStart);
                    animateButtonUp(button);
                }
            });
        }
    }

    private void animateButtonUp(Button button) {
        ObjectAnimator elevationUp = ObjectAnimator.ofFloat(button, "elevation", 25f);

        ObjectAnimator scaleUpX = ObjectAnimator.ofFloat(button, "scaleX", 1.1f);
        ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(button, "scaleY", 1.1f);
        scaleUpX.setDuration(200);
        scaleUpY.setDuration(200);
        elevationUp.setDuration(200);
        elevationUp.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleUpX.setInterpolator(new AccelerateDecelerateInterpolator());
        scaleUpY.setInterpolator(new AccelerateDecelerateInterpolator());
        elevationUp.start();
        scaleUpX.start();
        scaleUpY.start();
    }

    private boolean verifyPassword(String pass) {
        if (pass.length() < 8) return false;
        int complexityCount = 0;
        for (int i = 0; i < pass.length(); i++) {
            if (Character.isDigit(pass.charAt(i))) complexityCount++;
            if (Character.isUpperCase(pass.charAt(i))) complexityCount++;
            if (complexityCount >= 2) return true;
        }
        return false;
    }

    private int encrypt(String password, int key) {
        // Keeping original encryption logic to maintain compatibility with existing data
        if (password.isEmpty()) return 0;
        int len = password.length() - 1;
        int nb = password.charAt(len - 1);
        int sum = 0;
        int i;
        for (i = 0; i <= len; i++) sum += password.charAt(i);
        sum *= sum;
        for (i = 0; i < len; i++) nb += (int) (key * (Math.sqrt(password.charAt(i + 1))) - sum);
        return Math.abs(nb);
    }

    public void playClickSound() {
        if (sharedPreferences.getBoolean("soundOn", false)) {
            try {
                final MediaPlayer mediaPlayer = MediaPlayer.create(this, R.raw.button_click);
                if (mediaPlayer != null) {
                    mediaPlayer.seekTo(30);
                    mediaPlayer.start();
                    mediaPlayer.setOnCompletionListener(MediaPlayer::release);
                }
            } catch (Exception e) {
                Log.i("audio", "audio " + e.getMessage());
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        this.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(R.layout.activity_main);

        startButton = findViewById(R.id.start_btn);
        playButton = findViewById(R.id.play_btn);
        helpButton = findViewById(R.id.help_btn);
        optionsButton = findViewById(R.id.option_btn);
        nameEditText = findViewById(R.id.name);
        passwordEditText = findViewById(R.id.pass);
        passwordConfirmEditText = findViewById(R.id.passc);
        adminPanelLayout = findViewById(R.id.linearLayout6);

        manageQuestionsRadio = findViewById(R.id.choice1);
        manageQuizzesRadio = findViewById(R.id.choice2);
        manageChildrenRadio = findViewById(R.id.choice3);
        viewScoresRadio = findViewById(R.id.choice4);

        manageQuestionsRadio.setChecked(true);

        sharedPreferences = getSharedPreferences("myOptions", Context.MODE_PRIVATE);
        SharedPreferences loginData = getSharedPreferences("login_data", MODE_PRIVATE);

        optionsButton.setOnClickListener(v -> {
            boolean[] op = {sharedPreferences.getBoolean("soundOn", false), sharedPreferences.getBoolean("notifOn", false), false};
            Intent intent = new Intent(MainActivity.this, OptionsActivity.class);
            intent.putExtra("options", op);
            animateButtonDown(optionsButton, intent);
            playClickSound();
        });

        optionsButton.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    animateButtonDown(optionsButton, null);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    animateButtonUp(optionsButton);
                    break;
            }
            return false;
        });

        helpButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HelpActivity.class);
            playClickSound();
            animateButtonDown(helpButton, intent);
        });

        // Radio button logic
        manageQuestionsRadio.setOnClickListener(v -> {
            manageQuestionsRadio.setChecked(true);
            manageQuizzesRadio.setChecked(false);
            manageChildrenRadio.setChecked(false);
            viewScoresRadio.setChecked(false);
        });
        manageQuizzesRadio.setOnClickListener(v -> {
            manageQuestionsRadio.setChecked(false);
            manageQuizzesRadio.setChecked(true);
            manageChildrenRadio.setChecked(false);
            viewScoresRadio.setChecked(false);
        });
        manageChildrenRadio.setOnClickListener(v -> {
            manageQuestionsRadio.setChecked(false);
            manageQuizzesRadio.setChecked(false);
            manageChildrenRadio.setChecked(true);
            viewScoresRadio.setChecked(false);
        });
        viewScoresRadio.setOnClickListener(v -> {
            manageQuestionsRadio.setChecked(false);
            manageQuizzesRadio.setChecked(false);
            manageChildrenRadio.setChecked(false);
            viewScoresRadio.setChecked(true);
        });

        helpButton.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    animateButtonDown(helpButton, null);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    animateButtonUp(helpButton);
                    break;
            }
            return false;
        });

        if (!(loginData.getBoolean("inscrit", false))) {
            // Sign Up Mode
            startButton.setVisibility(View.GONE);
            startButton.setEnabled(false);
            adminPanelLayout.setVisibility(View.GONE);
            adminPanelLayout.setEnabled(false);
            playButton.setText("Sign Up");

            playButton.setOnClickListener(v -> {
                playClickSound();
                if (nameEditText.length() < 2) {
                    Toast.makeText(MainActivity.this, "Type a valid name", Toast.LENGTH_SHORT).show();
                } else if (!passwordEditText.getText().toString().equals(passwordConfirmEditText.getText().toString())) {
                    Toast.makeText(MainActivity.this, "Retype the password correctly", Toast.LENGTH_SHORT).show();
                } else if (!verifyPassword(passwordEditText.getText().toString())) {
                    Toast.makeText(MainActivity.this, "Password is weak", Toast.LENGTH_SHORT).show();
                } else {
                    SharedPreferences.Editor editor = loginData.edit();
                    editor.putBoolean("inscrit", true);
                    editor.putString("name", nameEditText.getText().toString());
                    Random rand = new Random();
                    int key = rand.nextInt(999);
                    editor.putInt("pwd", encrypt(passwordEditText.getText().toString(), key));
                    editor.putInt("key", key);
                    editor.apply();
                    Toast.makeText(this, "LOGIN stored!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(MainActivity.this, MainActivity.class);
                    finish();
                    startActivity(intent);
                }
            });
        } else {
            // Login/Admin Mode
            passwordConfirmEditText.setVisibility(View.GONE);
            passwordConfirmEditText.setEnabled(false);

            // Play Button just goes to QuizList (Child mode)
            playButton.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, QuizListActivity.class);
                startActivity(intent);
            });

            // Start Button handles Admin Login and navigation
            startButton.setOnClickListener(v -> {
                playClickSound();
                if (loginData.getBoolean("inscrit", false)) {
                    if (nameEditText.length() == 0 || passwordEditText.length() == 0)
                        Toast.makeText(MainActivity.this, "Type your name/password above!", Toast.LENGTH_SHORT).show();
                    else {
                        String storedName = loginData.getString("name", "");
                        int storedPwd = loginData.getInt("pwd", 0);
                        int storedKey = loginData.getInt("key", 0);
                        int encryptedInput = encrypt(passwordEditText.getText().toString(), storedKey);

                        if (nameEditText.getText().toString().equals(storedName) && encryptedInput == storedPwd) {
                            if (manageQuestionsRadio.isChecked()) {
                                Intent intent = new Intent(MainActivity.this, QuestionListActivity.class);
                                startActivity(intent);
                            } else if (manageQuizzesRadio.isChecked()) {
                                Intent intent = new Intent(MainActivity.this, QuizListActivity.class);
                                intent.putExtra("admin", true);
                                startActivity(intent);
                            } else if (manageChildrenRadio.isChecked()) {
                                Intent intent = new Intent(MainActivity.this, ManageChildrenActivity.class);
                                startActivity(intent);
                            } else {
                                Intent intent = new Intent(MainActivity.this, ScoreActivity.class);
                                startActivity(intent);
                            }
                        } else {
                            Toast.makeText(MainActivity.this, "Incorrect LOGIN!", Toast.LENGTH_SHORT).show();
                        }
                    }
                } else {
                     // Should not happen as we check 'inscrit' at start
                    finish();
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        startButton.startAnimation(fadeIn);
        playButton.startAnimation(fadeIn);
        optionsButton.setVisibility(View.GONE);
        helpButton.setVisibility(View.GONE);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            optionsButton.startAnimation(fadeIn);
            helpButton.startAnimation(fadeIn);
            optionsButton.setVisibility(View.VISIBLE);
            helpButton.setVisibility(View.VISIBLE);
        }, 500);

        adminPanelLayout.startAnimation(fadeIn);
        nameEditText.startAnimation(fadeIn);
        passwordEditText.startAnimation(fadeIn);
        passwordConfirmEditText.startAnimation(fadeIn);

        Intent data = getIntent();
        boolean[] ops = data.getBooleanArrayExtra("options");
        if (ops != null) {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("soundOn", ops[0]);
            editor.putBoolean("notifOn", ops[1]);
            editor.apply();
            Toast.makeText(this, "Preferences saved!", Toast.LENGTH_SHORT).show();
        }
    }
}
