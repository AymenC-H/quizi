package beta.project.quiz;

import static beta.project.quiz.MainActivity.CHANNEL_ID;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

/**
 * Activity for configuring app options (sound, notifications).
 */
public class OptionsActivity extends AppCompatActivity {

    private boolean[] options;
    private Switch soundSwitch, notificationSwitch;
    private Button saveButton;
    private static final int NOTIFICATION_PERMISSION_REQUEST_CODE = 101;

    private void navigateBack(boolean saveChanges) {
        Intent intent = new Intent(OptionsActivity.this, MainActivity.class);
        if (saveChanges) {
            intent.putExtra("options", options);
        }
        startActivity(intent);
        finish();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {  // Android 13+
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notification permission is needed to notify the parent at the end of every quiz.", Toast.LENGTH_SHORT).show();
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_REQUEST_CODE);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == NOTIFICATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                CharSequence name = "Evaluation";
                String description = "Channel for showing score results at every quiz passed";
                int importance = NotificationManager.IMPORTANCE_DEFAULT;
                NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
                channel.setDescription(description);
                NotificationManager notificationManager = getSystemService(NotificationManager.class);
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_options);

        Intent data = getIntent();
        options = data.getBooleanArrayExtra("options");
        // Ensure options array is not null
        if (options == null) {
            options = new boolean[]{true, true}; // Default values
        }

        saveButton = findViewById(R.id.button);
        soundSwitch = findViewById(R.id.ck1);
        notificationSwitch = findViewById(R.id.ck2);

        soundSwitch.setChecked(options[0]);
        notificationSwitch.setChecked(options[1]);

        notificationSwitch.setOnClickListener(v -> {
            if (notificationSwitch.isChecked()) {
                requestNotificationPermission();
            }
        });

        saveButton.setOnClickListener(v -> {
            options[0] = soundSwitch.isChecked();
            options[1] = notificationSwitch.isChecked();
            navigateBack(true);
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        navigateBack(false);
    }
}
