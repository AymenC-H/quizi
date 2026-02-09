package beta.project.quiz;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.TransitionDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * Activity to manage (list and delete) children.
 */
public class ManageChildrenActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RecyclerView recyclerView;
    private ChildAdapter childAdapter;
    private Button addButton;
    private ImageButton deleteButton;

    private Drawable trashOutline;
    private Drawable trashSharp;

    private void listChildren() {
        try {
            dbHelper = new DatabaseHelper(this);
            List<Child> children = dbHelper.getChildren();
            childAdapter = new ChildAdapter(children);
            recyclerView.setAdapter(childAdapter);
            recyclerView.setLayoutManager(new LinearLayoutManager(ManageChildrenActivity.this));
        } catch (Exception e) {
            Log.d("ManageChildren", "listChildren error: ", e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_children);

        addButton = findViewById(R.id.add_but);
        deleteButton = findViewById(R.id.del_but);
        recyclerView = findViewById(R.id.recycler_view1);

        listChildren();

        addButton.setOnClickListener(v -> {
            Intent intent = new Intent(ManageChildrenActivity.this, QuizListActivity.class);
            startActivity(intent);
        });

        deleteButton.setOnClickListener(v -> {
            try {
                List<String> childrenToDelete = new ArrayList<>();
                boolean atLeastOneSelected = false;

                for (ChildAdapter.CheckBoxItem item : childAdapter.checkBoxItems) {
                    if (item.checkBox.isChecked()) {
                        childrenToDelete.add(item.childName);
                        atLeastOneSelected = true;
                    }
                }

                if (atLeastOneSelected) {
                    dbHelper = new DatabaseHelper(this);
                    dbHelper.removeChild(childrenToDelete.toArray(new String[0]));
                    Toast.makeText(this, (childrenToDelete.size() == 1 ? "Child" : "Children") + " removed!", Toast.LENGTH_SHORT).show();
                    listChildren();
                } else {
                     Toast.makeText(this, "Select at least one child to remove", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Log.d("ManageChildren", "Delete error: " + e.getMessage());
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
            return false; // Consume the touch event
        });
    }

    private void changeImageWithFade(ImageButton image, Drawable drawable1, Drawable drawable2) {
        if (drawable1 != null && drawable2 != null) {
            Drawable[] layers = new Drawable[2];
            layers[0] = drawable1;
            layers[1] = drawable2;
            TransitionDrawable transition = new TransitionDrawable(layers);
            image.setImageDrawable(transition);
            transition.startTransition(100);
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
