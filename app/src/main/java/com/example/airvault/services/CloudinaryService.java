package com.example.airvault.services;

import android.net.Uri;

import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;

import java.util.Map;

public class CloudinaryService {
    private static final String UPLOAD_PRESET = "airvault_files";

    public interface UploadListener {
        void onProgress(int progress);
        void onSuccess(String url, Map resultData);
        void onError(String errorMessage);
    }

    public static void uploadFile(Uri fileUri, UploadListener listener){
        MediaManager.get().upload(fileUri).unsigned(UPLOAD_PRESET).callback(new UploadCallback() {
            @Override
            public void onStart(String requestId) {
                //upload start
            }

            @Override
            public void onProgress(String requestId, long bytes, long totalBytes) {
                int progress = (int)((bytes * 100 )/ totalBytes);
                listener.onProgress(progress);
            }

            @Override
            public void onSuccess(String requestId, Map resultData) {
                String fileUrl = (String) resultData.get("secure_url");
                listener.onSuccess(fileUrl, resultData);
            }

            @Override
            public void onError(String requestId, ErrorInfo error) {
                listener.onError(error.getDescription());
            }

            @Override
            public void onReschedule(String requestId, ErrorInfo error) {
                //retry the upload
            }
        }).dispatch();
    }
}
