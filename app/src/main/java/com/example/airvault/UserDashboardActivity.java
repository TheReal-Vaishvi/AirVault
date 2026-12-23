package com.example.airvault;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.widget.TextView;
import android.widget.Toast;

import com.example.airvault.models.FileModel;
import com.example.airvault.services.CloudinaryService;
import com.example.airvault.services.FileFirestoreService;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Map;
import java.util.UUID;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

public class UserDashboardActivity extends AppCompatActivity {
    TextView txtWelcome, txtSelectedfile;
    AppCompatButton btnUpload, btnLogout, btnProfile;
    FirebaseAuth auth;
    FirebaseFirestore db;
    ActivityResultLauncher<String[]> filePickerLauncher;
    Uri selectedFileUri;
    FileFirestoreService fileFirestoreService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        fileFirestoreService = new FileFirestoreService();

        txtWelcome = findViewById(R.id.txtWelcome);
        btnUpload = findViewById(R.id.btnUpload);
        btnLogout = findViewById(R.id.btnLogout);
        txtSelectedfile = findViewById(R.id.txtSelectedfile);
        btnProfile = findViewById(R.id.btnProfile);

        loadUserName();
        // File picker
       filePickerLauncher = registerForActivityResult(
         new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri != null) {
                        selectedFileUri = uri;
                        try {
                            getContentResolver().takePersistableUriPermission(
                                    uri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            );
                        }
                        catch (SecurityException e) {
                        }
                        String filename = getFileName(uri);
                        txtSelectedfile.setText("Selected File: " + filename);
                        Toast.makeText(this, "File Selected Successfully!", Toast.LENGTH_SHORT).show();
                        // Start Cloudinary upload
                        uploadSelectedFile();
                    }
              }
        );
        // Select file using button
        btnUpload.setOnClickListener(v -> {
            filePickerLauncher.launch(new String[]{"*/*"});
        });
        //profile page
        btnProfile.setOnClickListener(view -> {
            Intent intent = new Intent(UserDashboardActivity.this,CustomerProfileActivity.class);
            startActivity(intent);
        });
        // Logout
        btnLogout.setOnClickListener(view -> {
            logoutUser();
        });
    }

    // Upload selected file to Cloudinary
 private void uploadSelectedFile() {
        if (selectedFileUri == null) {
            Toast.makeText(this, "Please select a file first", Toast.LENGTH_SHORT).show();
            return;
        }
        btnUpload.setEnabled(false);
        txtSelectedfile.setText("Uploading file: 0%");

        CloudinaryService.uploadFile(selectedFileUri,
                new CloudinaryService.UploadListener() {
                    @Override
                    public void onProgress(int progress) {
                        runOnUiThread(() -> {
                            txtSelectedfile.setText("Uploading file: " + progress + "%");
                        });
                    }
                    @Override
                    public void onSuccess(String fileUrl, Map resultData) {
                        runOnUiThread(() -> {
                            // Logged-in user check
                            if (auth.getCurrentUser() == null) {
                                btnUpload.setEnabled(true);

                                Toast.makeText(UserDashboardActivity.this, "Please login again", Toast.LENGTH_SHORT).show();
                                return;
                            }

                            // Get file information
                            String fileId = UUID.randomUUID().toString();
                            String fileName = getFileName(selectedFileUri);
                            String fileType = getContentResolver().getType(selectedFileUri);
                            
                            if (fileType == null) {
                                fileType = "application/octet-stream";
                            }
                            long fileSize = getFileSize(selectedFileUri);
                            String userId = auth.getCurrentUser().getUid();
                            long uploadedAt = System.currentTimeMillis();

                            // FileModel object
                            FileModel file = new FileModel(
                                    fileId,
                                    fileName,
                                    fileUrl,
                                    fileType,
                                    fileSize,
                                    userId,
                                    uploadedAt
                            );

                            // Save file information in Firestore
                            fileFirestoreService.saveFile(
                                    file,
                                    new FileFirestoreService.SaveFileListener() {
                                        @Override
                                        public void onSuccess() {
                                            runOnUiThread(() -> {
                                                btnUpload.setEnabled(true);
                                                txtSelectedfile.setText("Uploaded: " + fileName);

                                                Toast.makeText(UserDashboardActivity.this, "File uploaded and saved successfully!", Toast.LENGTH_LONG).show();
                                            });
                                        }
                                        @Override
                                        public void onError(String errorMessage) {
                                            runOnUiThread(() -> {
                                                btnUpload.setEnabled(true);
                                                txtSelectedfile.setText("Uploaded to Cloudinary, but saving failed");
                                                Toast.makeText(UserDashboardActivity.this, "Firestore error: " + errorMessage, Toast.LENGTH_LONG).show();
                         });
                      }
                  }
              );
         });
     }
                    @Override
                  public void onError(String errorMessage) {
                        runOnUiThread(() -> {
                            btnUpload.setEnabled(true);
                            txtSelectedfile.setText("Upload failed");
                            Toast.makeText(UserDashboardActivity.this, "Cloudinary error: " + errorMessage, Toast.LENGTH_LONG).show();
                        });
                    }
        });
}
    // Get file name
    private String getFileName(Uri uri) {
        String filename = "Selected File";
        Cursor cursor = getContentResolver().query(
                uri,
                null,
                null,
                null,
                null
        );
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(
                        OpenableColumns.DISPLAY_NAME
                );
                if (nameIndex != -1) {
                    filename = cursor.getString(nameIndex);
                }
            }
            cursor.close();
        }
        return filename;
    }
    private long getFileSize(Uri uri) {
        long fileSize = 0;
        Cursor cursor = getContentResolver().query(
                uri,
                null,
                null,
                null,
                null
        );

        //Reads information about the selected file.
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);
                if (sizeIndex != -1 && !cursor.isNull(sizeIndex)) {
                    fileSize = cursor.getLong(sizeIndex);
                }
            }
            cursor.close();
        }
        return fileSize;
    }

    // Load name from Firestore
    private void loadUserName() {
        if (auth.getCurrentUser() == null) {
            return;
        }
        String uid = auth.getCurrentUser().getUid();
        db.collection("Users").document(uid).get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        String name = document.getString("name");
                        if (name != null && !name.isEmpty()) {
                            txtWelcome.setText("Welcome, " + name + "!");
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Unable to load user details", Toast.LENGTH_SHORT).show();
                });
    }
    // Logout user
    private void logoutUser() {
        auth.signOut();
        Intent intent = new Intent(UserDashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
