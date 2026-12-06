package com.fittrack.android;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ResetPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilResetToken, tilNewPassword, tilConfirmPassword;
    private TextInputEditText etResetToken, etNewPassword, etConfirmPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        tilResetToken = findViewById(R.id.tilResetToken);
        tilNewPassword = findViewById(R.id.tilNewPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);

        etResetToken = findViewById(R.id.etResetToken);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        MaterialButton btnSubmitResetPassword = findViewById(R.id.btnSubmitResetPassword);
        TextView tvBackToLogin = findViewById(R.id.tvBackToLogin);

        tvBackToLogin.setOnClickListener(v -> finish());
        btnSubmitResetPassword.setOnClickListener(v -> attemptResetPassword());
    }

    private void attemptResetPassword() {
        String token = etResetToken.getText() != null ? etResetToken.getText().toString().trim() : "";
        String newPassword = etNewPassword.getText() != null ? etNewPassword.getText().toString().trim() : "";
        String confirmPassword = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString().trim() : "";

        tilResetToken.setError(null);
        tilNewPassword.setError(null);
        tilConfirmPassword.setError(null);

        boolean isValid = true;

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

        new AlertDialog.Builder(this)
                .setTitle("Validation Passed")
                .setMessage(R.string.notice_backend_gap_reset)
                .setPositiveButton("Go to Login", (dialog, which) -> {
                    Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
