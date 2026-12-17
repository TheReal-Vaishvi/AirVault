package com.example.airvault;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class ForgetPasswordActivity extends AppCompatActivity {
    EditText etemail;
    AppCompatButton btnResetPassword;
    TextView txtBackToLogin;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forget_password);

        auth = FirebaseAuth.getInstance();

        etemail = findViewById(R.id.etemail);
        btnResetPassword = findViewById(R.id.btnResetPassword);
        txtBackToLogin = findViewById(R.id.txtBackToLogin);

        btnResetPassword.setOnClickListener(v -> {
            checkEmail();
        });

        txtBackToLogin.setOnClickListener(view -> {
            finish();
        });
    }
    private void checkEmail(){
        String email = etemail.getText().toString().trim();

        if (email.isEmpty()){
            etemail.setError("Please enter your email");
            etemail.requestFocus();
            return;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()){
            etemail.setError("Please enter a valid email");
            etemail.requestFocus();
            return;
        }
        sendResetEmail(email);
    }
    private void sendResetEmail(String email) {
        btnResetPassword.setEnabled(false);

        auth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this,  "Reset link has been sent.", Toast.LENGTH_SHORT).show();
                    }
                    else {
                        Toast.makeText(this, "Failed to send reset email.", Toast.LENGTH_SHORT).show();
                        btnResetPassword.setEnabled(true);
                    }
             });
    }
}