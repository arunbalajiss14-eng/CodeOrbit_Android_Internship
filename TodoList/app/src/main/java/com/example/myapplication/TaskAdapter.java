package com.example.myapplication;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskHolder> {

    public interface TaskListener {
        void onToggle(int position);
        void onEdit(int position);
    }

    private final ArrayList<Task> tasks;
    private final TaskListener listener;

    public TaskAdapter(ArrayList<Task> tasks, TaskListener listener) {
        this.tasks = tasks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskHolder holder, int position) {
        Task task = tasks.get(position);
        holder.taskText.setText(task.text);

        if (task.done) {
            holder.checkBtn.setBackgroundResource(R.drawable.bg_check_on);
            holder.checkBtn.setText("✓");
            holder.taskText.setTextColor(0xFF6B7A96);
            holder.taskText.setPaintFlags(holder.taskText.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.checkBtn.setBackgroundResource(R.drawable.bg_check_off);
            holder.checkBtn.setText("");
            holder.taskText.setTextColor(0xFFFFFFFF);
            holder.taskText.setPaintFlags(holder.taskText.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        }

        holder.checkBtn.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) listener.onToggle(pos);
        });

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) listener.onEdit(pos);
        });
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TaskHolder extends RecyclerView.ViewHolder {
        TextView checkBtn, taskText;

        TaskHolder(@NonNull View itemView) {
            super(itemView);
            checkBtn = itemView.findViewById(R.id.checkBtn);
            taskText = itemView.findViewById(R.id.taskText);
        }
    }
}