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

public class AdminProfileActivity extends AppCompatActivity {
    TextView txtnameAdmin, txtemailAdmin;
    Button btnbacktohome;
    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_profile);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        txtnameAdmin = findViewById(R.id.txtnameAdmin);
        txtemailAdmin = findViewById(R.id.txtemailAdmin);
        btnbacktohome = findViewById(R.id.btnbacktohome);

        loadAdminDetails();

        btnbacktohome.setOnClickListener(view -> finish());
    }
    //admin details fetch and display
    private void loadAdminDetails(){
        if (auth.getCurrentUser() == null){
            logoutAdmin();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        db.collection("Users").document(uid)
                .get().addOnSuccessListener(document->{
                    if (document.exists()){
                        String role = document.getString("role");
                        String status = document.getString("accountStatus");

                        if (!"admin".equals(role) || !"active".equalsIgnoreCase(
                                status == null?"": status.trim())){
                            Toast.makeText(this, "Access Denied!", Toast.LENGTH_SHORT).show();
                            logoutAdmin();
                            return;
                        }
                        String name = document.getString("name");
                        String email = document.getString("email");

                        txtnameAdmin.setText(name!=null?name:"Name not available");
                        txtemailAdmin.setText(email!=null?email:"Email not available0");
                    }
                    else {
                    Toast.makeText(this, "Admin Profile not found!", Toast.LENGTH_SHORT).show();
                    logoutAdmin();
                    }
                })
                .addOnFailureListener(e->{
                    Toast.makeText(this, "Unabe to load admin profile.Check your internet connection", Toast.LENGTH_SHORT).show();
                });
    } 
    private void logoutAdmin() {
        auth.signOut();

        Intent intent = new Intent(AdminProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }
}