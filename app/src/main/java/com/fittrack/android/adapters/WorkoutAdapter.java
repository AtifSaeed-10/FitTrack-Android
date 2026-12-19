package com.fittrack.android.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fittrack.android.R;
import com.fittrack.android.models.WorkoutItem;

import java.util.List;

public class WorkoutAdapter extends RecyclerView.Adapter<WorkoutAdapter.WorkoutViewHolder> {

    private List<WorkoutItem> workoutList;
    private final OnWorkoutClickListener listener;
    private int selectedPosition = -1;

    public interface OnWorkoutClickListener {
        void onWorkoutClick(WorkoutItem workout);
        void onPopupMenuItemClick(View view, WorkoutItem workout, int itemId);
    }

    public WorkoutAdapter(List<WorkoutItem> workoutList, OnWorkoutClickListener listener) {
        this.workoutList = workoutList;
        this.listener = listener;
    }

    public void updateList(List<WorkoutItem> newList) {
        this.workoutList = newList;
        notifyDataSetChanged();
    }

    public WorkoutItem getSelectedItem() {
        if (selectedPosition >= 0 && selectedPosition < workoutList.size()) {
            return workoutList.get(selectedPosition);
        }
        return null;
    }

    @NonNull
    @Override
    public WorkoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_workout, parent, false);
        return new WorkoutViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WorkoutViewHolder holder, int position) {
        WorkoutItem item = workoutList.get(position);
        holder.tvTitle.setText(item.getTitle());
        String meta = item.getCategory() + " • " + item.getDurationMinutes() + " Mins • " + item.getCaloriesBurned() + " kcal";
        holder.tvCategory.setText(meta);
        holder.tvTrainer.setText("Trainer: " + item.getTrainerName());

        // Save position on long click for Context Menu
        holder.itemView.setOnLongClickListener(v -> {
            selectedPosition = holder.getAdapterPosition();
            v.showContextMenu();
            return true;
        });

        holder.itemView.setOnClickListener(v -> {
            selectedPosition = holder.getAdapterPosition();
            if (listener != null) {
                listener.onWorkoutClick(item);
            }
        });

        // Popup Menu on image button
        holder.btnPopupMenu.setOnClickListener(v -> {
            selectedPosition = holder.getAdapterPosition();
            PopupMenu popup = new PopupMenu(v.getContext(), v);
            popup.inflate(R.menu.menu_popup);
            popup.setOnMenuItemClickListener(menuItem -> {
                if (listener != null) {
                    listener.onPopupMenuItemClick(v, item, menuItem.getItemId());
                }
                return true;
            });
            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return workoutList != null ? workoutList.size() : 0;
    }

    public static class WorkoutViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCategory, tvTrainer;
        ImageButton btnPopupMenu;

        public WorkoutViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvWorkoutTitle);
            tvCategory = itemView.findViewById(R.id.tvWorkoutCategory);
            tvTrainer = itemView.findViewById(R.id.tvWorkoutTrainer);
            btnPopupMenu = itemView.findViewById(R.id.btnPopupMenu);
        }
    }
}
