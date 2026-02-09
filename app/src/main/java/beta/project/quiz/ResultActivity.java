package beta.project.quiz;

import static beta.project.quiz.MainActivity.CHANNEL_ID;
import static beta.project.quiz.MainActivity.NOTIFICATION_ID;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import java.util.Arrays;

/**
 * Activity to display the result of a quiz.
 * Calculates the score, saves it to the database, and optionally sends a notification.
 */
public class ResultActivity extends AppCompatActivity {

    private static final String TAG = "ResultActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        TextView resultMessageTextView = findViewById(R.id.textView2);
        TextView scoreTextView = findViewById(R.id.textView4);
        Button returnButton = findViewById(R.id.sub_btns);

        try {
            Intent data = getIntent();
            double[] scores = data.getDoubleArrayExtra("scores");

            double averageScore = 0;
            if (scores != null && scores.length > 0) {
                // Calculate average score manually to avoid stream issues if API level is low,
                // though Java 8 streams are supported on recent Android.
                double sum = 0;
                for (double s : scores) sum += s;
                averageScore = sum / scores.length;

                // Or use stream if preferred:
                // averageScore = Arrays.stream(scores).average().orElse(0);
                // Original used sum / length.
            }

            String childName = data.getStringExtra("idc");
            int quizId = data.getIntExtra("idqu", 0);
            int timeTaken = data.getIntExtra("time", 0);
            String quizName = data.getStringExtra("quiz_name");

            DatabaseHelper dbHelper = new DatabaseHelper(this);
            dbHelper.addScore(childName, quizId, averageScore, timeTaken);

            String scorePercentage = Math.round(averageScore * 100) + "%";
            scoreTextView.setText(scorePercentage);

            SharedPreferences sharedPreferences = getSharedPreferences("myOptions", Context.MODE_PRIVATE);
            boolean isNotificationEnabled = sharedPreferences.getBoolean("notifOn", false);
            boolean hasPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;

            if (isNotificationEnabled && hasPermission) {
                String truncatedName = (childName.length() > 16) ? childName.substring(0, 16) : childName;

                NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                        .setSmallIcon(R.drawable.logo)
                        .setContentTitle(truncatedName + " passed " + quizName)
                        .setContentText(childName + " has scored " + scorePercentage + " in " + quizName + " with a time of :" + timeTaken + "s")
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setAutoCancel(true);

                NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
                notificationManager.notify(NOTIFICATION_ID, builder.build());
                Log.d(TAG, "Notification sent");
            }

            String message;
            if (averageScore == 0) message = ":(";
            else if (averageScore <= 0.4) message = "GL next time " + childName + "!!";
            else if (averageScore < 0.6) message = childName + " at AVERAGE score";
            else if (averageScore < 0.8) message = "GOOD " + childName;
            else if (averageScore < 1.0) message = "WELL DONE " + childName;
            else if (averageScore == 1.0) message = "PERFECT";
            else message = "ERROR"; // Should not happen

            resultMessageTextView.setText(message);

        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: " + e.getMessage());
        }

        returnButton.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, QuizListActivity.class);
            startActivity(intent);
            finish();
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(ResultActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
