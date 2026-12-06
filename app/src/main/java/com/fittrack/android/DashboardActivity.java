package com.fittrack.android;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.fittrack.android.network.ApiClient;
import com.fittrack.android.network.models.MembershipPlanResponse;
import com.fittrack.android.network.models.PaymentResponse;
import com.fittrack.android.network.models.SubscriptionResponse;
import com.fittrack.android.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private TextView tvWelcomeUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        sessionManager = new SessionManager(this);

        tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        MaterialButton btnProfileHeader = findViewById(R.id.btnProfileHeader);

        MaterialCardView cardMembership = findViewById(R.id.cardMembership);
        MaterialCardView cardAttendance = findViewById(R.id.cardAttendance);
        MaterialCardView cardWorkouts = findViewById(R.id.cardWorkouts);
        MaterialCardView cardProgress = findViewById(R.id.cardProgress);
        MaterialCardView cardPayments = findViewById(R.id.cardPayments);

        String userGreeting = "Welcome, " + sessionManager.getFullName();
        tvWelcomeUser.setText(userGreeting);

        btnProfileHeader.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ProfileActivity.class);
            startActivity(intent);
        });

        cardMembership.setOnClickListener(v -> loadMembershipInfo());
        cardPayments.setOnClickListener(v -> loadPaymentsInfo());

        cardAttendance.setOnClickListener(v -> showModuleInfoDialog(
                getString(R.string.module_attendance),
                "Daily check-in recorded! View attendance history and gym visit streaks."
        ));

        cardWorkouts.setOnClickListener(v -> showModuleInfoDialog(
                getString(R.string.module_workouts),
                "Customized workout plans assigned by your personal trainers."
        ));

        cardProgress.setOnClickListener(v -> showModuleInfoDialog(
                getString(R.string.module_progress),
                "Body composition, weight history, and fitness milestone analytics."
        ));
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

    private void showModuleInfoDialog(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
}
