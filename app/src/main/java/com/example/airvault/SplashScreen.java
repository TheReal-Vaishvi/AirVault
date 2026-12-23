package com.example.airvault;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import static android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK;

public class SplashScreen extends AppCompatActivity {
    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        new Handler(Looper.getMainLooper()).postDelayed(()->{

            if (auth.getCurrentUser() != null){
                //check user already logged-in
                String uid = auth.getCurrentUser().getUid();
                checkUserDetails(uid);
            }
            else {
                openLoginScreen();
            }
        },2000);
    }

    //user details
    private void checkUserDetails(String uid){
        db.collection("Users").document(uid)
                .get().addOnSuccessListener(document->{
                    if (document.exists()) {

                        String role = document.getString("role");
                        String status = document.getString("accountStatus");

                        if (status == null || !status.trim().equalsIgnoreCase("active")) {
                            auth.signOut();
                            Toast.makeText(this, "Account is disbaled!", Toast.LENGTH_SHORT).show();

                            openLoginScreen();
                            return;
                        }
                            if ("admin".equals(role)) {
                                openDashboard(AdminDashboardActivity.class);
                            } else if ("user".equals(role)) {
                                openDashboard(UserDashboardActivity.class);
                            } else if ("warehouse_staff".equals(role)) {
                                openDashboard(WarehouseStaffDashboardActivity.class);
                            } else {
                                auth.signOut();
                                openLoginScreen();
                            }
                        }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Unable to restore session. Please try logging in again.", Toast.LENGTH_LONG).show();
                    openLoginScreen();
                });
        }
        private void openLoginScreen(){
            Intent intent = new Intent(SplashScreen.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
      }
      private void openDashboard(Class<?> dashboardClass){
        Intent intent = new Intent(SplashScreen.this,dashboardClass);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
      }
}