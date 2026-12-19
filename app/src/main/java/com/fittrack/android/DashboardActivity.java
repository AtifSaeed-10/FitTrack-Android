package com.fittrack.android;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fittrack.android.adapters.WorkoutAdapter;
import com.fittrack.android.data.WorkoutDataSource;
import com.fittrack.android.models.WorkoutItem;
import com.fittrack.android.network.ApiClient;
import com.fittrack.android.network.models.MembershipPlanResponse;
import com.fittrack.android.network.models.PaymentResponse;
import com.fittrack.android.network.models.SubscriptionResponse;
import com.fittrack.android.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardActivity extends AppCompatActivity implements WorkoutAdapter.OnWorkoutClickListener {

    private SessionManager sessionManager;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private View overviewContainer;
    private View workoutsContainer;

    // Workouts tab & adapter state
    private TabLayout tabLayoutWorkouts;
    private RecyclerView recyclerViewWorkouts;
    private WorkoutAdapter workoutAdapter;
    private List<WorkoutItem> currentWorkoutList;

    private boolean isOverviewMode = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        sessionManager = new SessionManager(this);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        MaterialToolbar topToolbar = findViewById(R.id.topToolbar);

        setSupportActionBar(topToolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, topToolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Update Nav Header Info
        View headerView = navigationView.getHeaderView(0);
        TextView tvNavHeaderName = headerView.findViewById(R.id.tvNavHeaderName);
        TextView tvNavHeaderEmail = headerView.findViewById(R.id.tvNavHeaderEmail);
        tvNavHeaderName.setText(sessionManager.getFullName());
        tvNavHeaderEmail.setText(sessionManager.getEmail());

        // Navigation Drawer item clicks
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                showOverviewScreen();
            } else if (id == R.id.nav_workouts) {
                showWorkoutsScreen();
            } else if (id == R.id.nav_attendance) {
                showModuleInfoDialog(getString(R.string.module_attendance), "Daily check-in recorded! View attendance history and gym visit streaks.");
            } else if (id == R.id.nav_payments) {
                loadPaymentsInfo();
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(DashboardActivity.this, ProfileActivity.class));
            } else if (id == R.id.nav_logout) {
                logoutUser();
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Inflate Overview vs Workouts containers into FrameLayout
        FrameLayout fragmentContainer = findViewById(R.id.fragmentContainer);
        overviewContainer = getLayoutInflater().inflate(R.layout.fragment_overview, fragmentContainer, false);
        workoutsContainer = getLayoutInflater().inflate(R.layout.fragment_workouts, fragmentContainer, false);

        fragmentContainer.addView(overviewContainer);

        setupOverviewCards(overviewContainer);
        setupWorkoutsTabAndAdapter(workoutsContainer);

        showOverviewScreen();
    }

    private void setupOverviewCards(View root) {
        View cardMembership = root.findViewById(R.id.cardMembership);
        View cardAttendance = root.findViewById(R.id.cardAttendance);
        View cardWorkouts = root.findViewById(R.id.cardWorkouts);
        View cardProgress = root.findViewById(R.id.cardProgress);
        View cardPayments = root.findViewById(R.id.cardPayments);

        if (cardMembership != null) cardMembership.setOnClickListener(v -> loadMembershipInfo());
        if (cardPayments != null) cardPayments.setOnClickListener(v -> loadPaymentsInfo());
        if (cardWorkouts != null) cardWorkouts.setOnClickListener(v -> showWorkoutsScreen());

        if (cardAttendance != null) {
            cardAttendance.setOnClickListener(v -> showModuleInfoDialog(
                    getString(R.string.module_attendance),
                    "Daily check-in recorded! View attendance history and gym visit streaks."
            ));
        }

        if (cardProgress != null) {
            cardProgress.setOnClickListener(v -> showModuleInfoDialog(
                    getString(R.string.module_progress),
                    "Body composition, weight history, and fitness milestone analytics."
            ));
        }
    }

    private void setupWorkoutsTabAndAdapter(View root) {
        tabLayoutWorkouts = root.findViewById(R.id.tabLayoutWorkouts);
        recyclerViewWorkouts = root.findViewById(R.id.recyclerViewWorkouts);

        recyclerViewWorkouts.setLayoutManager(new LinearLayoutManager(this));
        currentWorkoutList = WorkoutDataSource.getAllWorkouts();
        workoutAdapter = new WorkoutAdapter(currentWorkoutList, this);
        recyclerViewWorkouts.setAdapter(workoutAdapter);

        // Register for Context Menu on RecyclerView
        registerForContextMenu(recyclerViewWorkouts);

        // Setup Tabs (Tab Navigation)
        if (tabLayoutWorkouts.getTabCount() == 0) {
            tabLayoutWorkouts.addTab(tabLayoutWorkouts.newTab().setText("All Workouts"));
            tabLayoutWorkouts.addTab(tabLayoutWorkouts.newTab().setText("Strength"));
            tabLayoutWorkouts.addTab(tabLayoutWorkouts.newTab().setText("Cardio"));
            tabLayoutWorkouts.addTab(tabLayoutWorkouts.newTab().setText("Yoga"));
        }

        tabLayoutWorkouts.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                String category = tab.getText() != null ? tab.getText().toString() : "All";
                if (category.startsWith("All")) {
                    currentWorkoutList = WorkoutDataSource.getAllWorkouts();
                } else {
                    currentWorkoutList = WorkoutDataSource.getWorkoutsByCategory(category);
                }
                workoutAdapter.updateList(currentWorkoutList);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void showOverviewScreen() {
        isOverviewMode = true;
        FrameLayout container = findViewById(R.id.fragmentContainer);
        container.removeAllViews();
        container.addView(overviewContainer);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("FitTrack Dashboard");
        }
        navigationView.setCheckedItem(R.id.nav_dashboard);
    }

    private void showWorkoutsScreen() {
        isOverviewMode = false;
        FrameLayout container = findViewById(R.id.fragmentContainer);
        container.removeAllViews();
        container.addView(workoutsContainer);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Workout Plans & Adapters");
        }
        navigationView.setCheckedItem(R.id.nav_workouts);
    }

    // Options Menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_search) {
            Toast.makeText(this, "Search workouts feature activated", Toast.LENGTH_SHORT).show();
            showWorkoutsScreen();
            return true;
        } else if (id == R.id.action_refresh) {
            Toast.makeText(this, "Data source refreshed successfully", Toast.LENGTH_SHORT).show();
            if (!isOverviewMode && workoutAdapter != null) {
                workoutAdapter.updateList(WorkoutDataSource.getAllWorkouts());
            }
            return true;
        } else if (id == R.id.action_settings) {
            showModuleInfoDialog("App Settings", "FitTrack v1.0 • Connected to Backend API • Offline Caching Enabled");
            return true;
        } else if (id == R.id.action_logout) {
            logoutUser();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Context Menu
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.recyclerViewWorkouts) {
            getMenuInflater().inflate(R.menu.menu_context, menu);
            WorkoutItem selected = workoutAdapter.getSelectedItem();
            if (selected != null) {
                menu.setHeaderTitle(selected.getTitle());
            }
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        WorkoutItem selected = workoutAdapter.getSelectedItem();
        if (selected == null) return super.onContextItemSelected(item);

        int id = item.getItemId();
        if (id == R.id.ctx_view_details) {
            showModuleInfoDialog(selected.getTitle(),
                    "Category: " + selected.getCategory() + "\n" +
                            "Duration: " + selected.getDurationMinutes() + " minutes\n" +
                            "Calories: " + selected.getCaloriesBurned() + " kcal\n" +
                            "Assigned Trainer: " + selected.getTrainerName());
            return true;
        } else if (id == R.id.ctx_edit) {
            Toast.makeText(this, "Editing workout: " + selected.getTitle(), Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.ctx_delete) {
            Toast.makeText(this, "Deleted workout: " + selected.getTitle(), Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onContextItemSelected(item);
    }

    // WorkoutAdapter callbacks (Popup Menu & Click)
    @Override
    public void onWorkoutClick(WorkoutItem workout) {
        showModuleInfoDialog(workout.getTitle(),
                "Workout Plan Details:\nCategory: " + workout.getCategory() +
                        "\nDuration: " + workout.getDurationMinutes() + " mins\n" +
                        "Calories: " + workout.getCaloriesBurned() + " kcal\n" +
                        "Trainer: " + workout.getTrainerName());
    }

    @Override
    public void onPopupMenuItemClick(View view, WorkoutItem workout, int itemId) {
        if (itemId == R.id.popup_share) {
            Toast.makeText(this, "Sharing: " + workout.getTitle(), Toast.LENGTH_SHORT).show();
        } else if (itemId == R.id.popup_favorite) {
            Toast.makeText(this, "Added to Favorites: " + workout.getTitle(), Toast.LENGTH_SHORT).show();
        } else if (itemId == R.id.popup_details) {
            showModuleInfoDialog("Quick Info", workout.getTitle() + " led by " + workout.getTrainerName());
        }
    }

    private void loadMembershipInfo() {
        String token = sessionManager.getFormattedToken();
        if (token == null) {
            Toast.makeText(this, "Session expired", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiClient.getApiService().getMembershipPlans().enqueue(new Callback<List<MembershipPlanResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<MembershipPlanResponse>> call, @NonNull Response<List<MembershipPlanResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<MembershipPlanResponse> plans = response.body();
                    StringBuilder builder = new StringBuilder("Available FitTrack Plans:\n\n");
                    for (MembershipPlanResponse plan : plans) {
                        builder.append("• ").append(plan.getPlanName())
                                .append(" - $").append(plan.getPrice())
                                .append(" (").append(plan.getDurationDays()).append(" Days)\n");
                    }
                    fetchActiveSubscriptions(builder.toString());
                } else {
                    showModuleInfoDialog("Membership Error", "Failed to retrieve membership plans from server.");
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<MembershipPlanResponse>> call, @NonNull Throwable t) {
                showModuleInfoDialog("Connection Error", "Unable to connect to server to load membership plans.");
            }
        });
    }

    private void fetchActiveSubscriptions(String plansSummary) {
        String token = sessionManager.getFormattedToken();
        ApiClient.getApiService().getSubscriptions(token).enqueue(new Callback<List<SubscriptionResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<SubscriptionResponse>> call, @NonNull Response<List<SubscriptionResponse>> response) {
                StringBuilder details = new StringBuilder(plansSummary);
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    details.append("\nYour Active Subscriptions:\n");
                    for (SubscriptionResponse sub : response.body()) {
                        details.append("Subscription #").append(sub.getSubscriptionId())
                                .append(" - Status: ").append(sub.getStatus())
                                .append(" (Until ").append(sub.getEndDate()).append(")\n");
                    }
                } else {
                    details.append("\nNo active subscriptions found for this account.");
                }
                showModuleInfoDialog(getString(R.string.module_membership), details.toString());
            }

            @Override
            public void onFailure(@NonNull Call<List<SubscriptionResponse>> call, @NonNull Throwable t) {
                showModuleInfoDialog(getString(R.string.module_membership), plansSummary + "\n(Unable to fetch subscription details: network error)");
            }
        });
    }

    private void loadPaymentsInfo() {
        String token = sessionManager.getFormattedToken();
        if (token == null) {
            Toast.makeText(this, "Session expired", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiClient.getApiService().getPayments(token).enqueue(new Callback<List<PaymentResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<PaymentResponse>> call, @NonNull Response<List<PaymentResponse>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    StringBuilder builder = new StringBuilder("Your Payment Records:\n\n");
                    for (PaymentResponse p : response.body()) {
                        builder.append("Payment #").append(p.getPaymentId())
                                .append(" - $").append(p.getAmount())
                                .append(" [").append(p.getPaymentMethod()).append("]\n")
                                .append("Date: ").append(p.getPaymentDate()).append("\n\n");
                    }
                    showModuleInfoDialog(getString(R.string.module_payments), builder.toString());
                } else {
                    showModuleInfoDialog(getString(R.string.module_payments), "No recent payment transactions found.");
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<PaymentResponse>> call, @NonNull Throwable t) {
                showModuleInfoDialog(getString(R.string.module_payments), "Unable to connect to payments endpoint.");
            }
        });
    }

    private void logoutUser() {
        sessionManager.logout();
        Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showModuleInfoDialog(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
}
