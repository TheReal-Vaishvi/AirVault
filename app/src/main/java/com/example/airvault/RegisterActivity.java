package com.example.airvault;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.Firebase;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class RegisterActivity extends AppCompatActivity {
    EditText edtfname,edtemail,edtpassword,edtcpassword;
    AppCompatButton btnRegister;
    TextView txtLogin;
    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        edtfname = findViewById(R.id.edtfname);
        edtemail = findViewById(R.id.edtemail);
        edtpassword = findViewById(R.id.edtpassword);
        edtcpassword = findViewById(R.id.edtcpassword);

        btnRegister = findViewById(R.id.btnRegister);
        txtLogin = findViewById(R.id.txtLogin);

        btnRegister.setOnClickListener(view -> {
            checkRegistrationDetails();
        });

        txtLogin.setOnClickListener(view -> {
            finish();
        });
    }
    //registration validation
    private void checkRegistrationDetails(){
        String name = edtfname.getText().toString().trim();
        String email = edtemail.getText().toString().trim();
        String password = edtpassword.getText().toString().trim();
        String confirmpassword = edtcpassword.getText().toString().trim();

        if (name.isEmpty()){
            edtfname.setError("Please enter your name");
            edtfname.requestFocus();
            return;
        }
        if (email.isEmpty()){
            edtemail.setError("Please enter your email");
            edtemail.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtemail.setError("Please enter a valid email");
            edtemail.requestFocus();
            return;
        }
        if (password.isEmpty()){
            edtpassword.setError("Please enter your password");
            edtpassword.requestFocus();
            return;
        }
        if (confirmpassword.isEmpty()){
            edtcpassword.setError("Please confirm your password");
            edtcpassword.requestFocus();
            return;
        }
        if (!password.equals(confirmpassword)){
            edtcpassword.setError("Password do not match");
            edtcpassword.requestFocus();
            return;
        }
        registerUser(name,email,password);
    }
    //create register user with firebase
    private void registerUser(String name,String email,String password){
        btnRegister.setEnabled(false);

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()){
                        String uid = auth.getCurrentUser().getUid();
                        saveUserDetails(uid,name,email);
                    }
                    else {
                        btnRegister.setEnabled(true);
                        String errorMessage = "Registration failed!";

                        if (task.getException()!=null){
                            errorMessage = task.getException().getMessage();
                        }
                        Toast.makeText(RegisterActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                    }
          });
    }

    //save info in firebase
    private void saveUserDetails(String uid, String name, String email){
        Map<String,Object> user = new HashMap<>();

        user.put("name", name);
        user.put("email",email);
        user.put("role","user");
        user.put("accountStatus","active");
        user.put("registrationDate", FieldValue.serverTimestamp());

        db.collection("Users")
                .document(uid)
                .set(user)
                .addOnSuccessListener(unused ->{
                    Toast.makeText(RegisterActivity.this, "Account created successfully!", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(RegisterActivity.this,UserDashboardActivity.class);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnRegister.setEnabled(true);

                    Toast.makeText(RegisterActivity.this, "Account created,but data could not saved!" +e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                    auth.signOut();
                });
    }
}