package com.example.airvault;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class AdminDashboardActivity extends AppCompatActivity {
    Button btnAdminProfile,btnAdminLogout;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnAdminProfile = findViewById(R.id.btnAdminProfile);
        btnAdminLogout = findViewById(R.id.btnAdminLogout);

        btnAdminProfile.setOnClickListener(view -> {
            Intent intent = new Intent(AdminDashboardActivity.this,AdminProfileActivity.class);
            startActivity(intent);
        });

        btnAdminLogout.setOnClickListener(view -> logoutAdmin());
    }

    private void logoutAdmin() {
        auth.signOut();
        Intent intent = new Intent(AdminDashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}