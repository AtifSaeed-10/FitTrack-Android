package com.fittrack.android.models;

public class WorkoutItem {
    private String id;
    private String title;
    private String category; // "Cardio", "Strength", "Yoga"
    private int durationMinutes;
    private int caloriesBurned;
    private String trainerName;

    public WorkoutItem(String id, String title, String category, int durationMinutes, int caloriesBurned, String trainerName) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.durationMinutes = durationMinutes;
        this.caloriesBurned = caloriesBurned;
        this.trainerName = trainerName;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public int getDurationMinutes() { return durationMinutes; }
    public int getCaloriesBurned() { return caloriesBurned; }
    public String getTrainerName() { return trainerName; }
}
