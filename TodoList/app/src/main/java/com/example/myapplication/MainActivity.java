package com.example.myapplication;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements TaskAdapter.TaskListener {

    private static final String PREFS = "todo_prefs";
    private static final String KEY_TASKS = "tasks";

    RecyclerView taskList;
    View emptyState, fab, rootLayout;
    TextView greetingText, dateText, progressText, percentText;
    ProgressBar progressBar;

    ArrayList<Task> tasks = new ArrayList<>();
    TaskAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Light status bar icons on our dark background
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);

        rootLayout = findViewById(R.id.rootLayout);
        taskList = findViewById(R.id.taskList);
        emptyState = findViewById(R.id.emptyState);
        fab = findViewById(R.id.fab);
        greetingText = findViewById(R.id.greetingText);
        dateText = findViewById(R.id.dateText);
        progressText = findViewById(R.id.progressText);
        percentText = findViewById(R.id.percentText);
        progressBar = findViewById(R.id.progressBar);

        greetingText.setText(getGreeting());
        dateText.setText(new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(new Date()));

        loadTasks();

        adapter = new TaskAdapter(tasks, this);
        taskList.setLayoutManager(new LinearLayoutManager(this));
        taskList.setAdapter(adapter);

        fab.setOnClickListener(v -> showTaskSheet(-1));
        attachSwipeToDelete();
        refreshUi();
    }

    private String getGreeting() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) return "Good morning 👋";
        if (hour < 17) return "Good afternoon 👋";
        return "Good evening 👋";
    }

    // ADD or EDIT (position = -1 means add)
    private void showTaskSheet(final int position) {
        final boolean editing = position >= 0;
        final BottomSheetDialog dialog = new BottomSheetDialog(this);
        final View view = getLayoutInflater().inflate(R.layout.sheet_task, null);

        TextView title = view.findViewById(R.id.sheetTitle);
        final EditText input = view.findViewById(R.id.sheetInput);
        View save = view.findViewById(R.id.sheetSave);

        title.setText(editing ? "Edit task" : "New task");
        if (editing) {
            input.setText(tasks.get(position).text);
            input.setSelection(input.getText().length());
        }

        save.setOnClickListener(v -> {
            String text = input.getText().toString().trim();
            if (text.isEmpty()) {
                input.setError("Please type a task");
                return;
            }
            if (editing) {
                tasks.get(position).text = text;
                adapter.notifyItemChanged(position);
            } else {
                tasks.add(0, new Task(text, false));
                adapter.notifyItemInserted(0);
                taskList.scrollToPosition(0);
            }
            saveTasks();
            refreshUi();
            dialog.dismiss();
        });

        dialog.setContentView(view);
        // Make the sheet's own rounded background visible
        ((View) view.getParent()).setBackgroundColor(Color.TRANSPARENT);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        input.requestFocus();
        dialog.show();
    }

    @Override
    public void onEdit(int position) {
        showTaskSheet(position);
    }

    @Override
    public void onToggle(int position) {
        Task task = tasks.get(position);
        task.done = !task.done;
        adapter.notifyItemChanged(position);
        saveTasks();
        refreshUi();
    }

    // SWIPE to delete, with UNDO
    private void attachSwipeToDelete() {
        ItemTouchHelper.SimpleCallback callback =
                new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
                    @Override
                    public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh,
                                          @NonNull RecyclerView.ViewHolder target) {
                        return false;
                    }

                    @Override
                    public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int direction) {
                        final int pos = vh.getBindingAdapterPosition();
                        if (pos == RecyclerView.NO_POSITION) return;

                        final Task removed = tasks.remove(pos);
                        adapter.notifyItemRemoved(pos);
                        saveTasks();
                        refreshUi();

                        Snackbar.make(rootLayout, "Task deleted", Snackbar.LENGTH_LONG)
                                .setAnchorView(fab)
                                .setBackgroundTint(Color.parseColor("#1E2A41"))
                                .setTextColor(Color.WHITE)
                                .setActionTextColor(Color.parseColor("#5EEAD4"))
                                .setAction("UNDO", v -> {
                                    tasks.add(pos, removed);
                                    adapter.notifyItemInserted(pos);
                                    saveTasks();
                                    refreshUi();
                                })
                                .show();
                    }
                };
        new ItemTouchHelper(callback).attachToRecyclerView(taskList);
    }

    // Update empty state + progress card
    private void refreshUi() {
        emptyState.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);

        int total = tasks.size();
        int done = 0;
        for (Task t : tasks) if (t.done) done++;

        int percent = total == 0 ? 0 : (done * 100) / total;
        progressText.setText(done + " of " + total + (total == 1 ? " task done" : " tasks done"));
        percentText.setText(percent + "%");
        progressBar.setProgress(percent);
    }

    // SAVE to SharedPreferences
    private void saveTasks() {
        JSONArray array = new JSONArray();
        try {
            for (Task t : tasks) {
                JSONObject obj = new JSONObject();
                obj.put("text", t.text);
                obj.put("done", t.done);
                array.put(obj);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        prefs.edit().putString(KEY_TASKS, array.toString()).apply();
    }

    // LOAD from SharedPreferences (also reads the older plain-text format)
    private void loadTasks() {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String json = prefs.getString(KEY_TASKS, "[]");
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                Object item = array.get(i);
                if (item instanceof JSONObject) {
                    JSONObject obj = (JSONObject) item;
                    tasks.add(new Task(obj.getString("text"), obj.optBoolean("done", false)));
                } else {
                    tasks.add(new Task(String.valueOf(item), false));
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}