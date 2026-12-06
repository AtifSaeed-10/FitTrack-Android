package com.fittrack.android;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.fittrack.android.network.ApiClient;
import com.fittrack.android.network.models.UserResponse;
import com.fittrack.android.utils.SessionManager;
import com.google.android.material.button.MaterialButton;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private TextView tvProfileName, tvProfileRole, tvProfileEmail, tvProfileUserId, tvProfileAuthStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sessionManager = new SessionManager(this);

        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileRole = findViewById(R.id.tvProfileRole);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvProfileUserId = findViewById(R.id.tvProfileUserId);
        tvProfileAuthStatus = findViewById(R.id.tvProfileAuthStatus);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);

        // Populate initially from SessionManager for instant display
        updateUIFromSession();

        // Fetch fresh info from GET /auth/me
        fetchFreshProfile();

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Toast.makeText(ProfileActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(ProfileActivity.this, WelcomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void updateUIFromSession() {
        tvProfileName.setText(sessionManager.getFullName());
        String roleText = "ROLE: " + sessionManager.getRole().toUpperCase();
        tvProfileRole.setText(roleText);
        String emailText = "Email: " + sessionManager.getEmail();
        tvProfileEmail.setText(emailText);
        String userIdText = "User ID: " + sessionManager.getUserId();
        tvProfileUserId.setText(userIdText);

        boolean isLoggedIn = sessionManager.isLoggedIn();
        String statusText = isLoggedIn ? "Session Status: JWT Token Active" : "Session Status: Offline Demo";
        tvProfileAuthStatus.setText(statusText);
    }

    private void fetchFreshProfile() {
        String token = sessionManager.getFormattedToken();
        if (token == null) {
            return;
        }

        ApiClient.getApiService().getMe(token).enqueue(new Callback<UserResponse>() {
            @Override
            public void onResponse(@NonNull Call<UserResponse> call, @NonNull Response<UserResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserResponse user = response.body();
                    sessionManager.saveSession(
                            sessionManager.getToken(),
                            user.getUserId(),
                            user.getFullName(),
                            user.getEmail(),
                            user.getRole()
                    );
                    updateUIFromSession();
                } else if (response.code() == 401) {
                    Toast.makeText(ProfileActivity.this, "Session expired. Please sign in again.", Toast.LENGTH_LONG).show();
                    sessionManager.logout();
                    Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(ProfileActivity.this, "Failed to load fresh profile data", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<UserResponse> call, @NonNull Throwable t) {
                Toast.makeText(ProfileActivity.this, "Network error: Unable to refresh profile", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
