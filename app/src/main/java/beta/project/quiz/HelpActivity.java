package beta.project.quiz;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.text.HtmlCompat;

/**
 * Activity displaying help information and contact details.
 */
public class HelpActivity extends AppCompatActivity {

    private void navigateBack() {
        Intent intent = new Intent(HelpActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private TextView descriptionTextView;
    private TextView emailTextView;
    private TextView numberTextView;
    private LinearLayout phoneLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);

        descriptionTextView = findViewById(R.id.textView3);
        emailTextView = findViewById(R.id.emaili);
        numberTextView = findViewById(R.id.dial);
        phoneLayout = findViewById(R.id.number);
        Button backButton = findViewById(R.id.button3);

        descriptionTextView.setText(HtmlCompat.fromHtml("<b>Description</b>: <br>" +
                "QUIZI is a quiz maker app where you can make custom quiz for your children.<br>" +
                "First you create a local account," +
                "then you set the quiz for your child in 3 easy steps: <br>" +
                "1. Click on the \"manage\" button <br>" +
                "2. Set a question, image (optional) and the answers <br>" +
                "3. Create a quiz with the wanted questions <br>" +
                "After this, your children can pass a quiz via the \"play\" button without needing to sign in<br>" +
                "In the options menu, you can change the sound and notification settings.<br>" +
                "If you ticked the notification option, you get a notification when your child passes a quiz.<br>" +
                "Then you would manage the children list and their scores by selecting which one to view.<br><br>" +
                "<b style=\"color=red;\">SAVE YOUR PASSWORD!!</b><br><br>" +
                "Forgetting it means losing the ability to manage the database<br>" +
                "In this case, you would clear the app data to start from scratch. <br>" +
                "For any issues or questions, you can contact the developer <br>", HtmlCompat.FROM_HTML_MODE_LEGACY));

        backButton.setOnClickListener(v -> navigateBack());

        phoneLayout.setOnClickListener(v -> {
            String data = "tel:" + numberTextView.getText().toString();
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse(data));
            startActivity(intent);
        });

        emailTextView.setOnClickListener(v -> {
            String data = "mailto:";
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setDataAndType(Uri.parse(data), "text/plain");
            intent.putExtra(Intent.EXTRA_EMAIL, new String[]{emailTextView.getText().toString()});
            intent.putExtra(Intent.EXTRA_SUBJECT, "How to use QUIZI... ?");
            try {
                startActivity(Intent.createChooser(intent, "Send email..."));
            } catch (Exception e) {
                Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        navigateBack();
    }
}
