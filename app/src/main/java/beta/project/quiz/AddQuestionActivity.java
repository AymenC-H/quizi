package beta.project.quiz;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Activity for adding or updating a question.
 */
public class AddQuestionActivity extends AppCompatActivity {

    private boolean areAnswersNotDistinct(EditText[] editTexts) {
        for (int i = 0; i < editTexts.length; i++) {
            for (int j = i + 1; j < editTexts.length; j++) {
                if (editTexts[i].getText().toString().equals(editTexts[j].getText().toString()))
                    return true;
            }
        }
        return false;
    }

    private boolean isUpdateAction;
    private boolean isLast;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_question);

        Button actionButton = findViewById(R.id.button6);
        EditText questionEditText = findViewById(R.id.editText4);
        EditText answer1EditText = findViewById(R.id.editText5);
        EditText answer2EditText = findViewById(R.id.editText6);
        EditText answer3EditText = findViewById(R.id.editText7);
        EditText imageUrlEditText = findViewById(R.id.imageField);
        CheckBox checkBox1 = findViewById(R.id.checkBox3);
        CheckBox checkBox2 = findViewById(R.id.checkBox4);
        CheckBox checkBox3 = findViewById(R.id.checkBox5);

        Intent intent = getIntent();
        isUpdateAction = intent.getBooleanExtra("u_a", false);

        if (isUpdateAction) {
            actionButton.setText("Update");
            imageUrlEditText.setText(intent.getStringExtra("img"));
            questionEditText.setText(intent.getStringExtra("question"));

            String a1 = intent.getStringExtra("ans1");
            String a2 = intent.getStringExtra("ans2");
            String a3 = intent.getStringExtra("ans3");

            if (a1 != null && a1.length() > 0) {
                answer1EditText.setText(a1.substring(1));
                if (a1.charAt(0) == '1') checkBox1.setChecked(true);
            }
            if (a2 != null && a2.length() > 0) {
                answer2EditText.setText(a2.substring(1));
                if (a2.charAt(0) == '1') checkBox2.setChecked(true);
            }
            if (a3 != null && a3.length() > 0) {
                answer3EditText.setText(a3.substring(1));
                if (a3.charAt(0) == '1') checkBox3.setChecked(true);
            }
        }

        actionButton.setOnClickListener(v -> {
            if (questionEditText.getText().toString().isEmpty() ||
                answer1EditText.getText().toString().isEmpty() ||
                answer2EditText.getText().toString().isEmpty() ||
                answer3EditText.getText().toString().isEmpty()) {
                Toast.makeText(this, "Answers and question fields can't be empty!", Toast.LENGTH_LONG).show();
                return; // Added return to prevent execution
            }

            if (areAnswersNotDistinct(new EditText[]{answer1EditText, answer2EditText, answer3EditText})) {
                Toast.makeText(this, "Answers should be distinct!", Toast.LENGTH_LONG).show();
            } else if (!checkBox1.isChecked() && !checkBox2.isChecked() && !checkBox3.isChecked()) {
                Toast.makeText(this, "Choose at least one answer to be true!", Toast.LENGTH_LONG).show();
            } else {
                String a1 = (checkBox1.isChecked() ? "1" : "0") + answer1EditText.getText().toString();
                String a2 = (checkBox2.isChecked() ? "1" : "0") + answer2EditText.getText().toString();
                String a3 = (checkBox3.isChecked() ? "1" : "0") + answer3EditText.getText().toString();

                DatabaseHelper dbHelper = new DatabaseHelper(this);
                if (isUpdateAction) {
                    dbHelper.updateQuestion(questionEditText.getText().toString(), a1, a2, a3, intent.getIntExtra("id", -1), imageUrlEditText.getText().toString());
                    Toast.makeText(this, "Question updated!", Toast.LENGTH_SHORT).show();
                } else {
                    dbHelper.addQuestion(questionEditText.getText().toString(), a1, a2, a3, imageUrlEditText.getText().toString());
                    Toast.makeText(this, "Question added!", Toast.LENGTH_SHORT).show();
                    Intent newIntent = new Intent(AddQuestionActivity.this, QuestionListActivity.class);
                    newIntent.putExtra("u_a", isUpdateAction); // why pass isUpdateAction back? Logic from original code.
                    startActivity(newIntent);
                    finish();
                }

                isLast = intent.getBooleanExtra("isLast", false);
                if (isLast) {
                    Intent listIntent = new Intent(AddQuestionActivity.this, QuestionListActivity.class);
                    startActivity(listIntent);
                    finishAffinity();
                } else {
                    finish();
                }
            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(this, QuestionListActivity.class);
        startActivity(intent);
        finishAffinity();
    }
}
