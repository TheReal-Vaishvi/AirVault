package com.example.airvault;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;

import androidx.appcompat.app.AppCompatActivity;

public class WarehouseStaffDashboardActivity extends AppCompatActivity {
    TextView txtWelcomeStaff;
    Button btnProfile,btnLogout;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_warehouse_staff_dashboard);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        txtWelcomeStaff = findViewById(R.id.txtWelcomeStaff);
        btnProfile = findViewById(R.id.btnProfile);
        btnLogout = findViewById(R.id.btnLogout);

        loadStaffDetails();

        //profile page
        btnProfile.setOnClickListener(view -> {
            Intent intent = new Intent(WarehouseStaffDashboardActivity.this, WarehouseStaffProfileActivity.class);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(view -> {
            logoutStaff();
        });
    }

    //load staff details
    private void loadStaffDetails() {
        if (auth.getCurrentUser() == null) {
            logoutStaff();
            return;
        }
        String uid = auth.getCurrentUser().getUid();
        db.collection("Users")
                .document(uid).get()
                .addOnSuccessListener((DocumentSnapshot document) -> {
                    if (document.exists()) {
                        String name = document.getString("name");
                        if (name != null && !name.isEmpty()) {
                            txtWelcomeStaff.setText("Welcome, " + name + "!");
                        }
                        else {
                            txtWelcomeStaff.setText("Welcome, Warehouse Staff!");
                        }
                    }
                    else {
                        Toast.makeText(this, "Staff profile not found.", Toast.LENGTH_LONG).show();
                        logoutStaff();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Unable to load staff details.", Toast.LENGTH_LONG).show();
                });
    }

    //logout
    private void logoutStaff() {
        auth.signOut();
        Intent intent = new Intent(WarehouseStaffDashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}