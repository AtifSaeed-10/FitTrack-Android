package com.fittrack.android.data;

import com.fittrack.android.models.WorkoutItem;

import java.util.ArrayList;
import java.util.List;

public class WorkoutDataSource {
    public static List<WorkoutItem> getAllWorkouts() {
        List<WorkoutItem> list = new ArrayList<>();
        list.add(new WorkoutItem("1", "Full Body Strength & Conditioning", "Strength", 45, 350, "Coach Alex"));
        list.add(new WorkoutItem("2", "HIIT Cardio Blast", "Cardio", 30, 420, "Coach Sarah"));
        list.add(new WorkoutItem("3", "Yoga Flexibility & Mobility", "Yoga", 50, 200, "Coach Elena"));
        list.add(new WorkoutItem("4", "Upper Body Hypertrophy", "Strength", 60, 400, "Coach Mike"));
        list.add(new WorkoutItem("5", "Core & Abs Crusher", "Strength", 25, 250, "Coach Alex"));
        list.add(new WorkoutItem("6", "Endurance Running Prep", "Cardio", 40, 480, "Coach Sarah"));
        return list;
    }

    public static List<WorkoutItem> getWorkoutsByCategory(String category) {
        if (category == null || category.equalsIgnoreCase("All") || category.startsWith("All")) {
            return getAllWorkouts();
        }
        List<WorkoutItem> filtered = new ArrayList<>();
        for (WorkoutItem item : getAllWorkouts()) {
            if (item.getCategory().equalsIgnoreCase(category)) {
                filtered.add(item);
            }
        }
        return filtered;
    }
}
