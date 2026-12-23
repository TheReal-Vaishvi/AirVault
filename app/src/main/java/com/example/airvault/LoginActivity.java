package com.example.airvault;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {
    EditText etEmail, etPassword;
    Button btnLogin;
    TextView txtRegister, txtForgotPassword;
    FirebaseAuth auth;
    FirebaseFirestore db;
    ProgressBar progressLogin;
    SharedPreferences preferences;
    CheckBox chkRememberEmail;

    private static final String PREF_NAME = "AirVaultPrefs";
    private static final String KEY_REMEMBER_EMAIL="remember_email";
    private static final String KEY_SAVED_EMAIL="saved_email";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etEmail = findViewById(R.id.edtEmail);
        etPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        txtRegister = findViewById(R.id.txtRegister);
        progressLogin = findViewById(R.id.progressLogin);

        txtForgotPassword = findViewById(R.id.txtForgotPassword);
        chkRememberEmail = findViewById(R.id.chkRememberEmail);

        preferences = getSharedPreferences(PREF_NAME,MODE_PRIVATE);
        loadRememberedEmail();

        //login
        btnLogin.setOnClickListener(v -> {
            checkLoginDetails();
        });

        //register screen
        txtRegister.setOnClickListener(view -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        //forgot pw
        txtForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgetPasswordActivity.class);
            startActivity(intent);
        });
    }
    // Show loading indicator
    private void showLoading() {
        progressLogin.setVisibility(View.VISIBLE);
        btnLogin.setEnabled(false);
        btnLogin.setText("Please wait...");
    }

    // Hide loading indicator
    private void hideLoading() {
        progressLogin.setVisibility(View.GONE);
        btnLogin.setEnabled(true);
        btnLogin.setText("LOGIN");
    }

    //sp load email
    private void loadRememberedEmail() {
        boolean rememberEmail = preferences.getBoolean(KEY_REMEMBER_EMAIL, false);
        chkRememberEmail.setChecked(rememberEmail);

        if (rememberEmail){
            String savedEmail = preferences.getString(KEY_SAVED_EMAIL, "");
            etEmail.setText(savedEmail);
        }
    }
    //save remember email
    private void saveRememberedEmail(String email){
        SharedPreferences.Editor editor = preferences.edit();

        if (chkRememberEmail.isChecked()){
            editor.putBoolean(KEY_REMEMBER_EMAIL,true);
            editor.putString(KEY_SAVED_EMAIL,email);
        }
        else {
            editor.putBoolean(KEY_REMEMBER_EMAIL,false);
            editor.remove(KEY_SAVED_EMAIL);
        }
        editor.apply();
    }

    //login validation
    private void checkLoginDetails() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (email.isEmpty()) {
            etEmail.setError("Please enter your email");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email");
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Please enter your password");
            etPassword.requestFocus();
            return;
        }
        saveRememberedEmail(email);
        loginUser(email, password);

    }
    //Firebase Authentication
    private void loginUser(String email, String password) {
        showLoading();
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        if (auth.getCurrentUser() != null) {
                            String uid = auth.getCurrentUser().getUid();
                            getUserRole(uid);
                        }
                        else {
                            showError("Unable to get user details. Please try again.");
                        }
                    }
                    else {
                        String errorMessage = task.getException() != null ? task.getException()
                                .getMessage() : "Please check your email and password.";
                        hideLoading();
                        auth.signOut();
                        Toast.makeText(LoginActivity.this, "Login failed: " + errorMessage, Toast.LENGTH_LONG).show();
                    }
                });
    }


    // user role and account status
    private void getUserRole(String uid) {

        db.collection("Users")
                .document(uid)
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        String accountStatus = document.getString("accountStatus");

                        //Log.d("AIRVAULT_DEBUG", "Checking status value: [" + accountStatus + "]");

                        if (accountStatus == null) {
                            showError("Account status is missing. Please contact the administrator.");
                            return;
                        }

                        if (!accountStatus.trim().equalsIgnoreCase("active")) {
                            showError("Your account is disabled. Please contact the administrator.");
                            return;
                        }

                        //Log.d("AIRVAULT_DEBUG", "Account status check passed!");

                        String role = document.getString("role");

                        if (role == null) {
                            showError("User role is missing.");
                            return;
                        }
                        if (role.equals("admin")) {
                            openAdminDashboard();
                        }
                        else if (role.equals("user")) {
                            openUserDashboard();
                        }
                        else if (role.equals("warehouse_staff")){
                            openWarehouseStaffDashboard();
                        }
                        else {
                            showError("Invalid user role.");
                        }
                    }
                    else {
                        showError("User profile not found.");
                    }
                })
                .addOnFailureListener(e -> {
                    showError("Unable to fetch user details. Please check your internet connection.");
                });
    }

    //admin dashboard
    private void openAdminDashboard() {
        Intent intent = new Intent(LoginActivity.this, AdminDashboardActivity.class);
        startActivity(intent);
        finish();
    }

    // user dashboard
    private void openUserDashboard() {
        Intent intent = new Intent(LoginActivity.this, UserDashboardActivity.class);
        startActivity(intent);
        finish();
    }

    // Warehouse Staff dashboard
    private void openWarehouseStaffDashboard() {
        Intent intent = new Intent(LoginActivity.this, WarehouseStaffDashboardActivity.class);
        startActivity(intent);
        finish();
    }

    //error msg
    private void showError(String message) {
        hideLoading();
        Toast.makeText(LoginActivity.this, message, Toast.LENGTH_LONG).show();
        auth.signOut();
    }
}
