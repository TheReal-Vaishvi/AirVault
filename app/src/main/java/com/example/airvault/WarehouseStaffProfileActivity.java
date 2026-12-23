package com.example.airvault;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class WarehouseStaffProfileActivity extends AppCompatActivity {
    TextView txtStaffName, txtStaffEmail;
    Button btnbackdashboard;
    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_warehouse_staff_profile);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        txtStaffName = findViewById(R.id.txtName);
        txtStaffEmail = findViewById(R.id.txtEmail);

        btnbackdashboard = findViewById(R.id.btnbackdashboard);

        loadStaffProfile();

        btnbackdashboard.setOnClickListener(view -> {
            finish();
        });
    }
    //staff profile
    private void loadStaffProfile() {
        if (auth.getCurrentUser() == null){
            logoutStaff();
            return;
        }
        String uid = auth.getCurrentUser().getUid();
        db.collection("Users").document(uid)
                .get().addOnSuccessListener(document->{
                    if (document.exists()){
                        String name = document.getString("name");
                        String email = document.getString("email");
                        String role = document.getString("role");
                        String status = document.getString("accountStatus");

                        // Verify account is still active
                        if (!"warehouse_staff".equals(role) || !"active".equalsIgnoreCase(status == null
                                ? "" : status.trim())) {
                            Toast.makeText(this, "Your account is not authorized.", Toast.LENGTH_LONG).show();
                            logoutStaff();
                            return;
                        }
                        //display detaiks
                        txtStaffName.setText(name!=null?name:"Not available!");
                        txtStaffEmail.setText(email!=null?email:"Not available!");

                    }
                    else {
                        Toast.makeText(this, "Staff profile not found.", Toast.LENGTH_LONG).show();
                        logoutStaff();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Unable to load profile. Please try again.", Toast.LENGTH_LONG).show();
                });
    }
    private void logoutStaff() {
        auth.signOut();
        Intent intent = new Intent(WarehouseStaffProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}