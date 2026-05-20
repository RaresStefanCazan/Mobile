package com.example.biometricbankinglifecycleapp;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import java.util.concurrent.Executor;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "BankingLifecycleApp";

    private TextView statusText;
    private TextView lifecycleText;
    private LinearLayout bankingDashboard;
    private Button loginButton;
    private Button logoutButton;
    private Button transferButton;

    private BiometricPrompt biometricPrompt;
    private BiometricPrompt.PromptInfo promptInfo;

    private boolean isAuthenticated = false;
    private boolean appStarted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.statusText);
        lifecycleText = findViewById(R.id.lifecycleText);
        bankingDashboard = findViewById(R.id.bankingDashboard);
        loginButton = findViewById(R.id.loginButton);
        logoutButton = findViewById(R.id.logoutButton);
        transferButton = findViewById(R.id.transferButton);

        addLifecycleMessage("onCreate() called - Activity was created");

        setupBiometricPrompt();
        setupPromptInfo();
        checkBiometricAvailability();

        showLockedState();

        loginButton.setOnClickListener(v -> authenticateUser());

        logoutButton.setOnClickListener(v -> {
            isAuthenticated = false;
            showLockedState();
            Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
        });

        transferButton.setOnClickListener(v -> {
            if (isAuthenticated) {
                Toast.makeText(this, "Transfer simulation started", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Please authenticate first", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkBiometricAvailability() {
        BiometricManager biometricManager = BiometricManager.from(this);

        int result = biometricManager.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG |
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL
        );

        if (result == BiometricManager.BIOMETRIC_SUCCESS) {
            loginButton.setEnabled(true);
            statusText.setText("Application is locked. Biometric authentication is available.");
        } else if (result == BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE) {
            loginButton.setEnabled(false);
            statusText.setText("No biometric hardware available on this device.");
        } else if (result == BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE) {
            loginButton.setEnabled(false);
            statusText.setText("Biometric hardware is currently unavailable.");
        } else if (result == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED) {
            loginButton.setEnabled(false);
            statusText.setText("No biometric or device credential is enrolled.");
        } else {
            loginButton.setEnabled(false);
            statusText.setText("Biometric authentication is not available.");
        }
    }

    private void setupBiometricPrompt() {
        Executor executor = ContextCompat.getMainExecutor(this);

        biometricPrompt = new BiometricPrompt(
                this,
                executor,
                new BiometricPrompt.AuthenticationCallback() {

                    @Override
                    public void onAuthenticationSucceeded(
                            @NonNull BiometricPrompt.AuthenticationResult result) {
                        super.onAuthenticationSucceeded(result);

                        isAuthenticated = true;
                        showAuthenticatedState();

                        Toast.makeText(
                                MainActivity.this,
                                "Authentication successful",
                                Toast.LENGTH_SHORT
                        ).show();

                        addLifecycleMessage("Biometric authentication succeeded");
                    }

                    @Override
                    public void onAuthenticationFailed() {
                        super.onAuthenticationFailed();

                        statusText.setText("Authentication failed. Try again.");
                        addLifecycleMessage("Biometric authentication failed");
                    }

                    @Override
                    public void onAuthenticationError(
                            int errorCode,
                            @NonNull CharSequence errString) {
                        super.onAuthenticationError(errorCode, errString);

                        statusText.setText("Authentication error: " + errString);
                        addLifecycleMessage("Biometric authentication error: " + errString);
                    }
                }
        );
    }

    private void setupPromptInfo() {
        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Banking Authentication")
                .setSubtitle("Use biometrics or device PIN to access your account")
                .setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG |
                                BiometricManager.Authenticators.DEVICE_CREDENTIAL
                )
                .build();
    }

    private void authenticateUser() {
        if (biometricPrompt != null && promptInfo != null) {
            biometricPrompt.authenticate(promptInfo);
        }
    }

    private void showLockedState() {
        bankingDashboard.setVisibility(View.GONE);
        logoutButton.setVisibility(View.GONE);
        loginButton.setVisibility(View.VISIBLE);

        statusText.setText("Application is locked. Please authenticate.");
    }

    private void showAuthenticatedState() {
        bankingDashboard.setVisibility(View.VISIBLE);
        logoutButton.setVisibility(View.VISIBLE);
        loginButton.setVisibility(View.GONE);

        statusText.setText("Authenticated. Access granted to banking dashboard.");
    }

    private void addLifecycleMessage(String message) {
        Log.d(TAG, message);

        String oldText = lifecycleText == null ? "" : lifecycleText.getText().toString();

        if (oldText.equals("Lifecycle events will appear here.")) {
            lifecycleText.setText(message);
        } else {
            lifecycleText.setText(oldText + "\n" + message);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        addLifecycleMessage("onStart() called - Activity became visible");
    }

    @Override
    protected void onResume() {
        super.onResume();
        addLifecycleMessage("onResume() called - Activity is in foreground");

        if (appStarted && !isAuthenticated) {
            statusText.setText("App resumed. Authentication is required.");
        }

        appStarted = true;
    }

    @Override
    protected void onPause() {
        super.onPause();
        addLifecycleMessage("onPause() called - Activity is partially hidden");

        isAuthenticated = false;
        showLockedState();
    }

    @Override
    protected void onStop() {
        super.onStop();
        addLifecycleMessage("onStop() called - Activity is no longer visible");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy() called - Activity was destroyed");
    }
}