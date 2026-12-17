package com.example.airvault.services;

import com.example.airvault.models.FileModel;
import com.google.firebase.firestore.FirebaseFirestore;

public class FileFirestoreService {
    private FirebaseFirestore db;
    public FileFirestoreService() {
        db = FirebaseFirestore.getInstance();
    }
    //save upload file details in firestore
    public void saveFile(FileModel file,SaveFileListener listener){
        db.collection("Files").document(file.getFiledId()).set(file)
                .addOnSuccessListener(unused -> {
                    listener.onSuccess();
                })
                .addOnFailureListener(e -> {
                    listener.onError(e.getMessage());
                });
    }
    //This is called a callback mechanism. It is commonly used when working with asynchronous operations.
    public interface SaveFileListener{
        void onSuccess();
        void onError(String errorMessage);
    }
}
