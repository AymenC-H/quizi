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
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Activity to display and manage scores.
 */
public class ScoreActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RecyclerView recyclerView;
    private ScoreAdapter scoreAdapter;
    private ImageButton clearButton;
    private Drawable trashOutline;
    private Drawable trashSharp;

    private static final String TAG = "ScoreActivity";

    private void listScores() {
        try {
            dbHelper = new DatabaseHelper(this);
            List<Score> scores = dbHelper.getScore();
            scoreAdapter = new ScoreAdapter(scores);
            recyclerView.setAdapter(scoreAdapter);
            recyclerView.setLayoutManager(new LinearLayoutManager(ScoreActivity.this));
        } catch (Exception e) {
            Log.d(TAG, "listScores error: ", e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void navigateToMain() {
        Intent intent = new Intent(ScoreActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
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
        setContentView(R.layout.activity_score);

        clearButton = findViewById(R.id.clear_btn);
        recyclerView = findViewById(R.id.recycler_view1);

        listScores();

        clearButton.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Clear Score Table?");
            builder.setMessage("Are you sure you want to clear the score table?");
            builder.setPositiveButton("Yes", (dialog, which) -> {
                if (dbHelper == null) dbHelper = new DatabaseHelper(this);
                dbHelper.clearScore();
                Toast.makeText(this, "Score Table cleared", Toast.LENGTH_LONG).show();
                navigateToMain();
            });
            builder.setNegativeButton("No", (dialog, which) -> {});
            AlertDialog dialog = builder.create();
            dialog.show();
        });

        trashOutline = ContextCompat.getDrawable(this, R.drawable.trash_bin_outline);
        trashSharp = ContextCompat.getDrawable(this, R.drawable.trash_bin_sharp);

        clearButton.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    changeImageWithFade(clearButton, trashOutline, trashSharp);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    changeImageWithFade(clearButton, trashSharp, trashOutline);
                    break;
            }
            return false;
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        navigateToMain();
    }
}
