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

public class CustomerProfileActivity extends AppCompatActivity {
    TextView txtCustomerName,txtCustomerEmail;
    Button btnbacktodash;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_profile);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        txtCustomerName = findViewById(R.id.txtCustomerName);
        txtCustomerEmail = findViewById(R.id.txtCustomerEmail);
        btnbacktodash = findViewById(R.id.btnbacktodash);

        loadCustomerProfile();

        btnbacktodash.setOnClickListener(view -> {
            finish();
        });
    }

    //fetch detail and display
    private void loadCustomerProfile() {
        if (auth.getCurrentUser() == null){
            logoutCustomer();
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

                        //verify account
                        if (!"user".equals(role)||status == null
                                || !status.trim().equalsIgnoreCase("active")){
                            Toast.makeText(this, "Your account is not authorized", Toast.LENGTH_SHORT).show();
                            logoutCustomer();
                            return;
                        }
                        txtCustomerName.setText(name != null ? name:"Name not available");
                        txtCustomerEmail.setText(email != null ? email:"Email not available");
                    }
                    else {
                        Toast.makeText(this, "Customer profile not found!", Toast.LENGTH_SHORT).show();
                        logoutCustomer();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Unable to load profile,please try again later!", Toast.LENGTH_SHORT).show();
                });
    }

    //logout
    private void logoutCustomer(){
        auth.signOut();
        Intent intent = new Intent(CustomerProfileActivity.this, LoginActivity.class);

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}