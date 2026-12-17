package com.example.airvault;

import android.app.Application;

import com.cloudinary.android.MediaManager;

import java.util.HashMap;
import java.util.Map;

public class AirVaultApp extends Application {
    @Override
    public void onCreate(){
        super.onCreate();

        Map<String, String> config = new HashMap<>();

        config.put("cloud_name","svwfnzkm");
        MediaManager.init(this,config);
    }
}
