package com.fittrack.android;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.fittrack.android.network.ApiClient;
import com.fittrack.android.network.models.MessageResponse;
import com.fittrack.android.network.models.ResetPasswordRequest;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResetPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilEmail, tilResetToken, tilNewPassword, tilConfirmPassword;
    private TextInputEditText etEmail, etResetToken, etNewPassword, etConfirmPassword;
    private MaterialButton btnSubmitResetPassword;
    private ProgressBar progressBar;
    private boolean isResetting = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        tilEmail = findViewById(R.id.tilEmail);
        tilResetToken = findViewById(R.id.tilResetToken);
        tilNewPassword = findViewById(R.id.tilNewPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);

        etEmail = findViewById(R.id.etEmail);
        etResetToken = findViewById(R.id.etResetToken);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        btnSubmitResetPassword = findViewById(R.id.btnSubmitResetPassword);
        progressBar = findViewById(R.id.progressBar);
        TextView tvBackToLogin = findViewById(R.id.tvBackToLogin);

        // Prepopulate email if passed from ForgotPasswordActivity
        String passedEmail = getIntent().getStringExtra("email");
        if (passedEmail != null && !passedEmail.isEmpty()) {
            etEmail.setText(passedEmail);
        }

        tvBackToLogin.setOnClickListener(v -> finish());
        btnSubmitResetPassword.setOnClickListener(v -> attemptResetPassword());
    }

    private void attemptResetPassword() {
        if (isResetting) return;

        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String token = etResetToken.getText() != null ? etResetToken.getText().toString().trim() : "";
        String newPassword = etNewPassword.getText() != null ? etNewPassword.getText().toString().trim() : "";
        String confirmPassword = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString().trim() : "";

        tilEmail.setError(null);
        tilResetToken.setError(null);
        tilNewPassword.setError(null);
        tilConfirmPassword.setError(null);

        boolean isValid = true;

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.err_email_invalid));
            isValid = false;
        }

        if (token.isEmpty()) {
            tilResetToken.setError(getString(R.string.err_token_empty));
            isValid = false;
        }

        if (newPassword.length() < 6) {
            tilNewPassword.setError(getString(R.string.err_password_length));
            isValid = false;
        }

        if (!newPassword.equals(confirmPassword)) {
            tilConfirmPassword.setError(getString(R.string.err_password_mismatch));
            isValid = false;
        }

        if (!isValid) {
            return;
        }

        setLoading(true);

        ResetPasswordRequest request = new ResetPasswordRequest(email, token, newPassword);
        ApiClient.getApiService().resetPassword(request).enqueue(new Callback<MessageResponse>() {
            @Override
            public void onResponse(@NonNull Call<MessageResponse> call, @NonNull Response<MessageResponse> response) {
                setLoading(false);
                if (response.isSuccessful()) {
                    Toast.makeText(ResetPasswordActivity.this, "Password reset successfully! Please log in.", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                } else if (response.code() == 400) {
                    Toast.makeText(ResetPasswordActivity.this, "Invalid or expired OTP code.", Toast.LENGTH_LONG).show();
                    tilResetToken.setError("Invalid or expired code");
                } else {
                    Toast.makeText(ResetPasswordActivity.this, "Password reset failed. Please check your details.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<MessageResponse> call, @NonNull Throwable t) {
                setLoading(false);
                Toast.makeText(ResetPasswordActivity.this, "Network error: Unable to connect to server", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        isResetting = loading;
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSubmitResetPassword.setEnabled(!loading);
        etEmail.setEnabled(!loading);
        etResetToken.setEnabled(!loading);
        etNewPassword.setEnabled(!loading);
        etConfirmPassword.setEnabled(!loading);
    }
}
