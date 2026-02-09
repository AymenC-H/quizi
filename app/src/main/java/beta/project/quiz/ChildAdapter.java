package beta.project.quiz;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying a list of children in a RecyclerView.
 */
public class ChildAdapter extends RecyclerView.Adapter<ChildAdapter.ChildViewHolder> {

    /**
     * Helper class to store the association between a child's name and their checkbox.
     * Used by the Activity to determine which children are selected for deletion.
     */
    public static class CheckBoxItem {
        public String childName;
        public CheckBox checkBox;

        public CheckBoxItem(String childName, CheckBox checkBox) {
            this.childName = childName;
            this.checkBox = checkBox;
        }
    }

    private List<Child> childList;
    // Note: This list accumulates items as onBindViewHolder is called.
    // Ideally, selection state should be managed in the data model or a separate selection tracker.
    public List<CheckBoxItem> checkBoxItems = new ArrayList<>();

    public ChildAdapter(List<Child> childList) {
        this.childList = childList;
    }

    @Override
    public ChildViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.child_line, parent, false);
        return new ChildViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ChildViewHolder holder, int position) {
        Child child = childList.get(position);

        // Tracking bound views (matches original logic)
        checkBoxItems.add(new CheckBoxItem(child.getName(), holder.checkBox));
        Log.i("ChildAdapter", "onBindViewHolder: " + checkBoxItems.size());

        holder.nameTextView.setText(child.getName());

        Date date = new Date(child.getDateAdded());
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String formattedDate = dateFormat.format(date);
        holder.dateTextView.setText(formattedDate);
    }

    @Override
    public int getItemCount() {
        return childList.size();
    }

    /**
     * ViewHolder for Child items.
     */
    static class ChildViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        TextView dateTextView;
        CheckBox checkBox;

        public ChildViewHolder(View itemView) {
            super(itemView);
            this.nameTextView = itemView.findViewById(R.id.name_field);
            this.dateTextView = itemView.findViewById(R.id.date_field);
            this.checkBox = itemView.findViewById(R.id.cbox);
        }
    }
}
